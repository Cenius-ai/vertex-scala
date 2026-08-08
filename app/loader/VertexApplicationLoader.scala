package loader

import play.api._
import play.api.inject.guice.{GuiceApplicationBuilder, GuiceApplicationLoader}
import java.security.SecureRandom

class VertexApplicationLoader extends GuiceApplicationLoader {

  override protected def builder(context: ApplicationLoader.Context): GuiceApplicationBuilder = {
    val envKey = Option(System.getenv("PLAY_SECRET_KEY")).filter(_.nonEmpty)

    val extraConfig = envKey match {
      case Some(_) =>
        // Production secret is set — use it as-is
        Configuration.empty
      case None =>
        // Generate an ephemeral random secret (one per JVM launch)
        // so sessions survive within the same process but the secret is not static
        val random = new SecureRandom()
        val bytes  = new Array[Byte](32)
        random.nextBytes(bytes)
        val secret = bytes.map("%02x".format(_)).mkString
        Configuration("play.http.secret.key" -> secret)
    }

    initialBuilder
      .in(context.environment)
      .loadConfig(extraConfig.withFallback(context.initialConfiguration))
      .overrides(overrides(context): _*)
  }
}
