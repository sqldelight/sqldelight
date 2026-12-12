package com.squareup.sqldelight

import app.cash.sqldelight.Query
import app.cash.sqldelight.SuspendingTransacterImpl
import app.cash.sqldelight.Transacter.Transaction
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlPreparedStatement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlinx.coroutines.test.runTest

class SuspendingTransacterTest {
  @Test
  fun settingNoEnclosingFailurePreservesEnclosingTransaction() = runTest {
    val driver = InMemoryAsyncSqlDriver()
    var listenerNotifications = 0
    driver.addListener("test", listener = Query.Listener { listenerNotifications++ })

    val transacter = object : SuspendingTransacterImpl(driver) {
      fun notifyTestTable() {
        notifyQueries(1) { emit -> emit("test") }
      }
    }

    var nestedAfterCommitCalls = 0
    transacter.transaction(noEnclosing = true) {
      val outerTransaction = assertNotNull(driver.currentTransaction())

      val failure = assertFailsWith<IllegalStateException> {
        transacter.transaction(noEnclosing = true) {
          throw AssertionError()
        }
      }
      assertEquals("Already in a transaction", failure.message)
      assertSame(outerTransaction, driver.currentTransaction())

      transacter.notifyTestTable()
      assertEquals(0, listenerNotifications)

      transactionWithResult {
        afterCommit { nestedAfterCommitCalls++ }
      }
      assertEquals(0, nestedAfterCommitCalls)
    }

    assertEquals(1, listenerNotifications)
    assertEquals(1, nestedAfterCommitCalls)
    assertNull(driver.currentTransaction())
  }
}

private class InMemoryAsyncSqlDriver : SqlDriver {
  private val listeners = mutableMapOf<String, MutableSet<Query.Listener>>()
  private var transaction: Transaction? = null

  override fun <R> executeQuery(
    identifier: Int?,
    sql: String,
    mapper: (SqlCursor) -> QueryResult<R>,
    parameters: Int,
    binders: (SqlPreparedStatement.() -> Unit)?,
  ): QueryResult<R> = throw UnsupportedOperationException()

  override fun execute(
    identifier: Int?,
    sql: String,
    parameters: Int,
    binders: (SqlPreparedStatement.() -> Unit)?,
  ): QueryResult<Long> = QueryResult.AsyncValue { 0L }

  override fun newTransaction(): QueryResult<Transaction> = QueryResult.AsyncValue {
    val enclosing = transaction
    val next = object : Transaction() {
      override val enclosingTransaction: Transaction? = enclosing

      override fun endTransaction(successful: Boolean): QueryResult<Unit> = QueryResult.AsyncValue {
        transaction = enclosingTransaction
      }
    }
    transaction = next
    next
  }

  override fun currentTransaction(): Transaction? = transaction

  override fun addListener(vararg queryKeys: String, listener: Query.Listener) {
    queryKeys.forEach { listeners.getOrPut(it) { mutableSetOf() }.add(listener) }
  }

  override fun removeListener(vararg queryKeys: String, listener: Query.Listener) {
    queryKeys.forEach { listeners[it]?.remove(listener) }
  }

  override fun notifyListeners(vararg queryKeys: String) {
    queryKeys.flatMap { listeners[it].orEmpty() }
      .distinct()
      .forEach(Query.Listener::queryResultsChanged)
  }

  override fun close() {}
}
