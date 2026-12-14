package app.cash.sqldelight.core

import app.cash.sqldelight.dialect.api.SqlDelightDialect
import app.cash.sqldelight.dialects.hsql.HsqlDialect
import app.cash.sqldelight.dialects.mysql.MySqlDialect
import app.cash.sqldelight.dialects.postgresql.PostgreSqlDialect
import app.cash.sqldelight.dialects.sqlite_3_18.SqliteDialect

enum class TestDialect(val dialect: SqlDelightDialect) {
  SQLITE_3_18(SqliteDialect()),
  SQLITE_3_24(app.cash.sqldelight.dialects.sqlite_3_24.SqliteDialect()),
  SQLITE_3_25(app.cash.sqldelight.dialects.sqlite_3_25.SqliteDialect()),
  SQLITE_3_30(app.cash.sqldelight.dialects.sqlite_3_30.SqliteDialect()),
  SQLITE_3_35(app.cash.sqldelight.dialects.sqlite_3_35.SqliteDialect()),
  SQLITE_3_37(app.cash.sqldelight.dialects.sqlite_3_37.SqliteDialect()),
  SQLITE_3_38(app.cash.sqldelight.dialects.sqlite_3_38.SqliteDialect()),
  SQLITE_3_39(app.cash.sqldelight.dialects.sqlite_3_39.SqliteDialect()),
  SQLITE_3_44(app.cash.sqldelight.dialects.sqlite_3_44.SqliteDialect()),
  SQLITE_3_45(app.cash.sqldelight.dialects.sqlite_3_45.SqliteDialect()),
  POSTGRESQL(PostgreSqlDialect()),
  HSQL(HsqlDialect()),
  MYSQL(MySqlDialect()),
}
