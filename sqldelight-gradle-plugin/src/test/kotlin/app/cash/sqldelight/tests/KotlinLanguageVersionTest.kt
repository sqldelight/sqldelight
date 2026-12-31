package app.cash.sqldelight.tests

import app.cash.sqldelight.core.GradleCompatibility
import app.cash.sqldelight.properties
import app.cash.sqldelight.withCommonConfiguration
import com.google.common.truth.Truth.assertThat
import java.io.File
import org.gradle.testkit.runner.GradleRunner
import org.junit.Test

class KotlinLanguageVersionTest {
  private val fixture = File("src/test/kotlin-language-version").absoluteFile

  @Test fun `older tooling models have no Kotlin generation options`() {
    val model = properties(fixture)
    val database = model.databases.single { it.className == "LegacyDatabase" }
    assertThat(GradleCompatibility.readKotlinLanguageVersion(model, database)).isEqualTo("2.1")
    assertThat(GradleCompatibility.readGenerateIgnorableReturnValue(model, database)).isTrue()

    val previous = model.copy(currentVersion = "2.4.0")
    assertThat(GradleCompatibility.readKotlinLanguageVersion(previous, database)).isNull()
    assertThat(GradleCompatibility.readGenerateIgnorableReturnValue(previous, database)).isFalse()
  }

  @Test fun `mutator annotations require both a supported language version and the checker`() {
    val runner = GradleRunner.create().withCommonConfiguration(fixture)
    val queries = File(fixture, "build/generated/sqldelight/code/Database/main/com/sample/TestQueries.kt")

    fun generate(vararg options: String): String {
      runner.withArguments("generateMainDatabaseInterface", *options).build()
      return queries.readText()
    }

    assertThat(generate("-Pchecker")).doesNotContain("IgnorableReturnValue")
    assertThat(generate("-Pchecker", "-PtargetLanguage=2.1")).doesNotContain("IgnorableReturnValue")
    assertThat(generate("-Pchecker", "-PtargetLanguage=2.2")).contains("@IgnorableReturnValue")
    runner.withArguments("compileKotlin", "-Pchecker", "-PtargetLanguage=2.2").build()
    val legacy = File(fixture, "build/generated/sqldelight/code/LegacyDatabase/main/com/legacy/LegacyQueries.kt")
    assertThat(legacy.readText()).doesNotContain("IgnorableReturnValue")
    assertThat(generate("-PtargetLanguage=2.4")).doesNotContain("IgnorableReturnValue")
  }

  @Test fun `rejects patch versions as language targets`() {
    val failure = GradleRunner.create()
      .withCommonConfiguration(fixture)
      .withArguments("generateMainDatabaseInterface", "-PtargetLanguage=2.2.0")
      .buildAndFail()
    assertThat(failure.output).contains("Expected kotlinLanguageVersion in major.minor format")
  }
}
