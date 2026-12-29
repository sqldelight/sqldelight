package app.cash.sqldelight.tests

import app.cash.sqldelight.withCommonConfiguration
import com.google.common.truth.Truth.assertThat
import java.io.File
import org.gradle.testkit.runner.GradleRunner
import org.junit.Test

class KotlinLanguageVersionTest {
  @Test fun `mutator annotations require both a supported language version and the checker`() {
    val fixture = File("src/test/kotlin-language-version")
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

    val failure = runner.withArguments("generateMainDatabaseInterface", "-PtargetLanguage=2.2.0").buildAndFail()
    assertThat(failure.output).contains("Expected kotlinLanguageVersion in major.minor format")
  }
}
