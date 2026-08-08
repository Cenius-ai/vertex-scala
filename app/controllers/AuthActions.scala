package controllers

import models._
import models.Tables._
import models.Tables.profile.api._
import play.api.db.slick.DatabaseConfigProvider
import play.api.libs.json.Json
import play.api.mvc._
import services.HasDb
import javax.inject._
import scala.concurrent.{ExecutionContext, Future}

class UserRequest[A](val user: User, request: Request[A]) extends WrappedRequest[A](request)

class AuthenticatedAction @Inject()(
  val parser: BodyParsers.Default,
  val dbConfigProvider: DatabaseConfigProvider,
)(implicit ec: ExecutionContext)
  extends ActionBuilder[UserRequest, AnyContent]
  with ActionRefiner[Request, UserRequest]
  with HasDb {

  override protected def executionContext: ExecutionContext = ec

  override protected def refine[A](request: Request[A]): Future[Either[Result, UserRequest[A]]] = {
    request.session.get("userId") match {
      case Some(idStr) =>
        val id = idStr.toLong
        db.run(users.filter(_.id === id).result.headOption).map {
          case Some(user) => Right(new UserRequest(user, request))
          case None       => Left(authFailure(request))
        }
      case None =>
        Future.successful(Left(authFailure(request)))
    }
  }

  private def authFailure[A](request: Request[A]): Result = {
    if (request.contentType.exists(_.contains("application/json"))) {
      Results.Unauthorized(Json.obj("error" -> "Authentication required"))
    } else {
      Results.Redirect(routes.AuthController.loginFormPage())
    }
  }
}

class OptionalUserAction @Inject()(
  val parser: BodyParsers.Default,
  val dbConfigProvider: DatabaseConfigProvider,
)(implicit ec: ExecutionContext)
  extends ActionBuilder[UserRequest, AnyContent]
  with ActionRefiner[Request, UserRequest]
  with HasDb {

  override protected def executionContext: ExecutionContext = ec

  override protected def refine[A](request: Request[A]): Future[Either[Result, UserRequest[A]]] = {
    request.session.get("userId") match {
      case Some(idStr) =>
        val id = idStr.toLong
        db.run(users.filter(_.id === id).result.headOption).map {
          case Some(user) => Right(new UserRequest(user, request))
          case None =>
            Left(Results.Redirect(routes.AuthController.loginFormPage()).withNewSession)
        }
      case None =>
        val anon = User(-1, "anonymous", "", "", "", "", java.time.LocalDateTime.now())
        Future.successful(Right(new UserRequest(anon, request)))
    }
  }
}
