package controllers

import models._
import models.Tables._
import models.Tables.profile.api._
import play.api.data._
import play.api.data.Forms._
import play.api.db.slick.DatabaseConfigProvider
import play.api.mvc._
import services.HasDb
import javax.inject._
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class UserController @Inject()(
  val controllerComponents: ControllerComponents,
  authenticated: AuthenticatedAction,
  val dbConfigProvider: DatabaseConfigProvider,
)(implicit ec: ExecutionContext) extends BaseController with HasDb {

  val profileForm: Form[Option[String]] = Form(single(
    "bio" -> optional(text(maxLength = 1000)),
  ))

  def show(id: Long): Action[AnyContent] = authenticated.async { implicit request =>
    // Scope: users can only view their own profile (owner_id == current user)
    if (id != request.user.id) {
      Future.successful(NotFound(views.html.notFound(request.user)))
    } else {
      db.run(Tables.users.filter(_.id === id).result.headOption).flatMap {
        case None => Future.successful(NotFound(views.html.notFound(request.user)))
        case Some(profileUser) =>
          for {
            userQuestions <- db.run(Tables.questions.filter(_.authorId === id).sortBy(_.createdAt.desc).result)
            userAnswers   <- db.run(Tables.answers.filter(_.authorId === id).sortBy(_.createdAt.desc).result)
            qIds = userQuestions.map(_.id)
            aIds = userAnswers.map(_.id)
            qVotes <- if (qIds.nonEmpty) db.run(Tables.votes.filter(v => v.votableType === "question" && v.votableId.inSet(qIds)).map(_.voteValue).sum.result) else Future.successful(None)
            aVotes <- if (aIds.nonEmpty) db.run(Tables.votes.filter(v => v.votableType === "answer"   && v.votableId.inSet(aIds)).map(_.voteValue).sum.result) else Future.successful(None)
          } yield {
            val reputation = qVotes.getOrElse(0) + aVotes.getOrElse(0)
            Ok(views.html.profile(ProfileView(reputation, profileUser, userQuestions, userAnswers), request.user))
          }
      }
    }
  }

  def editForm(): Action[AnyContent] = authenticated { implicit request =>
    Ok(views.html.editProfile(profileForm, request.user))
  }

  def update(): Action[AnyContent] = authenticated.async { implicit request =>
    profileForm.bindFromRequest().fold(
      formWithErrors => Future.successful(BadRequest(views.html.editProfile(formWithErrors, request.user))),
      { bio: Option[String] =>
        db.run(
          Tables.users.filter(_.id === request.user.id)
            .map(u => (u.bio))
            .update(bio.getOrElse(""))
        ).map { _ =>
          Redirect(routes.UserController.show(request.user.id))
            .flashing("success" -> "Profile updated!")
        }
      }
    )
  }
}
