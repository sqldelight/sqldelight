package app.cash.sqldelight.core.queries

import app.cash.sqldelight.core.TestDialect
import app.cash.sqldelight.core.TestDialect.HSQL
import app.cash.sqldelight.core.TestDialect.MYSQL
import app.cash.sqldelight.core.TestDialect.POSTGRESQL
import app.cash.sqldelight.core.compiler.SelectQueryGenerator
import app.cash.sqldelight.core.dialects.blobType
import app.cash.sqldelight.core.dialects.textType
import app.cash.sqldelight.core.test.fileContents
import app.cash.sqldelight.dialects.sqlite_3_18.SqliteDialect
import app.cash.sqldelight.test.util.FixtureCompiler
import com.google.common.truth.Truth.assertThat
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.DOUBLE
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.LONG
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.asClassName
import org.junit.Assume.assumeFalse
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class ExpressionTest {
  @get:Rule val tempFolder = TemporaryFolder()

  @Test fun `and has lower precedence than like`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  TestId INTEGER NOT NULL,
      |  TestText TEXT NOT NULL COLLATE NOCASE,
      |  SecondId INTEGER NOT NULL,
      |  PRIMARY KEY (TestId)
      |);
      |
      |testQuery:
      |SELECT *
      |FROM test
      |WHERE SecondId = ? AND TestText LIKE ? ESCAPE '\' COLLATE NOCASE;
      """.trimMargin(),
      tempFolder,
    )

    val generator = SelectQueryGenerator(file.namedQueries.first())
    assertThat(generator.defaultResultTypeFunction().fileContents()).isEqualTo(
      """
      |package com.example
      |
      |import app.cash.sqldelight.Query
      |import kotlin.Long
      |import kotlin.String
      |
      |public fun testQuery(SecondId: Long, value_: String): Query<Test> = testQuery(SecondId, value_, ::Test)
      |
      """.trimMargin(),
    )
  }

  @Test fun `case expression has correct type`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER PRIMARY KEY AUTOINCREMENT,
      |  some_text TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT CASE id WHEN 0 THEN some_text ELSE some_text + id END AS indexed_text
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.single().javaType).isEqualTo(String::class.asClassName())
  }

  @Test fun `cast expression has correct type`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT
      |);
      |
      |selectStuff:
      |SELECT id, CAST (id AS TEXT)
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG,
      String::class.asClassName(),
    ).inOrder()
  }

  @Test fun `like expression has correct type`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE employee (
      |  id INTEGER NOT NULL PRIMARY KEY,
      |  department TEXT NOT NULL,
      |  name TEXT NOT NULL,
      |  title TEXT NOT NULL,
      |  bio TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT *
      |FROM employee
      |WHERE department = ?
      |AND (
      |  name LIKE '%' || ? || '%'
      |  OR title LIKE '%' || ? || '%'
      |  OR bio LIKE '%' || ? || '%'
      |)
      |ORDER BY department;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.arguments.map { it.type.javaType }).containsExactly(
      String::class.asClassName(),
      String::class.asClassName(),
      String::class.asClassName(),
      String::class.asClassName(),
    ).inOrder()
  }

  @Test fun `round function has correct type`() {
    val file = FixtureCompiler.parseSql(
      """
      |someSelect:
      |SELECT round(1.123123), round(1.12312, 3);
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG,
      DOUBLE,
    ).inOrder()
  }

  @Test fun `sum function has right type for all non-null ints`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  value INTEGER NOT NULL
      |);
      |
      |someSelect:
      |SELECT sum(value)
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.single().javaType).isEqualTo(LONG.copy(nullable = true))
  }

  @Test fun `sum function has right type for nullable values`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  value INTEGER
      |);
      |
      |someSelect:
      |SELECT sum(value)
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.single().javaType).isEqualTo(DOUBLE.copy(nullable = true))
  }

  @Test fun `string functions return nullable string only if parameter is nullable`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  value1 TEXT,
      |  value2 TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT lower(value1), lower(value2)
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      String::class.asClassName().copy(nullable = true),
      String::class.asClassName(),
    ).inOrder()
  }

  @Test fun `datettime functions return non null string`() {
    val file = FixtureCompiler.parseSql(
      """
      |someSelect:
      |SELECT date('now');
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.single().javaType).isEqualTo(String::class.asClassName())
  }

  @Test fun `count function returns non null integer`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  value1 TEXT
      |);
      |
      |someSelect:
      |SELECT count(*)
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.single().javaType).isEqualTo(LONG)
  }

  @Test fun `aggregate function not referencing a row returns a nullable type for other columns if there's no group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL
      |);
      |
      |someSelect:
      |SELECT id,
      |       COUNT(*)
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG.copy(nullable = true),
      LONG,
    ).inOrder()
  }

  @Test fun `aggregate function not referencing a row returns a non null type for other non null columns if there's a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL
      |);
      |
      |someSelect:
      |SELECT id,
      |       COUNT(*)
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG,
      LONG,
    ).inOrder()
  }

  @Test fun `aggregate function not referencing a row returns a nullable type for other nullable columns if there's a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER
      |);
      |
      |someSelect:
      |SELECT id,
      |       COUNT(*)
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG.copy(nullable = true),
      LONG,
    ).inOrder()
  }

  @Test fun `aggregate function referencing a row returns a nullable type for other non null columns if there's no group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL
      |);
      |
      |someSelect:
      |SELECT id,
      |       MAX(id)
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG.copy(nullable = true),
      LONG.copy(nullable = true),
    ).inOrder()
  }

  @Test fun `aggregate function referencing a row returns a non nullable type for other non null columns if there's a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL
      |);
      |
      |someSelect:
      |SELECT id,
      |       MAX(id)
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG,
      LONG,
    ).inOrder()
  }

  @Test fun `aggregate function referencing a row returns a nullable type for other nullable columns if there's a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER
      |);
      |
      |someSelect:
      |SELECT id,
      |       MAX(id)
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    // MAX over a nullable column stays nullable even with a GROUP BY: the group whose key is
    // NULL contains only NULL values, so MAX(id) returns NULL for it.
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG.copy(nullable = true),
      LONG.copy(nullable = true),
    ).inOrder()
  }

  @Test fun `group_concat over a nullable column stays nullable with a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL,
      |  name TEXT
      |);
      |
      |someSelect:
      |SELECT id,
      |       group_concat(name)
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG,
      String::class.asClassName().copy(nullable = true),
    ).inOrder()
  }

  @Test fun `group_concat over a non null column is non null with a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL,
      |  name TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT id,
      |       group_concat(name)
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG,
      String::class.asClassName(),
    ).inOrder()
  }

  @Test fun `string_agg over a non null column is nullable without a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  name TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT string_agg(name, ','), string_agg(DISTINCT name, ',' ORDER BY name)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = POSTGRESQL.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      String::class.asClassName().copy(nullable = true),
      String::class.asClassName().copy(nullable = true),
    ).inOrder()
  }

  @Test fun `string_agg over a non null column is non null with a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL,
      |  name TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT id, string_agg(name, ',')
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
      dialect = POSTGRESQL.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      INT,
      String::class.asClassName(),
    ).inOrder()
  }

  @Test fun `string_agg with a column separator is non null with a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL,
      |  name TEXT NOT NULL,
      |  separator TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT id, string_agg(name, separator)
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
      dialect = POSTGRESQL.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      INT,
      String::class.asClassName(),
    ).inOrder()
  }

  @Test fun `string_agg with a filter stays nullable with a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL,
      |  name TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT id, string_agg(name, ',') FILTER (WHERE id > 1)
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
      dialect = POSTGRESQL.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      INT,
      String::class.asClassName().copy(nullable = true),
    ).inOrder()
  }

  @Test fun `array_agg over a non null column is non null with a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL,
      |  name TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT id, array_agg(name)
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
      dialect = POSTGRESQL.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType.isNullable }).containsExactly(
      false,
      false,
    ).inOrder()
  }

  @Test fun `string_agg over a nullable column stays nullable with a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER,
      |  name TEXT
      |);
      |
      |someSelect:
      |SELECT id, string_agg(name, ',')
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
      dialect = POSTGRESQL.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      INT.copy(nullable = true),
      String::class.asClassName().copy(nullable = true),
    ).inOrder()
  }

  @Test fun `group_concat with an order by is non null with a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL,
      |  name TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT id,
      |       group_concat(name, ',' ORDER BY name)
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
      dialect = TestDialect.SQLITE_3_44.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG,
      String::class.asClassName(),
    ).inOrder()
  }

  @Test fun `string_agg with an order by is non null with a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL,
      |  name TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT id,
      |       string_agg(name, ',' ORDER BY name)
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
      dialect = TestDialect.SQLITE_3_44.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG,
      String::class.asClassName(),
    ).inOrder()
  }

  @Test fun `string_agg with a column separator and an order by is non null with a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL,
      |  name TEXT NOT NULL,
      |  separator TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT id,
      |       string_agg(name, separator ORDER BY name)
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
      dialect = TestDialect.SQLITE_3_44.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG,
      String::class.asClassName(),
    ).inOrder()
  }

  @Test fun `group_concat with an order by over a nullable column stays nullable with a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL,
      |  name TEXT
      |);
      |
      |someSelect:
      |SELECT id,
      |       group_concat(name, ',' ORDER BY name)
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
      dialect = TestDialect.SQLITE_3_44.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG,
      String::class.asClassName().copy(nullable = true),
    ).inOrder()
  }

  @Test fun `group_concat with a filter stays nullable with a group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL,
      |  name TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT id,
      |       group_concat(name, ',' ORDER BY name) FILTER (WHERE id > 1)
      |FROM test
      |GROUP BY id;
      """.trimMargin(),
      tempFolder,
      dialect = TestDialect.SQLITE_3_44.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG,
      String::class.asClassName().copy(nullable = true),
    ).inOrder()
  }

  @Test fun `columns are nullable when a group_concat has no group`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL,
      |  name TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT id,
      |       group_concat(name, ',' ORDER BY name)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = TestDialect.SQLITE_3_44.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG.copy(nullable = true),
      String::class.asClassName().copy(nullable = true),
    ).inOrder()
  }

  @Test fun `aliased aggregate keeps the aggregate nullability`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  id INTEGER NOT NULL,
      |  name TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT count(*) AS total
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = TestDialect.SQLITE_3_44.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(LONG).inOrder()
  }

  @Test fun `aliased json_agg is non null`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  data JSON NOT NULL
      |);
      |
      |someSelect:
      |SELECT json_agg(data) FILTER (WHERE data IS NOT NULL) AS rows
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = POSTGRESQL.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType.isNullable }).containsExactly(false).inOrder()
  }

  @Test fun `instr function returns nullable int if any of the args are null`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  value1 TEXT,
      |  value2 TEXT NOT NULL
      |);
      |
      |someSelect:
      |SELECT instr(value1, value2), instr(value2, value1), instr(value2, value2)
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG.copy(nullable = true),
      LONG.copy(nullable = true),
      LONG,
    ).inOrder()
  }

  @Test fun `blob functions return blobs`() {
    val file = FixtureCompiler.parseSql(
      """
      |someSelect:
      |SELECT randomblob(), zeroblob(10);
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      ByteArray::class.asClassName(),
      ByteArray::class.asClassName(),
    ).inOrder()
  }

  @Test fun `total function returns non null real`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  value INTEGER
      |);
      |
      |someSelect:
      |SELECT total(value)
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      DOUBLE,
    ).inOrder()
  }

  /**
   * avg's output is nullable because it returns NULL for an input that's empty
   * or only contains NULLs.
   *
   * https://www.sqlite.org/lang_aggfunc.html#avg:
   * >> The result of avg() is NULL if and only if there are no non-NULL inputs.
   */
  @Test fun `avg function returns nullable real`() {
    val file = FixtureCompiler.parseSql(
      """
    |CREATE TABLE test (
    |  value INTEGER
    |);
    |
    |someSelect:
    |SELECT avg(value)
    |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      DOUBLE.copy(nullable = true),
    ).inOrder()
  }

  @Test fun `abs function returns the same type as given`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  value INTEGER,
      |  value2 REAL NOT NULL
      |);
      |
      |someSelect:
      |SELECT abs(value), abs(value2)
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG.copy(nullable = true),
      DOUBLE,
    ).inOrder()
  }

  @Test fun `coalesce takes the proper type`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  integerVal INTEGER NOT NULL,
      |  realVal REAL NOT NULL,
      |  nullableRealVal REAL,
      |  textVal TEXT,
      |  blobVal BLOB
      |);
      |
      |someSelect:
      |SELECT coalesce(integerVal, realVal, textVal, blobVal),
      |       coalesce(integerVal, nullableRealVal, textVal, blobVal),
      |       coalesce(integerVal, nullableRealVal, textVal),
      |       coalesce(nullableRealVal),
      |       coalesce(integerVal)
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      ByteArray::class.asClassName(),
      ByteArray::class.asClassName(),
      String::class.asClassName(),
      DOUBLE.copy(nullable = true),
      LONG,
    ).inOrder()
  }

  @Test fun `coalesce returns the kotlin type for given homogeneous argument types`(@TestParameter dialect: TestDialect) {
    val file = FixtureCompiler.parseSql(
      """
      |import com.example.Foo;
      |
      |CREATE TABLE test (
      |  foo INTEGER AS Foo NOT NULL,
      |  bar INTEGER AS Foo
      |);
      |
      |someSelect:
      |SELECT coalesce(foo, bar),
      |       coalesce(bar, bar),
      |       coalesce(foo, bar),
      |       coalesce(bar, foo)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = dialect.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      ClassName("com.example", "Foo"),
      ClassName("com.example", "Foo").copy(nullable = true),
      ClassName("com.example", "Foo"),
      ClassName("com.example", "Foo"),
    ).inOrder()
  }

  @Test fun `coalesce returns the dialect type for given heterogeneous argument types`(@TestParameter dialect: TestDialect) {
    val dialectTextType = when {
      dialect.dialect.isSqlite -> "TEXT"
      else -> "VARCHAR(1)"
    }

    val file = FixtureCompiler.parseSql(
      """
      |import com.example.Foo;
      |import com.example.Bar;
      |
      |CREATE TABLE test (
      |  foo INTEGER AS Foo NOT NULL,
      |  foo2 REAL AS Foo NOT NULL,
      |  bar INTEGER AS Bar,
      |  baz $dialectTextType
      |);
      |
      |someSelect:
      |SELECT coalesce(foo, bar),
      |       coalesce(foo, foo2),
      |       coalesce(foo, baz),
      |       coalesce(bar, baz),
      |       coalesce(bar, foo),
      |       coalesce(foo, bar, baz),
      |       coalesce(baz, bar, foo)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = dialect.dialect,
    )

    val integerKotlinType = when (dialect) {
      POSTGRESQL, HSQL, MYSQL -> INT
      else -> LONG
    }

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      integerKotlinType,
      DOUBLE,
      STRING,
      STRING.copy(nullable = true),
      integerKotlinType,
      STRING,
      STRING,
    ).inOrder()
  }

  @Test fun `max takes the proper type`(@TestParameter dialect: TestDialect) {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  integerVal INTEGER NOT NULL,
      |  realVal REAL NOT NULL,
      |  nullableRealVal REAL,
      |  textVal ${dialect.textType},
      |  blobVal ${dialect.blobType}
      |);
      |
      |someSelect:
      |SELECT max(integerVal, realVal, textVal, blobVal),
      |       max(integerVal, nullableRealVal, textVal, blobVal),
      |       max(integerVal, nullableRealVal, textVal),
      |       max(nullableRealVal),
      |       max(integerVal)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = dialect.dialect,
    )

    val integerKotlinType = when (dialect) {
      POSTGRESQL, HSQL, MYSQL -> INT
      else -> LONG
    }

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      ByteArray::class.asClassName().copy(nullable = true),
      ByteArray::class.asClassName().copy(nullable = true),
      String::class.asClassName().copy(nullable = true),
      DOUBLE.copy(nullable = true),
      integerKotlinType.copy(nullable = true),
    ).inOrder()
  }

  @Test fun `max returns the kotlin type for given homogeneous argument types`(@TestParameter dialect: TestDialect) {
    val file = FixtureCompiler.parseSql(
      """
      |import com.example.Foo;
      |
      |CREATE TABLE test (
      |  foo INTEGER AS Foo NOT NULL,
      |  bar INTEGER AS Foo
      |);
      |
      |someSelect:
      |SELECT max(foo),
      |       max(foo, bar)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = dialect.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      ClassName("com.example", "Foo").copy(nullable = true),
      ClassName("com.example", "Foo").copy(nullable = true),
    ).inOrder()
  }

  @Test fun `max returns the dialect type for given heterogeneous argument types`(@TestParameter dialect: TestDialect) {
    val dialectTextType = when {
      dialect.dialect.isSqlite -> "TEXT"
      else -> "VARCHAR(1)"
    }
    val file = FixtureCompiler.parseSql(
      """
      |import com.example.Foo;
      |import com.example.Bar;
      |
      |CREATE TABLE test (
      |  foo INTEGER AS Foo NOT NULL,
      |  foo2 REAL AS Foo NOT NULL,
      |  bar INTEGER AS Bar,
      |  baz $dialectTextType
      |);
      |
      |someSelect:
      |SELECT max(foo, bar),
      |       max(foo, foo2),
      |       max(foo, baz),
      |       max(bar, baz),
      |       max(foo, bar, baz)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = dialect.dialect,
    )

    val integerKotlinType = when (dialect) {
      POSTGRESQL, HSQL, MYSQL -> INT
      else -> LONG
    }

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      integerKotlinType.copy(nullable = true),
      DOUBLE.copy(nullable = true),
      STRING.copy(nullable = true),
      STRING.copy(nullable = true),
      STRING.copy(nullable = true),
    ).inOrder()
  }

  @Test fun `greatest returns the kotlin type for given homogeneous argument types`(@TestParameter dialect: TestDialect) {
    assumeFalse(dialect.dialect.isSqlite)
    val file = FixtureCompiler.parseSql(
      """
      |import com.example.Foo;
      |
      |CREATE TABLE test (
      |  foo INTEGER AS Foo NOT NULL,
      |  bar INTEGER AS Foo
      |);
      |
      |someSelect:
      |SELECT greatest(foo),
      |       greatest(foo, bar)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = dialect.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      ClassName("com.example", "Foo"),
      ClassName("com.example", "Foo"),
    ).inOrder()
  }

  @Test fun `greatest returns the dialect type for given heterogeneous argument types`(@TestParameter dialect: TestDialect) {
    assumeFalse(dialect.dialect.isSqlite)
    val file = FixtureCompiler.parseSql(
      """
                |import com.example.Foo;
                |import com.example.Bar;
                |
                |CREATE TABLE test (
                |  foo INTEGER AS Foo NOT NULL,
                |  foo2 REAL AS Foo NOT NULL,
                |  bar INTEGER AS Bar,
                |  baz VARCHAR(1)
                |);
                |
                |someSelect:
                |SELECT greatest(foo, bar),
                |       greatest(foo, foo2),
                |       greatest(foo, baz),
                |       greatest(bar, baz),
                |       greatest(foo, bar, baz)
                |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = dialect.dialect,
    )

    val integerKotlinType = when (dialect) {
      POSTGRESQL, HSQL, MYSQL -> INT
      else -> LONG
    }

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      integerKotlinType,
      DOUBLE,
      STRING,
      STRING.copy(nullable = true),
      STRING,
    ).inOrder()
  }

  @Test fun `case expression part of limit infers type`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  value TEXT
      |);
      |
      |someSelect:
      |SELECT value
      |FROM test
      |LIMIT CASE WHEN (SELECT 1) < :arg1
      |  THEN :arg2
      |  ELSE :arg3
      |  END
      |;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.parameters.size).isEqualTo(3)
    assertThat(query.parameters[0].javaType).isEqualTo(LONG)
    assertThat(query.parameters[1].javaType).isEqualTo(LONG)
    assertThat(query.parameters[2].javaType).isEqualTo(LONG)
  }

  @Test fun `min takes the proper type`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  integerVal INTEGER NOT NULL,
      |  realVal REAL NOT NULL,
      |  nullableRealVal REAL,
      |  textVal TEXT NOT NULL,
      |  blobVal BLOB NOT NULL
      |);
      |
      |someSelect:
      |SELECT min(integerVal, textVal, blobVal),
      |       min(integerVal, nullableRealVal, textVal, blobVal),
      |       min(nullableRealVal),
      |       min(blobVal, textVal),
      |       min(blobVal)
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      LONG.copy(nullable = true),
      DOUBLE.copy(nullable = true),
      DOUBLE.copy(nullable = true),
      String::class.asClassName().copy(nullable = true),
      ByteArray::class.asClassName().copy(nullable = true),
    ).inOrder()
  }

  @Test fun `min returns the kotlin type for given homogeneous argument types`(@TestParameter dialect: TestDialect) {
    val file = FixtureCompiler.parseSql(
      """
      |import com.example.Foo;
      |
      |CREATE TABLE test (
      |  foo INTEGER AS Foo NOT NULL,
      |  bar INTEGER AS Foo
      |);
      |
      |someSelect:
      |SELECT min(foo),
      |       min(foo, bar)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = dialect.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      ClassName("com.example", "Foo").copy(nullable = true),
      ClassName("com.example", "Foo").copy(nullable = true),
    ).inOrder()
  }

  @Test fun `min returns the dialect type for given heterogeneous argument types`(@TestParameter dialect: TestDialect) {
    val dialectTextType = when {
      dialect.dialect.isSqlite -> "TEXT"
      else -> "VARCHAR(1)"
    }
    val file = FixtureCompiler.parseSql(
      """
      |import com.example.Foo;
      |import com.example.Bar;
      |
      |CREATE TABLE test (
      |  foo INTEGER AS Foo NOT NULL,
      |  foo2 REAL AS Foo NOT NULL,
      |  bar INTEGER AS Bar,
      |  baz $dialectTextType
      |);
      |
      |someSelect:
      |SELECT min(foo, bar),
      |       min(foo, foo2),
      |       min(foo, baz),
      |       min(bar, baz),
      |       min(foo, bar, baz)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = dialect.dialect,
    )

    val integerKotlinType = when (dialect) {
      POSTGRESQL, HSQL, MYSQL -> INT
      else -> LONG
    }

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      integerKotlinType.copy(nullable = true),
      DOUBLE.copy(nullable = true),
      integerKotlinType.copy(nullable = true),
      integerKotlinType.copy(nullable = true),
      integerKotlinType.copy(nullable = true),
    ).inOrder()
  }

  @Test fun `least returns the kotlin type for given homogeneous argument types`(@TestParameter dialect: TestDialect) {
    assumeFalse(dialect.dialect.isSqlite)
    val file = FixtureCompiler.parseSql(
      """
      |import com.example.Foo;
      |
      |CREATE TABLE test (
      |  foo INTEGER AS Foo NOT NULL,
      |  bar INTEGER AS Foo
      |);
      |
      |someSelect:
      |SELECT least(foo),
      |       least(foo, bar)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = dialect.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      ClassName("com.example", "Foo"),
      ClassName("com.example", "Foo"),
    ).inOrder()
  }

  @Test fun `least returns the dialect type for given heterogeneous argument types`(@TestParameter dialect: TestDialect) {
    assumeFalse(dialect.dialect.isSqlite)
    val file = FixtureCompiler.parseSql(
      """
      |import com.example.Foo;
      |import com.example.Bar;
      |
      |CREATE TABLE test (
      |  foo INTEGER AS Foo NOT NULL,
      |  foo2 REAL AS Foo NOT NULL,
      |  bar INTEGER AS Bar,
      |  baz VARCHAR(1)
      |);
      |
      |someSelect:
      |SELECT least(foo, bar),
      |       least(foo, foo2),
      |       least(foo, baz),
      |       least(bar, baz),
      |       least(foo, bar, baz)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = dialect.dialect,
    )

    val integerKotlinType = when (dialect) {
      POSTGRESQL, HSQL, MYSQL -> INT
      else -> LONG
    }

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      integerKotlinType,
      DOUBLE,
      integerKotlinType,
      integerKotlinType.copy(nullable = true),
      integerKotlinType,
    ).inOrder()
  }

  @Test fun `arithmetic on nullable type`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE Test(
      |  id INTEGER PRIMARY KEY NOT NULL,
      |  timestamp INTEGER NOT NULL
      |);
      |
      |selectTimestamp:
      |SELECT MIN(timestamp) - 1 FROM Test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }.single()).isEqualTo(LONG.copy(nullable = true))
  }

  @Test fun `nullif take nullable version of given type`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  value1 INTEGER NOT NULL,
      |  value2 REAL NOT NULL
      |);
      |
      |someSelect:
      |SELECT nullif(value1, value2)
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns.single().javaType).isEqualTo(LONG.copy(nullable = true))
  }

  @Test fun `insert expression gets the right type`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  value1 TEXT,
      |  value2 TEXT
      |);
      |
      |insert:
      |INSERT INTO test
      |SELECT ?, value2
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedMutators.first()
    assertThat(query.parameters.single().javaType).isEqualTo(String::class.asClassName().copy(nullable = true))
  }

  @Test fun `insert expression gets the right type from inner query`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  value1 TEXT,
      |  value2 TEXT
      |);
      |
      |insert:
      |INSERT INTO test
      |SELECT (SELECT ?), value2
      |FROM test;
      """.trimMargin(),
      tempFolder,
    )

    val query = file.namedMutators.first()
    assertThat(query.parameters.single().javaType).isEqualTo(String::class.asClassName().copy(nullable = true))
  }

  @Test fun `null keyword makes column nullable`(@TestParameter dialect: TestDialect) {
    assumeTrue(dialect == TestDialect.MYSQL)
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  integerVal INTEGER NULL
      |);
      |
      |someSelect:
      |SELECT integerVal
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = dialect.dialect,
    )

    val query = file.namedQueries.first()
    assertThat(query.resultColumns[0].javaType).isEqualTo(INT.copy(nullable = true))
  }

  @Test fun `for each sqlite dialect inherited functions are callable`(@TestParameter dialect: TestDialect) {
    assumeTrue(dialect.dialect is SqliteDialect) // any sqlite dialect
    val file = FixtureCompiler.compileSql(
      """
    functions:
       SELECT changes(), last_insert_rowid(), sqlite_version();
      """.trimMargin(),
      tempFolder,
      overrideDialect = dialect.dialect,
    )

    assertThat(file.errors).isEmpty()
  }

  @Test fun `sqlite 3_45 jsonb functions return ByteArray`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  json_text TEXT NOT NULL,
      |  json_blob BLOB NOT NULL
      |);
      |
      |someSelect:
      |SELECT
      |  JSONB(json_text),
      |  jsonb_array(1, 'two'),
      |  jsonb_insert(json_blob, '$.a', 1),
      |  jsonb_replace(json_blob, '$.a', 2),
      |  jsonb_set(json_blob, '$.a', 3),
      |  jsonb_object('k', 'v'),
      |  jsonb_patch(json_blob, '{"b":2}'),
      |  jsonb_remove(json_blob, '$.a'),
      |  jsonb_group_array(json_text),
      |  jsonb_group_object('k', json_text),
      |  jsonb_extract(json_blob, '$.a'),
      |  CAST(jsonb_extract(json_blob, '$.total') AS INTEGER),
      |  CAST(jsonb_extract(json_blob, '$.alpha') AS TEXT)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = TestDialect.SQLITE_3_45.dialect,
    )

    val byteArray = ByteArray::class.asClassName()
    val query = file.namedQueries.first()
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      byteArray,
      byteArray,
      byteArray,
      byteArray,
      byteArray,
      byteArray,
      byteArray,
      byteArray,
      byteArray,
      byteArray,
      byteArray.copy(nullable = true),
      LONG.copy(nullable = true),
      STRING.copy(nullable = true),
    ).inOrder()
  }

  @Test fun `sqlite 3_45 json functions and operators resolve types without json module`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  json_text TEXT NOT NULL,
      |  json_blob BLOB NOT NULL
      |);
      |
      |someSelect:
      |SELECT
      |  json(json_blob),
      |  json_extract(json_blob, '$.a'),
      |  json_array_length(json_blob),
      |  json_error_position(json_blob),
      |  json_valid(json_blob),
      |  json_text -> '$.a',
      |  json_text ->> '$.a',
      |  json_blob -> '$.a',
      |  json_blob ->> '$.a',
      |  row_number() OVER ()
      |FROM test;
      |
      |aggregateSelect:
      |SELECT group_concat(json_text, ',' ORDER BY json_text)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = TestDialect.SQLITE_3_45.dialect,
    )

    val query = file.namedQueries[0]
    assertThat(query.resultColumns.map { it.javaType }).containsExactly(
      STRING,
      STRING.copy(nullable = true),
      LONG,
      LONG,
      BOOLEAN,
      STRING.copy(nullable = true),
      STRING.copy(nullable = true),
      STRING.copy(nullable = true),
      STRING.copy(nullable = true),
      LONG,
    ).inOrder()

    val aggregateQuery = file.namedQueries[1]
    assertThat(aggregateQuery.resultColumns.map { it.javaType }).containsExactly(
      STRING.copy(nullable = true),
    ).inOrder()
  }

  @Test fun `sqlite 3_45 jsonb bind arguments infer expected types`() {
    val file = FixtureCompiler.parseSql(
      """
      |CREATE TABLE test (
      |  json_blob BLOB NOT NULL
      |);
      |
      |someSelect:
      |SELECT
      |  json_blob -> ?,
      |  json_blob ->> ?,
      |  jsonb(?),
      |  jsonb_array(?),
      |  jsonb_object('k', ?),
      |  jsonb_object('k', jsonb(?)),
      |  jsonb_extract(?, ?),
      |  jsonb_set(json_blob, ?, ?),
      |  jsonb_insert(json_blob, ?, ?),
      |  jsonb_replace(json_blob, ?, ?),
      |  jsonb_remove(?, ?),
      |  jsonb_patch(json_blob, ?),
      |  json_valid(?, ?),
      |  json_array_length(?, ?)
      |FROM test;
      |
      |groupSelect:
      |SELECT
      |  jsonb_group_array(?),
      |  jsonb_group_object(?, ?)
      |FROM test;
      """.trimMargin(),
      tempFolder,
      dialect = TestDialect.SQLITE_3_45.dialect,
    )

    val query = file.namedQueries[0]
    assertThat(query.parameters.map { it.javaType }).containsExactly(
      STRING,
      STRING,
      STRING,
      STRING,
      STRING,
      STRING,
      STRING,
      STRING,
      STRING,
      STRING,
      STRING,
      STRING,
      STRING,
      STRING,
      STRING,
      STRING,
      STRING,
      STRING,
      LONG,
      STRING,
      STRING,
    ).inOrder()

    val groupQuery = file.namedQueries[1]
    assertThat(groupQuery.parameters.map { it.javaType }).containsExactly(
      STRING,
      STRING,
      STRING,
    ).inOrder()
  }

  @Test fun `sqlite 3_45 supports json_each and json_tree on blob columns`() {
    val file = FixtureCompiler.compileSql(
      """
      |CREATE TABLE test (
      |  json_blob BLOB NOT NULL
      |);
      |
      |eachKey:
      |SELECT json_each.key, json_each.value
      |FROM test, json_each(test.json_blob);
      |
      |treeAtom:
      |SELECT tree.fullkey, tree.atom
      |FROM test, json_tree(test.json_blob) AS tree;
      """.trimMargin(),
      tempFolder,
      overrideDialect = TestDialect.SQLITE_3_45.dialect,
    )

    assertThat(file.errors).isEmpty()
  }
}
