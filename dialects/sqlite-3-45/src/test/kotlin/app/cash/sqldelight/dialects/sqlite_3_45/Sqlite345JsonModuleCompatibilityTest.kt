package app.cash.sqldelight.dialects.sqlite_3_45

import app.cash.sqldelight.dialects.sqlite.json.module.JsonModule
import app.cash.sqldelight.dialects.sqlite.json.module.SqliteJsonTestFixtures
import com.alecstrong.sql.psi.test.fixtures.FixturesTest
import java.io.File
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import org.junit.runners.Parameterized.Parameters

@RunWith(Parameterized::class)
class Sqlite345JsonModuleCompatibilityTest(name: String, fixtureRoot: File) : FixturesTest(name, fixtureRoot) {
  override val replaceRules = emptyArray<Pair<String, String>>()

  override fun setupDialect() {
    SqliteDialect().setup()
    JsonModule().setup()
  }

  companion object {
    @Suppress("unused")
    // Used by Parameterized JUnit runner reflectively.
    @Parameters(name = "{0}")
    @JvmStatic
    fun parameters() = SqliteJsonTestFixtures.fixtures + SqliteTestFixtures.fixtures
  }
}
