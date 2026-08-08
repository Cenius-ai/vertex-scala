package controllers

import com.github.t3hnar.bcrypt._
import models._
import models.Tables._
import models.Tables.profile.api._
import play.api.data._
import play.api.data.Forms._
import play.api.db.slick.DatabaseConfigProvider
import play.api.mvc._
import services.HasDb
import java.security.SecureRandom
import java.time.LocalDateTime
import java.util.UUID
import javax.inject._
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class AuthController @Inject()(
  val controllerComponents: ControllerComponents,
  val dbConfigProvider: DatabaseConfigProvider,
)(implicit ec: ExecutionContext) extends BaseController with HasDb {

  val loginForm: Form[(String, String)] = Form(tuple(
    "email"    -> email,
    "password" -> nonEmptyText(minLength = 1),
  ))

  // In-memory OAuth state store (self-contained, no external network)
  // Maps state -> (code, timestamp)
  private val oauthStates = scala.collection.mutable.Map[String, (String, Long)]()
  private val random = new SecureRandom()

  def loginFormPage(): Action[AnyContent] = Action { implicit request =>
    request.session.get("userId") match {
      case Some(_) => Redirect(routes.HomeController.index())
      case None    => Ok(views.html.login(loginForm))
    }
  }

  def login(): Action[AnyContent] = Action.async { implicit request =>
    loginForm.bindFromRequest().fold(
      formWithErrors => Future.successful(BadRequest(views.html.login(formWithErrors))),
      { case (email, password) =>
        db.run(users.filter(u => u.email === email || u.username === email).result.headOption).flatMap {
          case Some(user) if password.isBcryptedSafe(user.passwordHash).getOrElse(false) =>
            Future.successful(
              Redirect(routes.HomeController.index())
                .withSession("userId" -> user.id.toString)
                .flashing("success" -> s"Welcome back, ${user.username}!")
            )
          case _ =>
            val formWithError = loginForm.withGlobalError("Invalid email or password.")
            Future.successful(Unauthorized(views.html.login(formWithError)))
        }
      }
    )
  }

  // --- OAuth2 flow (self-contained, simulates GitHub OAuth locally) ---

  /** Step 1: Initiate OAuth — redirect to local authorize page */
  def oauthLogin(): Action[AnyContent] = Action { implicit request =>
    request.session.get("userId") match {
      case Some(_) => Redirect(routes.HomeController.index())
      case None =>
        val state = randomStateToken()
        // Store state with placeholder; code assigned at authorization step
        oauthStates(state) = ("", System.currentTimeMillis())
        Redirect(routes.AuthController.oauthAuthorize().url + "?state=" + state)
    }
  }

  /** Step 2: Simulated authorization page (acts as GitHub would) */
  def oauthAuthorize(): Action[AnyContent] = Action { implicit request =>
    val state = request.getQueryString("state").getOrElse("")
    if (!oauthStates.contains(state)) {
      Redirect(routes.AuthController.loginFormPage()).flashing("error" -> "Invalid OAuth state.")
    } else {
      val mockCode = randomStateToken()
      oauthStates(state) = (mockCode, System.currentTimeMillis())
      Ok(views.html.oauthAuthorize(state, mockCode))
    }
  }

  /** Step 3: Callback — validate state+code, then create/find user with random identity */
  def oauthCallback(code: String, state: String): Action[AnyContent] = Action.async { implicit request =>
    oauthStates.get(state) match {
      case Some((storedCode, _)) if storedCode == code && storedCode.nonEmpty =>
        // Valid state+code pair — consume it (one-time use)
        oauthStates.remove(state)

        // Generate a random, unguessable user identity (NOT derived from code)
        val githubId = "gh-" + randomStateToken().take(16)
        val username = "gh-user-" + randomStateToken().take(8)
        val avatar   = "/assets/images/default-avatar.svg"
        val email    = username + "@oauth.local"

        // Check if a user with this generated identity already exists (vanishingly unlikely)
        db.run(users.filter(u => u.email === email || u.username === username).result.headOption).flatMap {
          case Some(user) =>
            Future.successful(
              Redirect(routes.HomeController.index())
                .withSession("userId" -> user.id.toString)
                .flashing("success" -> s"Signed in via OAuth as ${user.username}!")
            )
          case None =>
            val hash = "oauth-user".bcrypt(12)
            val now  = LocalDateTime.now()
            val newUser = User(0, username, email, hash, avatar, "Joined via OAuth", now)
            db.run((users returning users.map(_.id)) += newUser).map { id =>
              Redirect(routes.HomeController.index())
                .withSession("userId" -> id.toString)
                .flashing("success" -> s"Account created via OAuth! Welcome, $username!")
            }
        }

      case _ =>
        // Invalid or missing state, or code mismatch → reject
        val formWithError = loginForm.withGlobalError("OAuth authentication failed. Please try again.")
        Future.successful(Unauthorized(views.html.login(formWithError)))
    }
  }

  def logout(): Action[AnyContent] = Action {
    Redirect(routes.HomeController.index()).withNewSession.flashing("info" -> "You have been logged out.")
  }

  /** Generate a cryptographically random state/code token */
  private def randomStateToken(): String = {
    val bytes = new Array[Byte](24)
    random.nextBytes(bytes)
    bytes.map("%02x".format(_)).mkString
  }
}
