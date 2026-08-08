package models

import java.time.LocalDateTime

case class User(
  id:           Long,
  username:     String,
  email:        String,
  passwordHash: String,
  avatarUrl:    String  = "/assets/images/default-avatar.svg",
  bio:          String  = "",
  createdAt:    LocalDateTime = LocalDateTime.now(),
)

case class Question(
  id:        Long,
  title:     String,
  body:      String,
  authorId:  Long,
  createdAt: LocalDateTime = LocalDateTime.now(),
  updatedAt: Option[LocalDateTime] = None,
)

case class Answer(
  id:         Long,
  body:       String,
  questionId: Long,
  authorId:   Long,
  createdAt:  LocalDateTime = LocalDateTime.now(),
  updatedAt:  Option[LocalDateTime] = None,
)

case class Vote(
  id:          Long,
  userId:      Long,
  votableType: String,
  votableId:   Long,
  voteValue:   Int,
  createdAt:   LocalDateTime = LocalDateTime.now(),
)

case class Comment(
  id:         Long,
  body:       String,
  userId:     Long,
  entityType: String,
  entityId:   Long,
  createdAt:  LocalDateTime = LocalDateTime.now(),
)

// View models for rendering
case class QuestionView(
  question:     Question,
  author:       User,
  answerCount:  Int,
  voteScore:    Int,
)

case class AnswerView(
  answer:       Answer,
  author:       User,
  voteScore:    Int,
  comments:     Seq[CommentView],
)

case class CommentView(
  comment:      Comment,
  author:       User,
)

case class ProfileView(
  reputation: Int,
  user:         User,
  questions:    Seq[Question],
  answers:      Seq[Answer],
)
