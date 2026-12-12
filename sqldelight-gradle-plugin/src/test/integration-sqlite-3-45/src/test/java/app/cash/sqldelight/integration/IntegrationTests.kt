package app.cash.sqldelight.integration

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver.Companion.IN_MEMORY
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test

class IntegrationTests {
  private lateinit var jsonbQueries: JsonbQueries

  @Before fun before() {
    val database = JdbcSqliteDriver(IN_MEMORY)
    QueryWrapper.Schema.create(database)

    val queryWrapper = QueryWrapper(database)
    jsonbQueries = queryWrapper.jsonbQueries
  }

  @Test fun jsonbRoundTripAndOperators() {
    jsonbQueries.insert("""{"alpha":"abc","items":[1,2]}""", """{"alpha":"abc"}""")
    jsonbQueries.insert("""{}""", "{}")

    val typesAndText = jsonbQueries.selectTypeAndText().executeAsList()
    assertThat(typesAndText.first().dataType).isEqualTo("blob")
    assertThat(typesAndText.first().data_).isNotEmpty()
    assertThat(typesAndText.first().asText).isEqualTo("""{"alpha":"abc","items":[1,2]}""")

    val arrows = jsonbQueries.selectArrow().executeAsList()
    assertThat(arrows.first().a).isEqualTo(""""abc"""")
    assertThat(arrows.first().aa).isEqualTo("abc")
    assertThat(arrows.first().ta).isEqualTo(""""abc"""")
    assertThat(arrows.first().taa).isEqualTo("abc")
    assertThat(arrows.last().a).isNull()
    assertThat(arrows.last().aa).isNull()

    val bindArrows = jsonbQueries.selectArrowBindArgs("alpha", "alpha").executeAsList()
    assertThat(bindArrows.first().a).isEqualTo(""""abc"""")
    assertThat(bindArrows.first().aa).isEqualTo("abc")
  }

  @Test fun jsonbTransformsConstructorsAndAggregates() {
    jsonbQueries.insert("""{"alpha":"abc","total":42,"items":[1,2]}""", "one")
    jsonbQueries.insert("""{"alpha":"xyz"}""", "two")

    val transformed = jsonbQueries.selectJsonbTransform("$.alpha", "$.items").executeAsList().first()
    assertThat(transformed.updated).isEqualTo("""{"alpha":"updated","total":42,"items":[1,2]}""")
    assertThat(transformed.inserted).isEqualTo("""{"alpha":"abc","total":42,"items":[1,2],"added":42}""")
    assertThat(transformed.replaced).isEqualTo("""{"alpha":"replaced","total":42,"items":[1,2]}""")
    assertThat(transformed.removed).isEqualTo("""{"alpha":"abc","total":42}""")
    assertThat(transformed.patched).isEqualTo("""{"alpha":"abc","total":42,"items":[1,2],"beta":true}""")

    val constructed = jsonbQueries.selectJsonbConstructors(
      "two",
      "hello",
      """{"x":1}""",
      """{"patched":true}""",
      "$.items",
      "$.items",
    ).executeAsOne()
    assertThat(constructed.arr).isEqualTo("""[1,"two"]""")
    assertThat(constructed.obj).isEqualTo("""{"k":"hello"}""")
    assertThat(constructed.nestedObj).isEqualTo("""{"k":{"x":1}}""")
    assertThat(constructed.patched).isEqualTo("""{"alpha":"abc","total":42,"items":[1,2],"patched":true}""")
    assertThat(constructed.extractedBlob).isNotNull()
    assertThat(constructed.extractedText).isEqualTo("[1,2]")

    val extractedCast = jsonbQueries.selectJsonbExtractCast().executeAsOne()
    assertThat(extractedCast.total).isEqualTo(42L)
    assertThat(extractedCast.alpha).isEqualTo("abc")
    assertThat(extractedCast.missingTotal).isNull()

    val aggregated = jsonbQueries.selectJsonbAggregates().executeAsOne()
    assertThat(aggregated.arr).isEqualTo("""["one","two"]""")
    assertThat(aggregated.obj).isEqualTo("""{"k1":"one","k2":"two"}""")
  }

  @Test fun jsonValidationAndTableFunctions() {
    jsonbQueries.insert("""{"alpha":"abc","items":[1,2]}""", """{"alpha":"abc"}""")

    val validation = jsonbQueries.selectValidation(4).executeAsOne()
    assertThat(validation.validText).isTrue()
    assertThat(validation.validDefault).isFalse()
    assertThat(validation.validJsonb).isTrue()
    assertThat(validation.errPos).isEqualTo(0L)

    val eachRows = jsonbQueries.selectEach().executeAsList()
    assertThat(eachRows).containsExactly(
      SelectEach("alpha", "abc"),
      SelectEach("items", "[1,2]"),
    ).inOrder()

    val treeRows = jsonbQueries.selectTree().executeAsList()
    assertThat(treeRows).containsExactly(
      SelectTree("$.alpha", "abc"),
      SelectTree("$.items[0]", "1"),
      SelectTree("$.items[1]", "2"),
    ).inOrder()
  }
}
