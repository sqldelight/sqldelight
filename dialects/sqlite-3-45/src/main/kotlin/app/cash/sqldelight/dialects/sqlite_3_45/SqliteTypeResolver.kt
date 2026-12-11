package app.cash.sqldelight.dialects.sqlite_3_45

import app.cash.sqldelight.dialect.api.IntermediateType
import app.cash.sqldelight.dialect.api.PrimitiveType.BLOB
import app.cash.sqldelight.dialect.api.PrimitiveType.BOOLEAN
import app.cash.sqldelight.dialect.api.PrimitiveType.INTEGER
import app.cash.sqldelight.dialect.api.PrimitiveType.TEXT
import app.cash.sqldelight.dialect.api.TypeResolver
import app.cash.sqldelight.dialects.sqlite_3_44.SqliteTypeResolver as Sqlite344TypeResolver
import app.cash.sqldelight.dialects.sqlite_3_45.grammar.psi.SqliteExtensionExpr
import app.cash.sqldelight.dialects.sqlite_3_45.grammar.psi.SqliteJsonBinaryExpression
import com.alecstrong.sql.psi.core.psi.SqlExpr
import com.alecstrong.sql.psi.core.psi.SqlFunctionExpr
import com.intellij.psi.PsiElement

open class SqliteTypeResolver(parentResolver: TypeResolver) : Sqlite344TypeResolver(parentResolver) {

  override fun resolvedType(expr: SqlExpr): IntermediateType {
    if (expr is SqliteExtensionExpr) {
      return when {
        expr.jsonBinaryExpression != null -> IntermediateType(TEXT).asNullable()
        expr.aggregateFunctionExpr != null -> IntermediateType(TEXT).asNullable()
        else -> functionType(expr.windowFunctionExpr)!!
      }
    }

    return super.resolvedType(expr)
  }

  override fun functionType(functionExpr: SqlFunctionExpr): IntermediateType? {
    return functionExpr.sqliteFunctionType() ?: super.functionType(functionExpr)
  }

  override fun argumentType(
    parent: PsiElement,
    argument: SqlExpr,
  ): IntermediateType {
    return when (parent) {
      is SqliteJsonBinaryExpression -> IntermediateType(TEXT)
      is SqlFunctionExpr -> parent.jsonArgumentType(argument) ?: super.argumentType(parent, argument)
      else -> super.argumentType(parent, argument)
    }
  }

  private fun SqlFunctionExpr.sqliteFunctionType(): IntermediateType? = when (functionName.text.lowercase()) {
    "jsonb", "jsonb_array", "jsonb_insert", "jsonb_replace", "jsonb_set", "jsonb_object",
    "jsonb_patch", "jsonb_remove", "jsonb_group_array", "jsonb_group_object",
    -> IntermediateType(BLOB)
    "jsonb_extract" -> IntermediateType(BLOB).asNullable()
    "json", "json_array", "json_insert", "json_replace", "json_set", "json_object",
    "json_patch", "json_remove", "json_type", "json_quote", "json_group_array", "json_group_object",
    -> IntermediateType(TEXT)
    "json_extract" -> IntermediateType(TEXT).asNullable()
    "json_array_length", "json_error_position" -> IntermediateType(INTEGER)
    "json_valid" -> IntermediateType(BOOLEAN)
    else -> null
  }

  private fun SqlFunctionExpr.jsonArgumentType(argument: SqlExpr): IntermediateType? {
    val index = exprList.indexOf(argument)
    if (index == -1) return null

    return when (functionName.text.lowercase()) {
      "jsonb", "jsonb_array", "jsonb_insert", "jsonb_replace", "jsonb_set", "jsonb_object",
      "jsonb_patch", "jsonb_remove", "jsonb_extract", "jsonb_group_array", "jsonb_group_object",
      -> IntermediateType(TEXT)
      "json_error_position" -> if (index == 0) IntermediateType(TEXT) else null
      "json_extract", "json_remove" -> {
        if (index >= 1) IntermediateType(TEXT) else null
      }
      "json_set", "json_insert", "json_replace" -> {
        if (index >= 1 && index % 2 == 1) IntermediateType(TEXT) else null
      }
      "json_object" -> {
        if (index % 2 == 0) IntermediateType(TEXT) else null
      }
      "json_group_object" -> {
        if (index == 0) IntermediateType(TEXT) else null
      }
      "json_valid" -> when (index) {
        0 -> IntermediateType(TEXT)
        1 -> IntermediateType(INTEGER)
        else -> null
      }
      "json_array_length" -> if (index == 0 || index == 1) IntermediateType(TEXT) else null
      else -> null
    }
  }
}
