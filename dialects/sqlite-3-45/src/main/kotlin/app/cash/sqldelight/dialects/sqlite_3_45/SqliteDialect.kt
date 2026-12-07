package app.cash.sqldelight.dialects.sqlite_3_45

import app.cash.sqldelight.dialect.api.TypeResolver
import app.cash.sqldelight.dialects.sqlite_3_44.SqliteDialect as Sqlite344Dialect
import app.cash.sqldelight.dialects.sqlite_3_45.grammar.SqliteParserUtil as Sqlite345ParserUtil

open class SqliteDialect : Sqlite344Dialect() {
  override fun setup() {
    super.setup()
    Sqlite345ParserUtil.reset()
    Sqlite345ParserUtil.overrideSqlParser()
  }

  override fun typeResolver(parentResolver: TypeResolver): TypeResolver {
    return SqliteTypeResolver(parentResolver)
  }
}
