package app.cash.sqldelight.intellij

import app.cash.sqldelight.core.SqlDelightDatabaseProperties
import app.cash.sqldelight.core.lang.SqlDelightQueriesFile
import com.google.common.truth.Truth.assertThat

class SourceSetsTest : SqlDelightProjectTestCase() {
  fun testKotlinOptionsAreLocalToTheFileIndex() {
    val defaults = configurePropertiesFile()
    val configured = object : SqlDelightDatabaseProperties by defaults {
      override val kotlinLanguageVersion = "2.4"
      override val generateIgnorableReturnValue = true
    }

    val first = FileIndex(configured, tempRoot)
    val second = FileIndex(defaults, tempRoot)
    assertThat(first.kotlinLanguageVersion).isEqualTo(KotlinVersion(2, 4))
    assertThat(first.generateIgnorableReturnValue).isTrue()
    assertThat(second.kotlinLanguageVersion).isNull()
    assertThat(second.generateIgnorableReturnValue).isFalse()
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
