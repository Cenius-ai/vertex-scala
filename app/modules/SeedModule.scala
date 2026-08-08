package modules

import com.google.inject.AbstractModule
import services.SeedService

class SeedModule extends AbstractModule {
  override def configure(): Unit = {
    bind(classOf[SeedService]).asEagerSingleton()
  }
}
