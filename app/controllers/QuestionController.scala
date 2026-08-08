package controllers

import models._
import models.Tables._
import models.Tables.profile.api._
import play.api.data._
import play.api.data.Forms._
import play.api.db.slick.DatabaseConfigProvider
import play.api.mvc._
import services.HasDb
import java.time.LocalDateTime
import javax.inject._
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class QuestionController @Inject()(
  val controllerComponents: ControllerComponents,
  authenticated: AuthenticatedAction,
  val dbConfigProvider: DatabaseConfigProvider,
)(implicit ec: ExecutionContext) extends BaseController with HasDb {

  val questionForm: Form[(String, String)] = Form(tuple(
    "title" -> nonEmptyText(minLength = 10, maxLength = 500),
    "body"  -> nonEmptyText(minLength = 30),
  ))

  def askForm(): Action[AnyContent] = authenticated { implicit request =>
    Ok(views.html.askQuestion(questionForm, request.user))
  }

  def create(): Action[AnyContent] = authenticated.async { implicit request =>
    questionForm.bindFromRequest().fold(
      formWithErrors => Future.successful(BadRequest(views.html.askQuestion(formWithErrors, request.user))),
      { case (title, body) =>
        val now = LocalDateTime.now()
        val newQuestion = Question(0, title, body, request.user.id, now, None)
        db.run((Tables.questions returning Tables.questions.map(_.id)) += newQuestion).map { id =>
          Redirect(routes.QuestionController.show(id))
            .flashing("success" -> "Your question has been posted!")
        }
      }
    )
  }

  def show(id: Long): Action[AnyContent] = authenticated.async { implicit request =>
    // Scope: question must belong to the authenticated user (owner_id check)
    val questionQuery = for {
      q <- Tables.questions if q.id === id && q.authorId === request.user.id
      a <- Tables.users if q.authorId === a.id
    } yield (q, a)

    db.run(questionQuery.result.headOption).flatMap {
      case None => Future.successful(NotFound(views.html.notFound(request.user)))
      case Some((question, author)) =>
        val answersQuery = for {
          ans <- Tables.answers.filter(_.questionId === id).sortBy(_.createdAt.asc)
          u   <- Tables.users if ans.authorId === u.id
        } yield (ans, u)

        val questionCommentsQuery = for {
          c <- Tables.comments.filter(c => c.entityType === "question" && c.entityId === id).sortBy(_.createdAt.asc)
          u <- Tables.users if c.userId === u.id
        } yield (c, u)

        for {
          ansRows      <- db.run(answersQuery.result)
          qComments    <- db.run(questionCommentsQuery.result)
          voteSum      <- db.run(Tables.votes.filter(v => v.votableType === "question" && v.votableId === id).map(_.voteValue).sum.result)
        } yield {
          val answerViews = ansRows.map { case (ans, u) =>
            AnswerView(ans, u, 0, Seq.empty)
          }
          val qCommentViews = qComments.map { case (c, u) => CommentView(c, u) }
          val qView = QuestionView(question, author, ansRows.size, voteSum.getOrElse(0))
          Ok(views.html.questionDetail(qView, answerViews, qCommentViews, request.user))
        }
    }
  }
}
