package com.squareup.sqldelight.driver.test

import app.cash.sqldelight.Query
import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame

abstract class TransacterTest {
  protected lateinit var transacter: TransacterImpl
  protected lateinit var driver: SqlDriver

  abstract fun setupDatabase(schema: SqlSchema<QueryResult.Value<Unit>>): SqlDriver

  @BeforeTest fun setup() {
    val driver = setupDatabase(
      object : SqlSchema<QueryResult.Value<Unit>> {
        override val version = 1L
        override fun create(driver: SqlDriver): QueryResult.Value<Unit> = QueryResult.Unit
        override fun migrate(
          driver: SqlDriver,
          oldVersion: Long,
          newVersion: Long,
          vararg callbacks: AfterVersion,
        ): QueryResult.Value<Unit> = QueryResult.Unit
      },
    )
    transacter = object : TransacterImpl(driver) {}
    this.driver = driver
  }

  @AfterTest fun teardown() {
    driver.close()
  }

  @Test
  fun afterCommitRunsAfterTransactionCommits() {
    var counter = 0
    transacter.transaction {
      afterCommit { counter++ }
      assertEquals(0, counter)
    }

    assertEquals(1, counter)
  }

  @Test
  fun afterCommitDoesNotRunAfterTransactionRollbacks() {
    var counter = 0
    transacter.transaction {
      afterCommit { counter++ }
      assertEquals(0, counter)
      rollback()
    }

    assertEquals(0, counter)
  }

  @Test
  fun afterCommitRunsAfterEnclosingTransactionCommits() {
    var counter = 0
    transacter.transaction {
      afterCommit { counter++ }
      assertEquals(0, counter)

      transaction {
        afterCommit { counter++ }
        assertEquals(0, counter)
      }

      assertEquals(0, counter)
    }

    assertEquals(2, counter)
  }

  @Test
  fun afterCommitDoesNotRunInNestedTransactionWhenEnclosingRollsBack() {
    var counter = 0
    transacter.transaction {
      afterCommit { counter++ }
      assertEquals(0, counter)

      transaction {
        afterCommit { counter++ }
      }

      rollback()
    }

    assertEquals(0, counter)
  }

  @Test
  fun afterCommitDoesNotRunInNestedTransactionWhenNestedRollsBack() {
    var counter = 0
    transacter.transaction {
      afterCommit { counter++ }
      assertEquals(0, counter)

      transaction {
        afterCommit { counter++ }
        rollback()
      }

      throw AssertionError()
    }

    assertEquals(0, counter)
  }

  @Test
  fun afterRollbackNoOpsIfTheTransactionNeverRollsBack() {
    var counter = 0
    transacter.transaction {
      afterRollback { counter++ }
    }

    assertEquals(0, counter)
  }

  @Test
  fun afterRollbackRunsAfterARollbackOccurs() {
    var counter = 0
    transacter.transaction {
      afterRollback { counter++ }
      rollback()
    }

    assertEquals(1, counter)
  }

  @Test
  fun afterRollbackRunsAfterAnInnerTransactionRollsBack() {
    var counter = 0
    transacter.transaction {
      afterRollback { counter++ }
      transaction {
        rollback()
      }
      throw AssertionError()
    }

    assertEquals(1, counter)
  }

  @Test
  fun afterRollbackRunsInAnInnerTransactionWhenTheOuterTransactionRollsBack() {
    var counter = 0
    transacter.transaction {
      transaction {
        afterRollback { counter++ }
      }
      rollback()
    }

    assertEquals(1, counter)
  }

  @Test
  fun transactionsCloseThemselvesOutProperly() {
    var counter = 0
    transacter.transaction {
      afterCommit { counter++ }
    }

    transacter.transaction {
      afterCommit { counter++ }
    }

    assertEquals(2, counter)
  }

  @Test
  fun settingNoEnclosingFailsIfThereIsACurrentlyRunningTransaction() {
    transacter.transaction(noEnclosing = true) {
      assertFailsWith<IllegalStateException> {
        transacter.transaction(noEnclosing = true) {
          throw AssertionError()
        }
      }
    }
  }

  @Test
  fun settingNoEnclosingFailurePreservesEnclosingTransaction() {
    var listenerNotifications = 0
    val listener = Query.Listener { listenerNotifications++ }
    driver.addListener("test", listener = listener)

    val notifyingTransacter = object : TransacterImpl(driver) {
      fun notifyTestTable() {
        notifyQueries(1) { emit -> emit("test") }
      }
    }

    var nestedAfterCommitCalls = 0
    notifyingTransacter.transaction(noEnclosing = true) {
      val outerTransaction = assertNotNull(driver.currentTransaction())

      val failure = assertFailsWith<IllegalStateException> {
        notifyingTransacter.transaction(noEnclosing = true) {
          throw AssertionError()
        }
      }
      assertEquals("Already in a transaction", failure.message)
      assertSame(outerTransaction, driver.currentTransaction())

      notifyingTransacter.notifyTestTable()
      assertEquals(0, listenerNotifications)

      transaction {
        afterCommit { nestedAfterCommitCalls++ }
      }
      assertEquals(0, nestedAfterCommitCalls)
    }

    assertEquals(1, listenerNotifications)
    assertEquals(1, nestedAfterCommitCalls)
    assertNull(driver.currentTransaction())
  }

  @Test
  fun anExceptionThrownInPostRollbackFunctionIsSuppressedByTheExceptionInTheMainBody() {
    class ExceptionA : RuntimeException()
    class ExceptionB : RuntimeException()
    val t = assertFailsWith<ExceptionB> {
      transacter.transaction {
        afterRollback {
          throw ExceptionA()
        }
        throw ExceptionB()
      }
    }
    assertIs<ExceptionA>(t.suppressedExceptions.single())
  }

  @Test
  fun weCanReturnAValueFromATransaction() {
    val result: String = transacter.transactionWithResult {
      return@transactionWithResult "sup"
    }

    assertEquals(result, "sup")
  }

  @Test
  fun weCanRollbackWithValueFromATransaction() {
    val result: String = transacter.transactionWithResult {
      rollback("rollback")

      @Suppress("UNREACHABLE_CODE")
      return@transactionWithResult "sup"
    }

    assertEquals(result, "rollback")
  }
}
