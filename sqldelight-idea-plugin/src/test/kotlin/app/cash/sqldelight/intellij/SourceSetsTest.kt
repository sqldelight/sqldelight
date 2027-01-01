package app.cash.sqldelight.intellij

import app.cash.sqldelight.core.SqlDelightDatabaseProperties
import app.cash.sqldelight.core.lang.SqlDelightQueriesFile
import app.cash.sqldelight.intellij.resolvers.kotlinLanguageVersionOrNull
import com.google.common.truth.Truth.assertThat
import org.gradle.tooling.model.UnsupportedMethodException

class SourceSetsTest : SqlDelightProjectTestCase() {
  fun testOlderGradleModelsHaveNoKotlinTarget() {
    val database = object : SqlDelightDatabaseProperties by configurePropertiesFile() {
      override val kotlinLanguageVersion: String?
        get() = throw UnsupportedMethodException("getKotlinLanguageVersion")
    }

    assertThat(database.kotlinLanguageVersionOrNull()).isNull()
  }

  fun testKotlinOptionsAreLocalToTheFileIndex() {
    val defaults = configurePropertiesFile()
    val configured = object : SqlDelightDatabaseProperties by defaults {
      override val kotlinLanguageVersion = "2.5"
    }

    val first = FileIndex(configured, tempRoot)
    val second = FileIndex(defaults, tempRoot)
    assertThat(first.kotlinLanguageVersion).isEqualTo(KotlinVersion(2, 5))
    assertThat(second.kotlinLanguageVersion).isNull()
  }

  fun testDebugDoesntSeeRelease() {
    val debugFile = myFixture.configureFromTempProjectFile("src/debug/sqldelight/com/example/Debug.sq") as SqlDelightQueriesFile

    val filesSeen = mutableListOf<String>()
    debugFile.iterateSqlFiles {
      filesSeen.add(it.name)
    }
    assertThat(filesSeen).containsExactly("Main.sq", "Debug.sq")
  }

  fun testProductionDoesntSeeInternal() {
    val debugFile = myFixture.configureFromTempProjectFile("src/production/sqldelight/com/example/Production.sq") as SqlDelightQueriesFile

    val filesSeen = mutableListOf<String>()
    debugFile.iterateSqlFiles {
      filesSeen.add(it.name)
    }
    assertThat(filesSeen).containsExactly("Main.sq", "Production.sq")
  }

  fun testProductionReleaseSeesOnlyItsSourceSet() {
    val debugFile = myFixture.configureFromTempProjectFile("src/productionRelease/sqldelight/com/example/ProductionRelease.sq") as SqlDelightQueriesFile

    val filesSeen = mutableListOf<String>()
    debugFile.iterateSqlFiles {
      filesSeen.add(it.name)
    }
    assertThat(filesSeen).containsExactly("Main.sq", "Production.sq", "Release.sq", "ProductionRelease.sq")
  }
}
