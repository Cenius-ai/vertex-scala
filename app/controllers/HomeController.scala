package controllers

import models._
import models.Tables._
import models.Tables.profile.api._
import play.api.db.slick.DatabaseConfigProvider
import play.api.mvc._
import services.HasDb
import javax.inject._
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class HomeController @Inject()(
  val controllerComponents: ControllerComponents,
  authenticated: AuthenticatedAction,
  val dbConfigProvider: DatabaseConfigProvider,
)(implicit ec: ExecutionContext) extends BaseController with HasDb {

  val pageSize = 10

  def index(page: Int): Action[AnyContent] = authenticated.async { implicit request =>
    val offset = (page - 1).max(0) * pageSize

    // Scope: only show questions authored by the current user
    val questionsQuery = for {
      q <- Tables.questions.filter(_.authorId === request.user.id).sortBy(_.createdAt.desc).drop(offset).take(pageSize)
      a <- Tables.users if q.authorId === a.id
    } yield (q, a)

    val countQuery = Tables.questions.filter(_.authorId === request.user.id).length.result

    for {
      total  <- db.run(countQuery)
      rows   <- db.run(questionsQuery.result)
      qsWithCounts <- Future.sequence(rows.map { case (q, author) =>
        for {
          ansCount <- db.run(Tables.answers.filter(_.questionId === q.id).length.result)
          voteSum  <- db.run(Tables.votes.filter(v => v.votableType === "question" && v.votableId === q.id).map(_.voteValue).sum.result)
        } yield QuestionView(q, author, ansCount, voteSum.getOrElse(0))
      })
    } yield {
      val totalPages = ((total + pageSize - 1) / pageSize).max(1)
      Ok(views.html.index(qsWithCounts, page, totalPages, total, request.user))
    }
  }
}
