package com.squareup.sqldelight.android

import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration
import androidx.sqlite.db.SupportSQLiteOpenHelper.Factory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory

class AssertableSupportSQLiteOpenHelperFactory(
  private val delegate: Factory = FrameworkSQLiteOpenHelperFactory(),
) : Factory {

  lateinit var lastConfiguration: Configuration
  var onOpenWritableDatabase: (() -> Unit)? = null
  var onBeginTransaction: (() -> Unit)? = null

  override fun create(configuration: Configuration): SupportSQLiteOpenHelper {
    lastConfiguration = configuration
    val helper = delegate.create(configuration)
    return object : SupportSQLiteOpenHelper by helper {
      private val wrappedWritableDatabase by lazy {
        val db = helper.writableDatabase
        object : SupportSQLiteDatabase by db {
          override fun beginTransactionNonExclusive() {
            onBeginTransaction?.invoke()
            db.beginTransactionNonExclusive()
          }
        }
      }

      override val writableDatabase: SupportSQLiteDatabase
        get() {
          onOpenWritableDatabase?.invoke()
          return wrappedWritableDatabase
        }
    }
  }
}
