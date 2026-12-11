name := """carePortal-Equipment&Shipment_management"""
organization := "Agile"

version := "1.0-SNAPSHOT"

lazy val root = (project in file(".")).enablePlugins(PlayJava)

scalaVersion := "2.13.18"

libraryDependencies ++= Seq(
    guice,
    javaJdbc,
    "com.mysql" % "mysql-connector-j" % "26.7.0",
    "com.auth0"   % "java-jwt" % "4.4.0",
    "org.mindrot" % "jbcrypt"  % "0.4",
    "org.junit.jupiter" % "junit-jupiter-api"      % "5.10.2" % Test,
    "org.junit.jupiter" % "junit-jupiter-engine"   % "5.10.2" % Test,
    "net.aichler" % "jupiter-interface" % "0.11.1" % Test,
    "org.mockito"       % "mockito-core"           % "5.11.0" % Test,
    "org.mockito"       % "mockito-junit-jupiter"  % "5.11.0" % Test
    
)