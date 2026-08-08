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
class VoteController @Inject()(
  val controllerComponents: ControllerComponents,
  authenticated: AuthenticatedAction,
  val dbConfigProvider: DatabaseConfigProvider,
)(implicit ec: ExecutionContext) extends BaseController with HasDb {

  def vote(): Action[AnyContent] = authenticated.async { implicit request =>
    request.body.asJson match {
      case Some(json) =>
        val votableType = (json \ "votableType").asOpt[String]
        val votableId   = (json \ "votableId").asOpt[Long]
        val value       = (json \ "value").asOpt[Int]

        (votableType, votableId, value) match {
          case (Some(vt), Some(vid), Some(v)) if vt == "question" || vt == "answer" =>
            if (v != 1 && v != -1) {
              Future.successful(BadRequest(Json.obj("error" -> "Value must be 1 or -1")))
            } else {
              val existingVote = Tables.votes.filter(vq =>
                vq.userId === request.user.id &&
                vq.votableType === vt &&
                vq.votableId === vid
              )

              db.run(existingVote.result.headOption).flatMap {
                case Some(existing) =>
                  if (existing.voteValue == v) {
                    db.run(existingVote.delete).map { _ =>
                      Ok(Json.obj("action" -> "removed", "value" -> 0))
                    }
                  } else {
                    db.run(existingVote.map(_.voteValue).update(v)).map { _ =>
                      Ok(Json.obj("action" -> "changed", "value" -> v))
                    }
                  }
                case None =>
                  val newVote = Vote(0, request.user.id, vt, vid, v, LocalDateTime.now())
                  db.run(Tables.votes += newVote).map { _ =>
                    Ok(Json.obj("action" -> "created", "value" -> v))
                  }
              }
            }
          case _ =>
            Future.successful(BadRequest(Json.obj("error" -> "Missing or invalid fields")))
        }
      case None =>
        Future.successful(BadRequest(Json.obj("error" -> "Expected JSON body")))
    }
  }
}
