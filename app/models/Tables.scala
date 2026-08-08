package models

import java.time.LocalDateTime
import slick.jdbc.H2Profile.MappedColumnType
import slick.lifted.Tag
import slick.jdbc.JdbcProfile

object Tables {
  val profile: JdbcProfile = slick.jdbc.H2Profile

  import profile.api._

  val users     = TableQuery[UsersTable]
  val questions = TableQuery[QuestionsTable]
  val answers   = TableQuery[AnswersTable]
  val votes     = TableQuery[VotesTable]
  val comments  = TableQuery[CommentsTable]

  class UsersTable(tag: Tag) extends Table[User](tag, "users") {
    def id           = column[Long]("id", O.PrimaryKey, O.AutoInc)
    def username     = column[String]("username")
    def email        = column[String]("email")
    def passwordHash = column[String]("password_hash")
    def avatarUrl    = column[String]("avatar_url", O.Default("/assets/images/default-avatar.svg"))
    def bio          = column[String]("bio", O.Default(""))
    def createdAt    = column[LocalDateTime]("created_at")

    def * = (id, username, email, passwordHash, avatarUrl, bio, createdAt).mapTo[User]
  }

  class QuestionsTable(tag: Tag) extends Table[Question](tag, "questions") {
    def id        = column[Long]("id", O.PrimaryKey, O.AutoInc)
    def title     = column[String]("title")
    def body      = column[String]("body")
    def authorId  = column[Long]("author_id")
    def createdAt = column[LocalDateTime]("created_at")
    def updatedAt = column[Option[LocalDateTime]]("updated_at")

    def author = foreignKey("q_author_fk", authorId, users)(_.id)

    def * = (id, title, body, authorId, createdAt, updatedAt).mapTo[Question]
  }

  class AnswersTable(tag: Tag) extends Table[Answer](tag, "answers") {
    def id         = column[Long]("id", O.PrimaryKey, O.AutoInc)
    def body       = column[String]("body")
    def questionId = column[Long]("question_id")
    def authorId   = column[Long]("author_id")
    def createdAt  = column[LocalDateTime]("created_at")
    def updatedAt  = column[Option[LocalDateTime]]("updated_at")

    def question = foreignKey("a_question_fk", questionId, questions)(_.id)
    def author   = foreignKey("a_author_fk", authorId, users)(_.id)

    def * = (id, body, questionId, authorId, createdAt, updatedAt).mapTo[Answer]
  }

  class VotesTable(tag: Tag) extends Table[Vote](tag, "votes") {
    def id          = column[Long]("id", O.PrimaryKey, O.AutoInc)
    def userId      = column[Long]("user_id")
    def votableType = column[String]("votable_type")
    def votableId   = column[Long]("votable_id")
    def voteValue   = column[Int]("vote_value")
    def createdAt   = column[LocalDateTime]("created_at")

    def user      = foreignKey("v_user_fk", userId, users)(_.id)
    def uniqueIdx = index("uq_vote", (userId, votableType, votableId), unique = true)

    def * = (id, userId, votableType, votableId, voteValue, createdAt).mapTo[Vote]
  }

  class CommentsTable(tag: Tag) extends Table[Comment](tag, "comments") {
    def id         = column[Long]("id", O.PrimaryKey, O.AutoInc)
    def body       = column[String]("body")
    def userId     = column[Long]("user_id")
    def entityType = column[String]("entity_type")
    def entityId   = column[Long]("entity_id")
    def createdAt  = column[LocalDateTime]("created_at")

    def user = foreignKey("c_user_fk", userId, users)(_.id)

    def * = (id, body, userId, entityType, entityId, createdAt).mapTo[Comment]
  }
}
