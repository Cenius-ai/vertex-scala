package filters

import play.api.Logging
import play.api.mvc._
import play.api.db.slick.DatabaseConfigProvider
import models.Tables._
import models.Tables.profile.api._
import services.HasDb
import javax.inject._
import scala.concurrent.{ExecutionContext, Future}
import org.apache.pekko.stream.Materializer

/** Global filter: requires authentication on ALL routes by default.
  * Only explicitly whitelisted public paths skip the check.
  */
@Singleton
class AuthenticationFilter @Inject()(
  val dbConfigProvider: DatabaseConfigProvider,
)(implicit
  ec: ExecutionContext,
  override val mat: Materializer,
) extends Filter with HasDb with Logging {

  // Only these paths are public — everything else requires a valid session
  private val publicPaths: Set[String] = Set(
    "/login",
    "/logout",
    "/auth/login",
    "/auth/authorize",
    "/auth/callback",
  )

  private val publicPrefixes: Seq[String] = Seq(
    "/assets/",
  )

  override def apply(next: RequestHeader => Future[Result])(rh: RequestHeader): Future[Result] = {
    if (isPublic(rh.path)) {
      next(rh)
    } else {
      rh.session.get("userId") match {
        case Some(idStr) =>
          // Validate the session user still exists in the database
          db.run(users.filter(_.id === idStr.toLong).result.headOption).flatMap {
            case Some(_) => next(rh)
            case None =>
              logger.warn(s"Session referenced deleted user $idStr — redirecting to login")
              Future.successful(Results.Redirect("/login").withNewSession)
          }
        case None =>
          // Preserve AJAX requests with a 401 so the client can handle gracefully
          if (rh.contentType.exists(_.contains("application/json")) ||
              rh.headers.get("X-Requested-With").contains("XMLHttpRequest")) {
            Future.successful(Results.Unauthorized("Authentication required"))
          } else {
            Future.successful(Results.Redirect("/login"))
          }
      }
    }
  }

  private def isPublic(path: String): Boolean = {
    publicPaths.contains(path) || publicPrefixes.exists(path.startsWith)
  }
}
