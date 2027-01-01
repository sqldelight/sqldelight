package app.cash.sqldelight.core

import app.cash.sqldelight.dialects.postgresql.PostgreSqlDialect
import app.cash.sqldelight.test.util.FixtureCompiler
import com.google.common.truth.Truth.assertThat
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class IgnorableReturnValueTest {
  @get:Rule val tempFolder = TemporaryFolder()

  @Test fun `mutator results are not marked ignorable by default`() {
    assertThat(queries()).doesNotContain("IgnorableReturnValue")
  }

  @Test fun `earlier Kotlin targets omit the annotation`() {
    assertThat(queries("2.4")).doesNotContain("IgnorableReturnValue")
  }

  @Test fun `only individual mutators have ignorable results`() {
    val source = queries("2.5")
    assertThat(source).contains("@IgnorableReturnValue\n  public fun insertRow")
    assertThat(source).contains("@IgnorableReturnValue\n  public fun updateRow")
    assertThat(source).contains("@IgnorableReturnValue\n  public fun deleteRow")
    assertThat(source.lines().count { it.trim() == "@IgnorableReturnValue" }).isEqualTo(3)
  }

  @Test fun `async row counts are ignorable but deferred transactions are not`() {
    val source = queries("2.6", async = true)
    assertThat(source).contains("@IgnorableReturnValue\n  public suspend fun insertRow")
    assertThat(source).contains("@IgnorableReturnValue\n  public suspend fun updateRow")
    assertThat(source).contains("@IgnorableReturnValue\n  public suspend fun deleteRow")
    assertThat(source).doesNotContain("@IgnorableReturnValue\n  public suspend fun replaceRow")
    assertThat(source).contains("suspend fun replaceRow(): QueryResult.AsyncValue<Long>")
    assertThat(source.lines().count { it.trim() == "@IgnorableReturnValue" }).isEqualTo(3)
  }

  private fun queries(version: String? = null, async: Boolean = false): String {
    val result = FixtureCompiler.compileSql(
      """
      |CREATE TABLE data (id INTEGER NOT NULL PRIMARY KEY);
      |
      |insertRow:
      |INSERT INTO data VALUES (1);
      |
      |updateRow:
      |UPDATE data SET id = 2;
      |
      |deleteRow:
      |DELETE FROM data;
      |
      |selectRows:
      |SELECT * FROM data;
      |
      |insertReturning:
      |INSERT INTO data VALUES (1) RETURNING *;
      |
      |replaceRow {
      |  DELETE FROM data;
      |  INSERT INTO data VALUES (1);
      |}
      """.trimMargin(),
      tempFolder,
      overrideDialect = PostgreSqlDialect(),
      generateAsync = async,
      kotlinLanguageVersion = version,
    )
    assertThat(result.errors).isEmpty()
    return result.compilerOutput.getValue(File(result.outputDirectory, "com/example/TestQueries.kt")).toString()
  }
}
