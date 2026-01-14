ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "2.13.11"

lazy val root = (project in file("."))
  .settings(
    name := "VoiceDetection"
  )

libraryDependencies ++= Seq(
  "com.typesafe.akka" %% "akka-actor-typed" % "2.8.5",
  "com.typesafe.akka" %% "akka-stream" % "2.8.5",
  "com.typesafe.akka" %% "akka-http" % "10.1.15",
  "org.mongodb.scala" %% "mongo-scala-driver" % "5.1.0",
  "com.github.haifengl" % "smile-core" % "2.6.0",         // optional ML
  // Add TarsosDSP JAR via Maven or local lib
)