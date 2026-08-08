package controllers

import models._
import models.Tables._
import models.Tables.profile.api._
import play.api.db.slick.DatabaseConfigProvider
import play.api.mvc._
import services.HasDb
import java.time.LocalDateTime
import javax.inject._
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class AnswerController @Inject()(
  val controllerComponents: ControllerComponents,
  authenticated: AuthenticatedAction,
  val dbConfigProvider: DatabaseConfigProvider,
)(implicit ec: ExecutionContext) extends BaseController with HasDb {

  def create(questionId: Long): Action[AnyContent] = authenticated.async { implicit request =>
    request.body.asFormUrlEncoded.flatMap(_.get("body").flatMap(_.headOption)) match {
      case Some(body) if body.trim.nonEmpty =>
        val now = LocalDateTime.now()
        val answer = Answer(0, body.trim, questionId, request.user.id, now, None)
        db.run((Tables.answers returning Tables.answers.map(_.id)) += answer).map { _ =>
          Redirect(routes.QuestionController.show(questionId))
            .flashing("success" -> "Your answer has been posted!")
        }
      case _ =>
        Future.successful(
          Redirect(routes.QuestionController.show(questionId))
            .flashing("error" -> "Answer body cannot be empty.")
        )
    }
  }
}
