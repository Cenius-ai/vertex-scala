name := "vertex"
version := "1.0.0"
scalaVersion := "2.13.14"

lazy val root = (project in file("."))
  .enablePlugins(PlayScala)

libraryDependencies ++= Seq(
  guice,
  "org.playframework"      %% "play-slick"            % "6.1.1",
  "org.playframework"      %% "play-slick-evolutions" % "6.1.1",
  "com.h2database"          % "h2"                    % "2.2.224",
  "com.github.t3hnar"      %% "scala-bcrypt"          % "4.3.0",
)

scalacOptions ++= Seq(
  "-feature",
  "-deprecation",
  "-encoding", "utf-8",
)

TwirlKeys.templateImports ++= Seq(
  "models._",
  "controllers._",
)

PlayKeys.devSettings := Seq(
  "play.server.http.port" -> "9000",
)
