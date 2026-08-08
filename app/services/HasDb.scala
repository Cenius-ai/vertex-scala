package services

import play.api.db.slick.DatabaseConfigProvider
import slick.jdbc.JdbcProfile

trait HasDb {
  protected def dbConfigProvider: DatabaseConfigProvider
  protected lazy val db: JdbcProfile#Backend#Database = dbConfigProvider.get[JdbcProfile].db
}
