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

  @Test fun `older tooling models have no target language version`() {
    val model = properties(fixture)
    val previous = model.copy(currentVersion = "2.4.0")
    assertThat(model.databases).hasSize(2)
    for (database in model.databases) {
      assertThat(GradleCompatibility.readKotlinLanguageVersion(model, database)).isEqualTo("2.5")
      assertThat(GradleCompatibility.readKotlinLanguageVersion(previous, database)).isNull()
    }
  }

  @Test fun `the target language version applies to all databases`() {
    val runner = GradleRunner.create().withCommonConfiguration(fixture)
    val generated = File(fixture, "build/generated/sqldelight/code")
    val first = File(generated, "Database/main/com/sample/TestQueries.kt")
    val second = File(generated, "OtherDatabase/main/com/other/OtherQueries.kt")

    val kotlinVersion = "-PoverwriteKotlinVersion=2.5.0"
    runner.withArguments("compileKotlin", kotlinVersion).build()
    assertThat(first.readText()).contains("@IgnorableReturnValue")
    assertThat(second.readText()).contains("@IgnorableReturnValue")

    runner.withArguments(
      "generateMainDatabaseInterface",
      "generateMainOtherDatabaseInterface",
      kotlinVersion,
      "-PtargetLanguage=2.4",
    ).build()
    assertThat(first.readText()).doesNotContain("IgnorableReturnValue")
    assertThat(second.readText()).doesNotContain("IgnorableReturnValue")
  }

  @Test fun `rejects patch versions as language targets`() {
    val failure = GradleRunner.create()
      .withCommonConfiguration(fixture)
      .withArguments("generateMainDatabaseInterface", "-PtargetLanguage=2.5.0")
      .buildAndFail()
    assertThat(failure.output).contains("Expected kotlinLanguageVersion in major.minor format")
  }
}
