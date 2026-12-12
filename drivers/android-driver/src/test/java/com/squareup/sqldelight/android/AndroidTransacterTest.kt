package com.squareup.sqldelight.android

import android.database.sqlite.SQLiteDatabaseLockedException
import android.database.sqlite.SQLiteException
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider.getApplicationContext
import app.cash.sqldelight.Transacter
import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.TransactionWithReturn
import app.cash.sqldelight.TransactionWithoutReturn
import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.squareup.sqldelight.driver.test.TransacterTest
import java.util.concurrent.Semaphore
import kotlin.concurrent.thread
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AndroidTransacterTest : TransacterTest() {
  @get:Rule
  val tempFolder = TemporaryFolder()

  private lateinit var factory: AssertableSupportSQLiteOpenHelperFactory

  override fun setupDatabase(schema: SqlSchema<QueryResult.Value<Unit>>): SqlDriver {
    factory = AssertableSupportSQLiteOpenHelperFactory()
    return AndroidSqliteDriver(schema, getApplicationContext(), factory = factory)
  }

  @Test fun `detect the afterRollback call has escaped the original transaction thread in transaction()`() {
    assertChecksThreadConfinement<TransactionWithoutReturn>(
      scope = { transaction(false, it) },
      block = { afterRollback {} },
    )
  }

  @Test fun `detect the afterCommit call has escaped the original transaction thread in transaction()`() {
    assertChecksThreadConfinement<TransactionWithoutReturn>(
      scope = { transaction(false, it) },
      block = { afterCommit {} },
    )
  }

  @Test fun `detect the rollback call has escaped the original transaction thread in transaction()`() {
    assertChecksThreadConfinement<TransactionWithoutReturn>(
      scope = { transaction(false, it) },
      block = { rollback() },
    )
  }

  @Test fun `detect the afterRollback call has escaped the original transaction thread in transactionWithReturn()`() {
    assertChecksThreadConfinement<TransactionWithReturn<Unit>>(
      scope = { transactionWithResult(false, it) },
      block = { afterRollback {} },
    )
  }

  @Test fun `detect the afterCommit call has escaped the original transaction thread in transactionWithReturn()`() {
    assertChecksThreadConfinement<TransactionWithReturn<Unit>>(
      scope = { transactionWithResult(false, it) },
      block = { afterCommit {} },
    )
  }

  @Test fun `detect the rollback call has escaped the original transaction thread in transactionWithReturn()`() {
    assertChecksThreadConfinement<TransactionWithReturn<Unit>>(
      scope = { transactionWithResult<Unit>(false, it) },
      block = { rollback(Unit) },
    )
  }

  @Test fun `currentTransaction stays null when beginTransactionNonExclusive throws`() {
    factory.onBeginTransaction = { throw SQLiteException("database is locked") }

    val failure = assertThrows(SQLiteException::class.java) {
      transacter.transaction { throw AssertionError() }
    }
    assertEquals("database is locked", failure.message)
    assertNull(driver.currentTransaction())

    factory.onBeginTransaction = null
    var afterCommitCalls = 0
    transacter.transaction(noEnclosing = true) {
      afterCommit { afterCommitCalls++ }
    }
    assertEquals(1, afterCommitCalls)
    assertNull(driver.currentTransaction())
  }

  @Test fun `currentTransaction stays null when opening writableDatabase throws on first transaction`() {
    factory.onOpenWritableDatabase = { throw SQLiteException("unable to open database file") }

    val failure = assertThrows(SQLiteException::class.java) {
      transacter.transaction { throw AssertionError() }
    }
    assertEquals("unable to open database file", failure.message)
    assertNull(driver.currentTransaction())

    factory.onOpenWritableDatabase = null
    var afterCommitCalls = 0
    transacter.transaction(noEnclosing = true) {
      afterCommit { afterCommitCalls++ }
    }
    assertEquals(1, afterCommitCalls)
    assertNull(driver.currentTransaction())
  }

  @Test fun `currentTransaction stays null when SQLite returns SQLITE_BUSY on BEGIN`() {
    val busySchema = object : SqlSchema<QueryResult.Value<Unit>> {
      override val version: Long = 1

      override fun create(driver: SqlDriver): QueryResult.Value<Unit> {
        driver.execute(null, "CREATE TABLE test (id INTEGER PRIMARY KEY);", 0)
        return QueryResult.Unit
      }

      override fun migrate(
        driver: SqlDriver,
        oldVersion: Long,
        newVersion: Long,
        vararg callbacks: AfterVersion,
      ) = QueryResult.Unit
    }
    val dbPath = tempFolder.newFile("busy.db").absolutePath
    val callback = object : AndroidSqliteDriver.Callback(busySchema) {
      override fun onOpen(db: SupportSQLiteDatabase) {
        db.query("PRAGMA busy_timeout = 0").close()
      }
    }
    val driverA = AndroidSqliteDriver(busySchema, getApplicationContext(), name = dbPath, callback = callback)
    val driverB = AndroidSqliteDriver(busySchema, getApplicationContext(), name = dbPath, callback = callback)
    val transacterA = object : TransacterImpl(driverA) {}
    val transacterB = object : TransacterImpl(driverB) {}

    fun countRows(target: SqlDriver): Long = target.executeQuery(
      identifier = null,
      sql = "SELECT count(*) FROM test",
      mapper = { cursor ->
        assertTrue(cursor.next().value)
        QueryResult.Value(cursor.getLong(0)!!)
      },
      parameters = 0,
    ).value

    try {
      // Open driverA first so the failure happens in beginTransactionNonExclusive(), not DB open.
      assertEquals(0L, countRows(driverA))

      transacterB.transaction {
        driverB.execute(null, "INSERT INTO test (id) VALUES (1)", 0)

        val failure = assertThrows(SQLiteDatabaseLockedException::class.java) {
          transacterA.transaction { throw AssertionError() }
        }
        assertTrue(
          "Unexpected SQLiteDatabaseLockedException message: ${failure.message}",
          failure.message?.contains("database is locked") == true,
        )
        assertNull(driverA.currentTransaction())
        assertNotNull(driverB.currentTransaction())
      }
      assertNull(driverB.currentTransaction())

      var afterCommitCalls = 0
      transacterA.transaction(noEnclosing = true) {
        driverA.execute(null, "INSERT INTO test (id) VALUES (2)", 0)
        afterCommit { afterCommitCalls++ }
      }
      assertEquals(1, afterCommitCalls)
      assertEquals(2L, countRows(driverA))
      assertNull(driverA.currentTransaction())
    } finally {
      driverB.close()
      driverA.close()
    }
  }

  private inline fun <T> assertChecksThreadConfinement(
    crossinline scope: Transacter.(T.() -> Unit) -> Unit,
    crossinline block: T.() -> Unit,
  ) {
    lateinit var thread: Thread
    var result: Result<Unit>? = null
    val semaphore = Semaphore(0)

    transacter.scope {
      thread = thread {
        result = runCatching {
          this@scope.block()
        }

        semaphore.release()
      }
    }

    semaphore.acquire()
    thread.interrupt()
    assertThrows(IllegalStateException::class.java) {
      result!!.getOrThrow()
    }
  }
}
