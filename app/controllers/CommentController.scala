package controllers

import models._
import models.Tables._
import models.Tables.profile.api._
import play.api.db.slick.DatabaseConfigProvider
import play.api.libs.json._
import play.api.mvc._
import services.HasDb
import java.time.LocalDateTime
import javax.inject._
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class CommentController @Inject()(
  val controllerComponents: ControllerComponents,
  authenticated: AuthenticatedAction,
  val dbConfigProvider: DatabaseConfigProvider,
)(implicit ec: ExecutionContext) extends BaseController with HasDb {

  def create(): Action[AnyContent] = authenticated.async { implicit request =>
    request.body.asJson match {
      case Some(json) =>
        val body       = (json \ "body").asOpt[String]
        val entityType = (json \ "entityType").asOpt[String]
        val entityId   = (json \ "entityId").asOpt[Long]

        (body, entityType, entityId) match {
          case (Some(b), Some(et), Some(eid)) if b.trim.nonEmpty && (et == "question" || et == "answer") =>
            val comment = Comment(0, b.trim, request.user.id, et, eid, LocalDateTime.now())
            db.run((Tables.comments returning Tables.comments.map(_.id)) += comment).map { id =>
              Ok(Json.obj(
                "id"        -> id,
                "body"      -> b.trim,
                "username"  -> request.user.username,
                "createdAt" -> comment.createdAt.toString,
              ))
            }
          case _ =>
            Future.successful(BadRequest(Json.obj("error" -> "Missing or invalid fields")))
        }
      case None =>
        Future.successful(BadRequest(Json.obj("error" -> "Expected JSON body")))
    }
  }
}
