# Change Log

## Unreleased

### Added

- Add `sqldelight.kotlinLanguageVersion` to target generated code at a Kotlin language version. Targets of 2.5 or higher add `@IgnorableReturnValue` to mutators that return row counts (#6270).
- [SQLite 3.45 Dialect] Add support for SQLite 3.45 JSONB functions and operators. Built-in JSON functions and `json_each` / `json_tree` are included directly in `sqlite-3-45-dialect`, so `sqlite-json-module` is no longer required; see #4851 and #5783 (#6404 by @LouisLou2)
- Add support for wasmWasi. This target does not have a driver.

### Changed

- Nothing yet!

### Fixed

- [Runtime] Keep the transaction body's exception when ending the transaction or a post-rollback hook also fails, for example with `cannot rollback - no transaction is active` after SQLite rolled the transaction back on its own. The second exception is added as suppressed, and the Android driver now clears its current transaction even when `endTransaction()` throws (#6387 by @pyricau)
- [Gradle Plugin] Configuration.visible property no longer has any effect. The property is now deprecated and will be removed in Gradle 11 (#6394 by @griffio)
- [IntelliJ Plugin] Fixes join inspection showing a false positive (#6398 by @griffio)
- [JDBC Driver] Fix leaking connections on commit/rollback failure (#6401 by @tKe)
- [Runtime] Keep the enclosing transaction active when a nested `noEnclosing = true` call throws in `TransacterImpl` or `SuspendingTransacterImpl`, and stop `AndroidSqliteDriver` from leaving a stale current transaction when opening the database or starting a transaction throws (#6406 by @kigawas)

## [2.4.1] - 2026-10-06
[2.4.1]: https://github.com/sqldelight/sqldelight/releases/tag/2.4.1

### Added

- [Documentation] Additional Android SQLite transaction documentation (#6381 by @griffio)

### Changed

- [Gradle Plugin] Keep parsed `.sq` files in memory for the whole code generation task, so they are not parsed again after garbage collection. This can make code generation faster in large projects (#6374 by @C2H6O)
- [IntelliJ Plugin] Crashes are now reported to the JetBrains Marketplace instead of a custom Bugsnag instance (#6376 by @JakeWharton)

### Fixed

- [IntelliJ Plugin] Fix plugin publishing violations by changing IntelliJ API use (#6366 #6368 by @griffio)
- [Intellij Plugin] Improve stability when typing by trapping unhandled errors. (#6355 by @griffio)


## [2.4.0] - 2026-09-17
[2.4.0]: https://github.com/sqldelight/sqldelight/releases/tag/2.4.0

### Added
- [Native Driver] Add `extendedConfig` parameter to `inMemoryDriver` (#5539 by @GuilhE)
- [PostgreSQL Dialect] Add query support for implicitly defined System Columns (#5834 by @griffio)
- [PostgreSQL Dialect] Add basic Array literal support (#5997 by @griffio)
- [PostgreSQL Dialect] Add basic LTREE support (#5880 by @yesitskev @griffio)
- [MySQL Dialect] Add support for INET functions (#5072 by @mcxinyu)
- [PostgreSQL Dialect] Add support for ALTER INDEX (#6224 by @griffio)
- [SQLite Dialect] Add support for SQLite 3.44 aggregate functions DISTINCT, ORDER BY and FILTER (#6236 by @griffio)
- [SQLite Dialect] Add support for SQLite 3.37 STRICT table (#6230 by @griffio)
- [Gradle Plugin] Add support for excluding columns from generated models with `codegenExcludedColumns` (#6243 by @sokolikp)
- [Compiler] Add `allTableNames` function to schema (#6245 by @edenman)
- [PostgreSQL Dialect] Add support for ANY operator (#6253 by @griffio)
- [SQLite Dialect] Add SQLite 3.39 support RIGHT JOIN and FULL JOIN (#6273 by @griffio)
- [PostgreSQL Dialect] Add support for `RAISE` statement and `FOUND` variable in trigger functions (#6297 by @griffio)

### Changed
- [PostgreSQL Dialect] Change arrayIntermediateType visibility to public (#5835 by @griffio)
- [Gradle Plugin] Implement stricter MigrationFile versioning (#5730 by @madisp)
- [Gradle Plugin] Increase minimal support gradle to 8.2.1 (#6217 by @maxsav)
- [Gradle Plugin] Support gradle isolated projects (#6217 by @maxsav)
- [IntelliJ Plugin] Minimum version of 2023.3 / Android Studio Jellyfish

### Fixed
- [Gradle Plugin] Suppress `sun.misc.Unsafe` deprecation warnings from the compiler worker on JDK 24+ (#6321)
- [Compiler] Suppress Kotlin extra warnings in generated code (#6208 by @eyupcanakman)
- [Compiler] Other columns in a non-grouped aggregate result set are always nullable
- [PostgreSQL Dialect] Resolve nullability correctly for coalesce and ifnull
- [PostgreSQL Dialect] Fixed IDE integration of the PostgreSQL dialect
- [PostgreSQL Dialect] Improve IDE plugin for PostgreSQL dialect (#6209 by @griffio)
- [Intellij Plugin] IDE plugin can perform code completions for all dialects (#6210 by @griffio)
- [Gradle Plugin] Fix circular dependency error running verify database task (#6221 by @griffio)
- [Compiler] Fix optimistic lock for multirow update (#6240 by @griffio)
- [Intellij Plugin] Fix deprecations causing crash in IDEA 2026.2 (#6247 by @griffio)
- [Gradle Plugin] Fix generated sources not being picked up by Kotlin compilation on AGP 8.9 through 8.11
- [PostgreSQL Dialect] Fix lower and upper functions using Primitive bind argument to default as TEXT (#6262 by @griffio)
- [Compiler] Fix insert values with data class binding using adapters and migrations changing nullability (#6269 by griffio)
- [Compiler] Use nullable bind argument with null safe operators(IS and IS DISTINCT FROM) (#6265 by @griffio)
- [Gradle Plugin] Use AGP's variant resolution for project dependencies (#6217 by @maxsav)
- [Gradle Plugin] Fix build cache miss for generateDatabaseInterface when the list of AGP variants differ between builds
- [Gradle Plugin] Fix IDE sync crash when the plugin is applied without configuring any databases (#6088)
- [PostgreSQL Dialect] Fix json aggregate functions when using nested function call (#6281 by @griffio)
- [Paging3 Extension] Fix KeyedQueryPagingSource crash on empty database (#6284 by @woods-marshes)
- [Compiler] Fix Java type adapter issue when mutator statements are used with encapsulating functions like `COALESCE` (#6292 by @griffio)
- [Compiler] Fix where the module name was capitalized, the generated code's package name also was capitalized (#6316 by @griffio)
- [PostgreSQL Dialect] Allow date data types to be case-insensitive (#6328 by @griffio)
- [PostgreSQL Dialect] Fix `string_agg` function to be nullable (#6340 by @griffio)
- [SQLite Dialect] Fix SQLite 3.44 aggregate functions using `GROUP BY` (#6343 by @griffio)
- [Gradle Plugin] Avoid resolving database dependencies at configuration time. (#6353 by @joshfriend)


## [2.4.0-rc2] - 2026-09-14
[2.4.0-rc2]: https://github.com/sqldelight/sqldelight/releases/tag/2.4.0-rc2

### Fixed

- [PostgreSQL Dialect] Fix `string_agg` function to be nullable (#6340 by @griffio)
- [SQLite Dialect] Fix SQLite 3.44 aggregate functions using `GROUP BY` (#6343 by @griffio)
- [Gradle Plugin] Avoid resolving database dependencies at configuration time. (#6353 by @joshfriend)


## [2.4.0-rc1] - 2026-09-01
[2.4.0-rc1]: https://github.com/sqldelight/sqldelight/releases/tag/2.4.0-rc1

### Added
- [Native Driver] Add `extendedConfig` parameter to `inMemoryDriver` (#5539 by @GuilhE)
- [PostgreSQL Dialect] Add query support for implicitly defined System Columns (#5834 by @griffio)
- [PostgreSQL Dialect] Add basic Array literal support (#5997 by @griffio)
- [PostgreSQL Dialect] Add basic LTREE support (#5880 by @yesitskev @griffio)
- [MySQL Dialect] Add support for INET functions (#5072 by @mcxinyu)
- [PostgreSQL Dialect] Add support for ALTER INDEX (#6224 by @griffio)
- [SQLite Dialect] Add support for SQLite 3.44 aggregate functions DISTINCT, ORDER BY and FILTER (#6236 by @griffio)
- [SQLite Dialect] Add support for SQLite 3.37 STRICT table (#6230 by @griffio)
- [Gradle Plugin] Add support for excluding columns from generated models with `codegenExcludedColumns` (#6243 by @sokolikp)
- [Compiler] Add `allTableNames` function to schema (#6245 by @edenman)
- [PostgreSQL Dialect] Add support for ANY operator (#6253 by @griffio)
- [SQLite Dialect] Add SQLite 3.39 support RIGHT JOIN and FULL JOIN (#6273 by @griffio)
- [PostgreSQL Dialect] Add support for `RAISE` statement and `FOUND` variable in trigger functions (#6297 by @griffio)

### Changed
- [PostgreSQL Dialect] Change arrayIntermediateType visibility to public (#5835 by @griffio)
- [Gradle Plugin] Implement stricter MigrationFile versioning (#5730 by @madisp)
- [Gradle Plugin] Increase minimal support gradle to 8.2.1 (#6217 by @maxsav)
- [Gradle Plugin] Support gradle isolated projects (#6217 by @maxsav)
- [IntelliJ Plugin] Minimum version of 2023.3 / Android Studio Jellyfish

### Fixed
- [Gradle Plugin] Suppress `sun.misc.Unsafe` deprecation warnings from the compiler worker on JDK 24+ (#6321)
- [Compiler] Suppress Kotlin extra warnings in generated code (#6208 by @eyupcanakman)
- [Compiler] Other columns in a non-grouped aggregate result set are always nullable
- [PostgreSQL Dialect] Resolve nullability correctly for coalesce and ifnull
- [PostgreSQL Dialect] Fixed IDE integration of the PostgreSQL dialect
- [PostgreSQL Dialect] Improve IDE plugin for PostgreSQL dialect (#6209 by @griffio)
- [Intellij Plugin] IDE plugin can perform code completions for all dialects (#6210 by @griffio)
- [Gradle Plugin] Fix circular dependency error running verify database task (#6221 by @griffio)
- [Compiler] Fix optimistic lock for multirow update (#6240 by @griffio)
- [Intellij Plugin] Fix deprecations causing crash in IDEA 2026.2 (#6247 by @griffio)
- [Gradle Plugin] Fix generated sources not being picked up by Kotlin compilation on AGP 8.9 through 8.11
- [PostgreSQL Dialect] Fix lower and upper functions using Primitive bind argument to default as TEXT (#6262 by @griffio)
- [Compiler] Fix insert values with data class binding using adapters and migrations changing nullability (#6269 by griffio)
- [Compiler] Use nullable bind argument with null safe operators(IS and IS DISTINCT FROM) (#6265 by @griffio)
- [Gradle Plugin] Use AGP's variant resolution for project dependencies (#6217 by @maxsav)
- [Gradle Plugin] Fix build cache miss for generateDatabaseInterface when the list of AGP variants differ between builds
- [Gradle Plugin] Fix IDE sync crash when the plugin is applied without configuring any databases (#6088)
- [PostgreSQL Dialect] Fix json aggregate functions when using nested function call (#6281 by @griffio)
- [Paging3 Extension] Fix KeyedQueryPagingSource crash on empty database (#6284 by @woods-marshes)
- [Compiler] Fix Java type adapter issue when mutator statements are used with encapsulating functions like `COALESCE` (#6292 by @griffio)
- [Compiler] Fix where the module name was capitalized, the generated code's package name also was capitalized (#6316 by @griffio)
- [PostgreSQL Dialect] Allow date data types to be case-insensitive (#6328 by @griffio)

## [2.3.2] - 2026-03-16
[2.3.2]: https://github.com/sqldelight/sqldelight/releases/tag/2.3.2

### Added
- [PostgreSQL Dialect] Improved support for ALTER TABLE ALTER TYPE USING expressions (#6116 by @griffio)
- [PostgreSQL Dialect] Add support for DROP COLUMN IF EXISTS (#6112 by @griffio)
- [Gradle Plugin] Add expandSelectStar flag to switch off Select wildcard expansions (#5813 by @griffio)
- [MySQL Dialect] Add support for Window Functions (#6086 by @griffio)
- [Gradle Plugin] Fix build failure when starting schema version is not 1 and verifyMigrations is true (#6017 by @neilgmiller)
- [Gradle Plugin] Make `SqlDelightWorkerTask` more configurable, and update default configuration to support developing on Windows (#5215 by @MSDarwish2000)
- [SQLite Dialect] Add support for synthesized columns in FTS5 virtual tables (#5986 by @watbe)
- [PostgreSQL Dialect] Add support for Postgres row level security (#6087 by @shellderp)
- [PostgreSQL Dialect] Extended FOR UPDATE to support OF table, NO KEY UPDATE, NO WAIT (#6104 by @shellderp)
- [PostgreSQL Dialect] Support Postgis Point type and related functions (#5602 by @vanniktech)
- [Runtime] Added `SuspendingTransacter.TransactionDispatcher` that provides a mechanism for controlling the `CoroutineContext` of the transaction (#5967 by @eygraber)
- [Gradle Plugin] Full compatibility with Android Gradle Plugin 9.0's new DSL. (#6140)
- [PostgreSQL Dialect] Support PostgreSql CREATE TABLE storage parameters (#6148 by @griffio)
- [PostgreSQL Dialect] Fix PostgreSql unique table constraint nullable result column (#6167 by @griffio)

### Changed
- [Compiler] Change compiler output type from java.lang.Void to kotlin.Nothing (#6099 by @griffio)
- [Compiler] Allow for underscores in package names. Before underscores have been sanitized which resulted in unexpected behaviours (#6027 by @BierDav)
- [Paging Extension] Switch to AndroidX Paging (#5910 by @jeffdgr8)
- [Android Driver] Increase Android minSdk to 23. (#6141)
- [Paging Extension] Upgrade to paging 3.4.1, and removed X64 apple targets. (#6166)

### Fixed
- [IntelliJ Plugin] Fix IDE freeze caused by blocking file type detection on the EDT during VFS refresh events.
- [SQLite Dialect] Fix Sqlite 3.38 compilation error when using Json path operators (#6070 by @griffio)
- [SQLite Dialect] Use String type for group_concat function when using custom column type (#6082 by @griffio)
- [Gradle Plugin] Improve performance of `VerifyMigrationTask` to stop it from hanging on complex schemas (#6073 by @Lightwood13)
- [Intellij Plugin] Fix Plugin initialization exceptions and update deprecated methods (#6040 by @griffio)
- [Gradle Plugin] Fix compatibility with Android Gradle Plugin's built-in Kotlin (#6139)

## [2.3.1] - 2025-03-12
[2.3.1]: https://github.com/sqldelight/sqldelight/releases/tag/2.3.1

Failed release. Use 2.3.2!


## [2.3.0] - 2025-03-12
[2.3.0]: https://github.com/sqldelight/sqldelight/releases/tag/2.3.0

Failed release. Use 2.3.2!

## [2.2.1] - 2025-11-13
[2.2.1]: https://github.com/sqldelight/sqldelight/releases/tag/2.2.1

### Added
- [PostgreSQL Dialect] Fix Postgres numeric/integer/biginteger type mapping (#5994 by @griffio)
- [Compiler] Improve the compiler error message to include source file location when a CAST is required (#5979 by @griffio)
- [PostgreSQL Dialect] Add support for Postgres JSON operator path extraction (#5971 by @griffio)
- [SQLite Dialect] Add Sqlite 3.35 support for MATERIALIZED query planner hint using Common Table Expressions (#5961 by @griffio)
- [PostgreSQL Dialect] Add support for MATERIALIZED query planner hint using Common Table Expressions (#5961 by @griffio)
- [PostgreSQL Dialect] Add support for Postgres JSON Aggregate FILTER (#5957 by @griffio)
- [PostgreSQL Dialect] Add support for Postgres Enums (#5935 by @griffio)
- [PostgreSQL Dialect] Add limited support for Postgres Triggers (#5932 by @griffio)
- [PostgreSQL Dialect] Add predicate to check whether SQL expression can be parsed as JSON (#5843 by @griffio)
- [PostgreSQL Dialect] Add limited support for PostgreSql Comment On statement (#5808 by @griffio)
- [MySQL Dialect] Add support for index visibility options (#5785 by @orenkislev-faire)
- [PostgreSql Dialect] Add support for TSQUERY data type (#5779 by @griffio)
- [Gradle Plugin] Add support for version catalogs when adding modules (#5755 by @DRSchlaubi)

### Changed
- In-development snapshots are now published to the Central Portal Snapshots repository at https://central.sonatype.com/repository/maven-snapshots/.
- [Compiler] Simplified default generated queries using constructor references (#5814 by @jonapoul)

### Fixed
- [Compiler] Fix stack overflow when using View containing Common Table Expression (#5928 by @griffio)
- [Gradle Plugin] Fix crash when opening SqlDelight tool window to add "New Connection" (#5906 by @griffio)
- [IntelliJ Plugin] Avoid threading-related crash in the copy-to-sqlite gutter action (#5901 by @griffio)
- [IntelliJ Plugin] Fix for PostgreSql dialect when using schema statements CREATE INDEX and CREATE VIEW (#5772 by @griffio)
- [Compiler] Fix FTS stack overflow when referencing columns (#5896 by @griffio)
- [Compiler] Fix With Recursive stack overflow (#5892 by @griffio)
- [Compiler] Fix Notify for Insert|Update|Delete Returning statements (#5851 by @griffio)
- [Compiler] Fix async result type for transaction blocks returning Long (#5836 by @griffio)
- [Compiler] Optimize SQL parameter binding from O(n²) to O(n) complexity (#5898 by @chenf7)
- [SQLite Dialect] Fix Sqlite 3.18 missing functions (#5759 by @griffio)


## [2.2.0] - 2025-11-13
[2.2.0]: https://github.com/sqldelight/sqldelight/releases/tag/2.2.0

Failed release with partially published artifacts. Use 2.2.1!


## [2.1.0] - 2025-05-16
[2.1.0]: https://github.com/sqldelight/sqldelight/releases/tag/2.1.0

### Added
- [WASM Driver] Add support for wasmJs to web worker driver (#5534 by @IlyaGulya)
- [PostgreSQL Dialect] Support PostgreSql UnNest Array to rows  (#5673 by @griffio)
- [PostgreSQL Dialect] PostgreSql TSRANGE/TSTZRANGE support (#5297 by @griffio)
- [PostgreSQL Dialect] PostgreSql Right Full Join (#5086 by @griffio)
- [PostgreSQL Dialect] Postrgesql extract from temporal types (#5273 by @griffio)
- [PostgreSQL Dialect] PostgreSql array contains operators (#4933 by @griffio)
- [PostgreSQL Dialect] PostgreSql drop constraint (#5288 by @griffio)
- [PostgreSQL Dialect] Postgresql type casting (#5089 by @griffio)
- [PostgreSQL Dialect] PostgreSql lateral join operator for subquery (#5122 by @griffio)
- [PostgreSQL Dialect] Postgresql ILIKE operator (#5330 by @griffio)
- [PostgreSQL Dialect] PostgreSql XML type (#5331 by @griffio)
- [PostgreSQL Dialect] PostgreSql AT TIME ZONE (#5243 by @griffio)
- [PostgreSQL Dialect] Support postgresql order by nulls (#5199 by @griffio)
- [PostgreSQL Dialect] Add PostgreSQL current date/time function support (#5226 by @drewd)
- [PostgreSQL Dialect] PostgreSql Regex operators (#5137 by @griffio)
- [PostgreSQL Dialect] add brin gist (#5059 by @griffio)
- [MySQL Dialect] Support RENAME INDEX for MySql dialect (#5212 by @orenkislev-faire)
- [JSON Extension] Add alias to json table function (#5372 by @griffio)

### Changed
- [Compiler] Generated query files return row counts for simple mutators (#4578 by @MariusVolkhart)
- [Native Driver] Update NativeSqlDatabase.kt to change readonly flag for DELETE, INSERT, and UPDATE statements (#5680 by @griffio)
- [PostgreSQL Dialect] Change PgInterval to String (#5403 by @griffio)
- [PostgreSQL Dialect] Support SqlDelight modules to implement PostgreSql extensions (#5677 by @griffio)

### Fixed
- [Compiler] fix: notify queries when executing group statements with result (#5006 by @vitorhugods)
- [Compiler] Fix SqlDelightModule type resolver (#5625 by @griffio)
- [Compiler] Fix 5501 insert object escaped column (#5503 by @griffio)
- [Compiler] Compiler: Improve error message such that path links are clickable with the correct line & char position. (#5604 by @vanniktech)
- [Compiler] Fix issue 5298: allow keywords to be used as table names
- [Compiler] fix named executes and add test
- [Compiler] Consider foreign key table constraints when sorting initialization statements (#5325 by @TheMrMilchmann)
- [Compiler] Align error underlines properly when tabs are involved (#5224 by @drewd)
- [JDBC Driver] Fix memory leak for connectionManager during end of transaction
- [JDBC Driver] Run SQLite migrations inside transaction as mentioned in documentation (#5218 by @morki)
- [JDBC Driver] Fix leaking connections after transaction commit / rollback (#5205 by @morki)
- [Gradle Plugin] Execute `DriverInitializer` before `GenerateSchemaTask` (#5562 by @nwagu)
- [Runtime] Fix crash in LogSqliteDriver when real driver is Async (#5723 by @edenman)
- [Runtime] Fix StringBuilder capacity (#5192 by @janbina)
- [PostgreSQL Dialect] PostgreSql create or replace view (#5407 by @griffio)
- [PostgreSQL Dialect] Postgresql to_json (#5606 by @griffio)
- [PostgreSQL Dialect] PostgreSql numeric resolver (#5399 by @griffio)
- [PostgreSQL Dialect] sqlite windows function (#2799 by @griffio)
- [PostgreSQL Dialect] PostgreSql SELECT DISTINCT ON (#5345 by @griffio)
- [PostgreSQL Dialect] alter table add column if not exists (#5309 by @griffio)
- [PostgreSQL Dialect] Postgresql async bind parameter (#5313 by @griffio)
- [PostgreSQL Dialect] PostgreSql boolean literals (#5262 by @griffio)
- [PostgreSQL Dialect] PostgreSql window functions (#5155 by @griffio)
- [PostgreSQL Dialect] PostgreSql isNull isNotNull types (#5173 by @griffio)
- [PostgreSQL Dialect] PostgreSql select distinct (#5172 by @griffio)
- [Paging Extension] paging refresh initial load fix (#5615 by @evant)
- [Paging Extension] Add MacOS native targets (#5324 by @vitorhugods)
- [IntelliJ Plugin] K2 Support


## [2.0.2] - 2024-04-05
[2.0.2]: https://github.com/sqldelight/sqldelight/releases/tag/2.0.2

### Added
- [PostgreSQL Dialect] Add PostgreSQL STRING_AGG function (#4950 by @anddani)
- [PostgreSQL Dialect] Add SET statement to pg dialect (#4927 by @de-luca)
- [PostgreSQL Dialect] Add PostgreSql alter column sequence parameters (#4916 by @griffio)
- [PostgreSQL Dialect] Add postgresql alter column default support for insert statement (#4912 by @griffio)
- [PostgreSQL Dialect] Add PostgreSql alter sequence and drop sequence (#4920 by @griffio)
- [PostgreSQL Dialect] Add Postgres Regex function definitions (#5025 by @MariusVolkhart)
- [PostgreSQL Dialect] Add grammar for GIN (#5027 by @griffio)

### Changed
- [IDE Plugin] Minimum version of 2023.1 / Android Studio Iguana
- [Compiler] Allow overriding the type nullability in encapsulatingType (#4882 by @eygraber)
- [Compiler] Inline the column names for SELECT *
- [Gradle Plugin] switch to processIsolation (#5068 by @nwagu)
- [Android Runtime] Increase Android minSDK to 21 (#5094 by @hfhbd)
- [Drivers] Expose more JDBC/R2DBC statement methods for dialect authors (#5098 by @hfhbd)

### Fixed
- [PostgreSQL Dialect] Fix postgresql alter table alter column (#4868 by @griffio)
- [PostgreSQL Dialect] Fix 4448 missing import for table model (#4885 by @griffio)
- [PostgreSQL Dialect] Fixes 4932 postgresql default constraint functions (#4934 by @griffio)
- [PostgreSQL Dialect] fixes 4879 postgresql class-cast error in alter table rename column during migrations (#4880 by @griffio)
- [PostgreSQL Dialect] Fix 4474 PostgreSql create extension (#4541 by @griffio)
- [PostgreSQL Dialect] Fixes 5018 PostgreSql add Primary Key not nullable types (#5020 by @griffio)
- [PostgreSQL Dialect] Fixes 4703 aggregate expressions (#5071 by @griffio)
- [PostgreSQL Dialect] Fixes 5028 PostgreSql json (#5030 by @griffio)
- [PostgreSQL Dialect] Fixes 5040 PostgreSql json operators (#5041 by @griffio)
- [PostgreSQL Dialect] Fixes json operator binding for 5040 (#5100 by @griffio)
- [PostgreSQL Dialect] Fixes 5082 tsvector (#5104 by @griffio)
- [PostgreSQL Dialect] Fixes 5032 column adjacency for PostgreSql UPDATE FROM statement (#5035 by @griffio)
- [SQLite Dialect] fixes 4897 sqlite alter table rename column (#4899 by @griffio)
- [IDE Plugin] Fix error handler crash (#4988 by @aperfilyev)
- [IDE Plugin] BugSnag fails to init in IDEA 2023.3 (by @aperfilyev)
- [IDE Plugin] PluginException when opening .sq file in IntelliJ via plugin (by @aperfilyev)
- [IDE Plugin] Dont bundle the kotlin lib into the intellij plugin as its already a plugin dependency (#5126)
- [IDE Plugin] Use the extensions array instead of stream (#5127)

## [2.0.1] - 2023-12-01
[2.0.1]: https://github.com/sqldelight/sqldelight/releases/tag/2.0.1

### Added
- [Compiler] Add support multi-column-expr when doing a SELECT (#4453 by @Adriel-M)
- [PostgreSQL Dialect] Add support for PostgreSQL CREATE INDEX CONCURRENTLY (#4531 by @griffio)
- [PostgreSQL Dialect] Allow PostgreSQL CTEs auxiliary statements to reference each other (#4493 by @griffio)
- [PostgreSQL Dialect] Add support for PostgreSQL types for binary expr and sum (#4539 by @Adriel-M)
- [PostgreSQL Dialect] Add support for PostgreSQL SELECT DISTINCT ON syntax (#4584 by @griffio)
- [PostgreSQL Dialect] Add support for PostgreSQL JSON functions in SELECT statements (#4590 by @MariusVolkhart)
- [PostgreSQL Dialect] Add generate_series PostgreSQL function (#4717 by @griffio)
- [PostgreSQL Dialect] Add additional Postgres String function definitions (#4752 by @MariusVolkhart)
- [PostgreSQL Dialect] Add DATE PostgreSQL type to min and max aggregate functions (#4816 by @anddani)
- [PostgreSQL Dialect] Add PostgreSql temporal types to SqlBinaryExpr (#4657 by @griffio)
- [PostgreSQL Dialect] Add TRUNCATE to postgres dialect (#4817 by @de-luca)
- [SQLite 3.35 Dialect] Allow multiple ON CONFLICT clauses that are evaluated in order (#4551 by @griffio)
- [JDBC Driver] Add Language annotations for more pleasant SQL editing (#4602 by @MariusVolkhart)
- [Native Driver] Native-driver: add support for linuxArm64 (#4792 by @hfhbd)
- [Android Driver] Add a windowSizeBytes parameter to AndroidSqliteDriver (#4804 by @BoD)
- [Paging3 Extension] feat: add initialOffset for OffsetQueryPagingSource (#4802 by @MohamadJaara)

### Changed
- [Compiler] Prefer Kotlin types where appropriate (#4517 by @eygraber)
- [Compiler] When doing a value type insert always include the column names (#4864)
- [PostgreSQL Dialect] Remove experimental status from PostgreSQL dialect (#4443 by @hfhbd)
- [PostgreSQL Dialect] Update docs for PostgreSQL types (#4569 by @MariusVolkhart)
- [R2DBC Driver] Optimize performance when handling integer data types in PostgreSQL (#4588 by @MariusVolkhart)

### Removed
- [SQLite Javascript Driver] Remove sqljs-driver (#4613, #4670 by @dellisd)

### Fixed
- [Compiler] Fix compilation of grouped statements with returns and no parameters (#4699 by @griffio)
- [Compiler] Bind arguments with SqlBinaryExpr (#4604 by @griffio)
- [IDE Plugin] Use IDEA Project JDK if set (#4689 by @griffio)
- [IDE Plugin] Fix "Unknown element type: TYPE_NAME" error in IDEA 2023.2 and greater (#4727)
- [IDE Plugin] Fixed some compatibility issues with 2023.2
- [Gradle Plugin] Correct documentation of verifyMigrationTask Gradle task (#4713 by @joshfriend)
- [Gradle Plugin] Add Gradle task output message to help users generate a database before verifying a database (#4684 by @jingwei99)
- [PostgreSQL Dialect] Fix the renaming of PostgreSQL columns multiple times (#4566 by @griffio)
- [PostgreSQL Dialect] Fix 4714 postgresql alter column nullability (#4831 by @griffio)
- [PostgreSQL Dialect] Fix 4837 alter table alter column (#4846 by @griffio)
- [PostgreSQL Dialect] Fix 4501 PostgreSql sequence (#4528 by @griffio)
- [SQLite Dialect] Allow JSON binary operator to be used on a column expression (#4776 by @eygraber)
- [SQLite Dialect] Update From false positive for multiple columns found with name (#4777 by @eygraber)
- [Native Driver] Support named in-memory databases (#4662 by @05nelsonm)
- [Native Driver] Ensure thread safety for query listener collection (#4567 by @kpgalligan)
- [JDBC Driver] Fix a connection leak in the ConnectionManager (#4589 by @MariusVolkhart)
- [JDBC Driver] Fix JdbcSqliteDriver url parsing when choosing ConnectionManager type (#4656 by @05nelsonm)

## [2.0.0] - 2023-07-26
[2.0.0]: https://github.com/sqldelight/sqldelight/releases/tag/2.0.0

### Added
- [MySQL Dialect] MySQL: support timestamp/bigint in IF expression (#4329 by @shellderp)
- [MySQL Dialect] MySQL: Add now (#4431 by @hfhbd)
- [Web Driver] Enable NPM package publishing (#4364)
- [IDE Plugin] Allow users to show the stacktrace when the gradle tooling connect fails (#4383)

### Changed
- [Sqlite Driver] Simplify using schema migrations for JdbcSqliteDriver (#3737 by @morki)
- [R2DBC Driver] Real async R2DBC cursor (#4387 by @hfhbd)

### Fixed
- [IDE Plugin] Dont instantiate the database project service until needed (#4382)
- [IDE Plugin] Handle process cancellation during find usages (#4340)
- [IDE Plugin] Fix IDE generation of async code (#4406)
- [IDE Plugin] Move assembly of the package structure to be one-time computed and off the EDT (#4417)
- [IDE Plugin] Use the correct stub index key for kotlin type resolution on 2023.2 (#4416)
- [IDE Plugin] Wait for the index to be ready before performing a search (#4419)
- [IDE Plugin] Dont perform a goto if the index is unavailable (#4420)
- [Compiler] Fix result expression for grouped statements (#4378)
- [Compiler] Don't use virtual table as interface type (#4427 by @hfhbd)

## [2.0.0-rc02] - 2023-06-27
[2.0.0-rc02]: https://github.com/sqldelight/sqldelight/releases/tag/2.0.0-rc02

### Added
- [MySQL Dialect] support lowercase date types and min and max on date types (#4243 by @shellderp)
- [MySQL Dialect] support mysql types for binary expr and sum (#4254 by @shellderp)
- [MySQL Dialect] support unsigned ints without display width (#4306 by @shellderp)
- [MySQL Dialect] Support LOCK IN SHARED MODE
- [PostgreSQL Dialect] Add boolean and Timestamp to min max (#4245 by @griffio)
- [PostgreSQL Dialect] Postgres: Add window function support (#4283 by @hfhbd)
- [Runtime] Add linuxArm64, androidNative and watchosDeviceArm targets to runtime (#4258 by @hfhbd)
- [Paging Extension] Add linux and mingw x64 target to the paging extension (#4280 by @chippman)

### Changed
- [Gradle Plugin] Add automatic dialect support for Android API 34 (#4251)
- [Paging Extension] Add support for SuspendingTransacter in QueryPagingSource (#4292 by @daio)
- [Runtime] Improve addListener api (#4244 by @hfhbd)
- [Runtime] Use Long as migration version (#4297 by @hfhbd)

### Fixed
- [Gradle Plugin] Use stable output path for generated source (#4269 by @joshfriend)
- [Gradle Plugin] Gradle tweaks (#4222 by @3flex)

## [2.0.0-rc01] - 2023-05-29
[2.0.0-rc01]: https://github.com/sqldelight/sqldelight/releases/tag/2.0.0-rc01

### Added
- [Paging] Add js browser target to paging extensions (#3843 by @sproctor)
- [Paging] Add iosSimulatorArm64 target to androidx-paging3 extension (#4117)
- [PostgreSQL Dialect] add support and test for gen_random_uuid() (#3855 by @davidwheeler123)
- [PostgreSQL Dialect] Alter table add constraint postgres (#4116 by @griffio)
- [PostgreSQL Dialect] Alter table add constraint check (#4120 by @griffio)
- [PostgreSQL Dialect] Add postgreSql character length functions (#4121 by @griffio)
- [PostgreSQL Dialect] Add postgreSql column default interval (#4142 by @griffio)
- [PostgreSQL Dialect] Add postgreSql interval column result (#4152 by @griffio)
- [PostgreSQL Dialect] Add postgreSql Alter Column (#4165 by @griffio)
- [PostgreSQL Dialect] PostgreSQL: Add date_part (#4198 by @hfhbd)
- [MySQL Dialect] Add sql char length functions (#4134 by @griffio)
- [IDE Plugin] Add sqldelight directory suggestions (#3976 by @aperfilyev)
- [IDE Plugin] Compact middle packages in project tree (#3992 by @aperfilyev)
- [IDE Plugin] Add join clause completion (#4086 by @aperfilyev)
- [IDE Plugin] Create view intention and live template (#4074 by @aperfilyev)
- [IDE Plugin] Warn about missing WHERE inside DELETE or UPDATE (#4058 by @aperfilyev)
- [Gradle Plugin] Enable typesafe project accessors (#4005 by @hfhbd)

### Changed
- [Gradle Plugin] Allow registering DriverInitializer for VerifyMigrationTask with ServiceLoader mechanism (#3986 by @C2H6O)
- [Gradle Plugin] Create explicit compiler env (#4079 by @hfhbd)
- [JS Driver] Split web worker driver into separate artifact
- [JS Driver] Don't expose JsWorkerSqlCursor (#3874 by @hfhbd)
- [JS Driver] Disable publication of the sqljs driver (#4108)
- [Runtime] Enforce that synchronous drivers require a synchronous schema initializer (#4013)
- [Runtime] Improve async support for Cursors (#4102)
- [Runtime] Remove deprecated targets (#4149 by @hfhbd)
- [Runtime] Remove support for old MM (#4148 by @hfhbd)

### Fixed
- [R2DBC Driver] R2DBC: Await closing the driver (#4139 by @hfhbd)
- [Compiler] Include PRAGMAs from migrations in database create(SqlDriver) (#3845 by @MariusVolkhart)
- [Compiler] Fix codegen for RETURNING clause (#3872 by @MariusVolkhart)
- [Compiler] Dont generate types for virtual tables (#4015)
- [Gradle Plugin] Small Gradle plugin QoL improvements (#3930 by @zacsweers)
- [IDE Plugin] Fix unresolved kotlin types (#3924 by @aperfilyev)
- [IDE Plugin] Fix for expand wildcard intention to work with qualifier (#3979 by @aperfilyev)
- [IDE Plugin] Use available jdk if java home is missing (#3925 by @aperfilyev)
- [IDE Plugin] Fix find usages on package names (#4010)
- [IDE Plugin] Dont show auto imports for invalid elements (#4008)
- [IDE Plugin] Do not resolve if a dialect is missing (#4009)
- [IDE Plugin] Ignore IDE runs of the compiler during an invalidated state (#4016)
- [IDE Plugin] Add support for IntelliJ 2023.1 (#4037 by @madisp)
- [IDE Plugin] Rename named argument usage on column rename (#4027 by @aperfilyev)
- [IDE Plugin] Fix add migration popup (#4105 by @aperfilyev)
- [IDE Plugin] Disable SchemaNeedsMigrationInspection in migration files (#4106 by @aperfilyev)
- [IDE Plugin] Use sql column name for migration generation instead of type name (#4112 by @aperfilyev)

## [2.0.0-alpha05] - 2023-01-20
[2.0.0-alpha05]: https://github.com/sqldelight/sqldelight/releases/tag/2.0.0-alpha05

### Added
- [Paging] Multiplatform paging extension (by @jeffdgr8)
- [Runtime] Add fun modifier to Listener interface.
- [SQLite Dialect] Add SQLite 3.33 support (UPDATE FROM) (by @eygraber))
- [PostgreSQL Dialect] Support UPDATE FROM in postgresql (by @eygraber))

### Changed
- [RDBC Driver] Expose the connection (by @hfhbd)
- [Runtime] Move migration callbacks into main `migrate` fun
- [Gradle Plugin] Hide Configurations from downstream projects
- [Gradle Plugin] Only shade Intellij (by @hfhbd)
- [Gradle Plugin] Support Kotlin 1.8.0-Beta and add multi version Kotlin test (by @hfhbd)

### Fixed
- [RDBC Driver] Use javaObjectType instead (by @hfhbd)
- [RDBC Driver] Fix primitive null values in bindStatement (by @hfhbd)
- [RDBC Driver] Support R2DBC 1.0 (by @hfhbd)
- [PostgreSQL Dialect] Postgres: Fix Array without type parameter (by @hfhbd)
- [IDE Plugin] Bump intellij to 221.6008.13 (by @hfhbd)
- [Compiler] Resolve recursive origin table from pure views (by @hfhbd)
- [Compiler] Use value classes from table foreign key clause (by @hfhbd)
- [Compiler] Fix SelectQueryGenerator to support bind expression without parenthesis (by @bellatoris)
- [Compiler] Fix duplicate generation of ${name}Indexes variables when using transactions (by @sachera)

## [1.5.5] - 2023-01-20
[1.5.5]: https://github.com/sqldelight/sqldelight/releases/tag/1.5.5

This is a compatibility release for Kotlin 1.8 and IntelliJ 2021+, supporting JDK 17.

## [1.5.4] - 2022-10-06
[1.5.4]: https://github.com/sqldelight/sqldelight/releases/tag/1.5.4

This is a compatibility update for Kotlin 1.7.20 and AGP 7.3.0.

## [2.0.0-alpha04] - 2022-10-03
[2.0.0-alpha04]: https://github.com/sqldelight/sqldelight/releases/tag/2.0.0-alpha04

### Breaking Changes

- The Paging 3 extension API has changed to only allow int types for the count.
- The coroutines extension now requires a dispatcher to be passed in instead of defaulting.
- Dialect and Driver classes are final, use delegation instead.

### Added
- [HSQL Dialect] Hsql: Support using DEFAULT for generated columns in Insert (#3372 by @hfhbd)
- [PostgreSQL Dialect] PostgreSQL: Support using DEFAULT for generated columns in INSERT  (#3373 by @hfhbd)
- [PostgreSQL Dialect] Add NOW() to PostgreSQL (#3403 by @hfhbd)
- [PostgreSQL Dialect] PostgreSQL Add NOT operator (#3504 by @hfhbd)
- [Paging] Allow passing in CoroutineContext to *QueryPagingSource (#3384)
- [Gradle Plugin] Add better version catalog support for dialects (#3435)
- [Native Driver] Add callback to hook into DatabaseConfiguration creation of NativeSqliteDriver (#3512 by @svenjacobs)

### Changed
- [Paging] Add a default dispatcher to the KeyedQueryPagingSource backed QueryPagingSource function (#3385)
- [Paging] Make OffsetQueryPagingSource only work with Int (#3386)
- [Async Runtime] Move await* to upper class ExecutableQuery (#3524 by @hfhbd)
- [Coroutines Extensions] Remove default params to flow extensions (#3489)

### Fixed
- [Gradle Plugin] Update to Kotlin 1.7.20 (#3542 by @zacsweers)
- [R2DBC Driver] Adopt R2DBC changes which do not always send a value (#3525 by @hfhbd)
- [HSQL Dialect] Fix failing sqlite VerifyMigrationTask with Hsql (#3380 by @hfhbd)
- [Gradle Plugin] Convert tasks to use lazy configuration API (by @3flex)
- [Gradle Plugin] Avoid NPEs in Kotlin 1.7.20 (#3398 by @ZacSweers)
- [Gradle Plugin] Fix description of squash migrations task (#3449)
- [IDE Plugin] Fix NoSuchFieldError in newer Kotlin plugins (#3422 by @madisp)
- [IDE Plugin] IDEA: UnusedQueryInspection - fix ArrayIndexOutOfBoundsException. (#3427 by @vanniktech)
- [IDE Plugin] Use reflection for old kotlin plugin references
- [Compiler] Custom dialect with extension function don't create imports (#3338 by @hfhbd)
- [Compiler] Fix escaping CodeBlock.of("${CodeBlock.toString()}") (#3340 by @hfhbd)
- [Compiler] Await async execute statements in migrations (#3352)
- [Compiler] Fix AS (#3370 by @hfhbd)
- [Compiler] `getObject`  method supports automatic filling of the actual type. (#3401 by @robxyy)
- [Compiler] Fix codegen for async grouped returning statements (#3411)
- [Compiler] Infer the Kotlin type of bind parameter, if possible, or fail with a better error message (#3413 by @hfhbd)
- [Compiler] Don't allow ABS("foo") (#3430 by @hfhbd)
- [Compiler] Support inferring kotlin type from other parameters (#3431 by @hfhbd)
- [Compiler] Always create the database implementation (#3540 by @hfhbd)
- [Compiler] Relax javaDoc and add it to custom mapper function too (#3554 @hfhbd)
- [Compiler] Fix DEFAULT in binding (by @hfhbd)
- [Paging] Fix Paging 3 (#3396)
- [Paging] Allow construction of OffsetQueryPagingSource with Long (#3409)
- [Paging] Don't statically swap Dispatchers.Main (#3428)

## [2.0.0-alpha03] - 2022-06-17
[2.0.0-alpha03]: https://github.com/sqldelight/sqldelight/releases/tag/2.0.0-alpha03

### Breaking Changes

- Dialects are now references like actual gradle dependencies.
```groovy
sqldelight {
  MyDatabase {
    dialect("app.cash.sqldelight:postgres-dialect:2.0.0-alpha03")
  }
}
```
- The `AfterVersionWithDriver` type was removed in favour of `AfterVersion` which now always has the driver.
- The `Schema` type is no longer a subtype of `SqlDriver`
- `PreparedStatement` APIs are now called with zero-based indexes.

### Added
- [IDE Plugin] Added support for running SQLite, MySQL, and PostgreSQL commands against a running database (#2718 by @aperfilyev)
- [IDE Plugin] Add support for the android studio DB inspector (#3107 by @aperfilyev)
- [Runtime] Add support for async drivers (#3168 by @dellisd)
- [Native Driver] Support new kotlin native memory model (#3177 by @kpgalligan)
- [JS Driver] Add a driver for SqlJs workers (#3203 by @dellisd)
- [Gradle Plugin] Expose the classpath for SQLDelight tasks
- [Gradle Plugin] Add a gradle task for squashing migrations
- [Gradle Plugin] Add a flag to ignore schema definitions during migration checks
- [MySQL Dialect] Support FOR SHARE and FOR UPDATE in MySQL (#3098)
- [MySQL Dialect] Support MySQL index hints (#3099)
- [PostgreSQL Dialect] Add date_trunc (#3295 by @hfhbd)
- [JSON Extensions] Support JSON table functions (#3090)

### Changed
- [Runtime] Remove the AfterVersion type without the driver (#3091)
- [Runtime] Move Schema type to top-level
- [Runtime] Open dialect and resolver to support 3rd party implementations (#3232 by @hfhbd)
- [Compiler] Include the dialect used to compile in failure reports (#3086)
- [Compiler] Skip unused adapters (#3162 by @eygraber)
- [Compiler] Use zero based index in PrepareStatement (#3269 by @hfhbd)
- [Gradle Plugin] Also make the dialect a proper gradle dependency instead of a string (#3085)
- [Gradle Plugin] Gradle Verify Task: Throw when missing database file. (#3126 by @vanniktech)

### Fixed
- [Gradle Plugin] Minor cleanups and tweaks to the Gradle plugin (#3171 by @3flex)
- [Gradle Plugin] Dont use an AGP string for the generated directory
- [Gradle Plugin] Use AGP namespace attribute (#3220)
- [Gradle Plugin] Do not add kotlin-stdlib as a runtime dependency of the Gradle plugin (#3245 by @mbonnin)
- [Gradle Plugin] Simplify the multiplatform configuration (#3246 by @mbonnin)
- [Gradle Plugin] Support js only projects (#3310 by @hfhbd)
- [IDE Plugin] Use java home for gradle tooling API (#3078)
- [IDE Plugin] Load the JDBC driver on the correct classLoader inside the IDE plugin (#3080)
- [IDE Plugin] Mark the file element as null before invalidating to avoid errors during already existing PSI changes (#3082)
- [IDE Plugin] Dont crash finding usages of the new table name in an ALTER TABLE statement (#3106)
- [IDE Plugin] Optimize the inspectors and enable them to fail silently for expected exception types (#3121)
- [IDE Plugin] Delete files that should be generated directories (#3198)
- [IDE Plugin] Fix a not-safe operator call
- [Compiler] Ensure updates and deletes with RETURNING statements execute queries. (#3084)
- [Compiler] Correctly infer argument types in compound selects (#3096)
- [Compiler] Common tables do not generate data classes so dont return them (#3097)
- [Compiler] Find the top migration file faster (#3108)
- [Compiler] Properly inherit nullability on the pipe operator
- [Compiler] Support the iif ANSI SQL function
- [Compiler] Don't generate empty query files (#3300 by @hfhbd)
- [Compiler] Fix adapter with question mark only (#3314 by @hfhbd)
- [PostgreSQL Dialect] Postgres primary key columns are always non-null (#3092)
- [PostgreSQL Dialect] Fix copy with same name in multiple tables (#3297 by @hfhbd)
- [SQLite 3.35 Dialect] Only show an error when dropping an indexed column from the altered table (#3158 by @eygraber)

## [2.0.0-alpha02] - 2022-04-13
[2.0.0-alpha02]: https://github.com/sqldelight/sqldelight/releases/tag/2.0.0-alpha02

### Breaking Changes

- You'll need to replace all occurrences of `app.cash.sqldelight.runtime.rx` with `app.cash.sqldelight.rx2`

### Added
- [Compiler] Support returning at the end of a grouped statement
- [Compiler] Support compiler extensions via dialect modules and add a SQLite JSON extension (#1379, #2087)
- [Compiler] Support PRAGMA statements which return a value (#1106)
- [Compiler] Support generating value types for marked columns
- [Compiler] Add support for optimistic locks and validation (#1952)
- [Compiler] Support multi-update statements
- [PostgreSQL] Support postgres returning statements
- [PostgreSQL] Support postgres date types
- [PostgreSQL] Support pg intervals
- [PostgreSQL] Support PG Booleans and fix inserts on alter tables
- [PostgreSQL] Support optional limits in Postgres
- [PostgreSQL] Support PG BYTEA type
- [PostgreSQL] Add a test for postgres serials
- [PostgreSQL] Support for update postgres syntax
- [PostgreSQL] Support PostgreSQL array types
- [PostgreSQL] Properly store/retrieve UUID types in PG
- [PostgreSQL] Support PostgreSQL NUMERIC type (#1882)
- [PostgreSQL] Support returning queries inside of common table expressions (#2471)
- [PostgreSQL] Support json specific operators
- [PostgreSQL] Add Postgres Copy (by @hfhbd)
- [MySQL] Support MySQL Replace
- [MySQL] Support NUMERIC/BigDecimal MySQL types (#2051)
- [MySQL] Support MySQL truncate statement
- [MySQL] Support json specific operators in Mysql (by @eygraber)
- [MySQL] Support MySql INTERVAL (#2969 by @eygraber)
- [HSQL] Add HSQL Window functionality
- [SQLite] Don't replace equality checks for nullable parameters in a WHERE (#1490 by @eygraber)
- [SQLite] Support Sqlite 3.35 returning statements (#1490 by @eygraber)
- [SQLite] Support GENERATED clause
- [SQLite] Add support for Sqlite 3.38 dialect (by @eygraber)

### Changed
- [Compiler] Clean up generated code a bit
- [Compiler] Forbid usage of table parameters in grouped statements (#1822)
- [Compiler] Put grouped queries inside a transaction (#2785)
- [Runtime] Return the updated row count from the drivers execute method
- [Runtime] Confine SqlCursor to the critical section accessing the connection. (#2123 by @andersio)
- [Gradle Plugin] Compare schema definitions for migrations (#841)
- [PostgreSQL] Disallow double quotes for PG
- [MySQL] Error on usage of == in MySQL (#2673)

### Fixed
- [Compiler] Same adapter type from different tables causing a compilation error in 2.0 alpha
- [Compiler] Problem compiling upsert statement (#2791)
- [Compiler] Query result should use tables in the select if there are multiple matches (#1874, #2313)
- [Compiler] Support updating a view which has a INSTEAD OF trigger (#1018)
- [Compiler] Support from and for in function names
- [Compiler] Allow SEPARATOR keyword in function expressions
- [Compiler] Cannot access ROWID of aliased table in ORDER BY
- [Compiler] Aliased column name is not recognized in HAVING clause in MySQL
- [Compiler] Erroneous 'Multiple columns found' error
- [Compiler] Unable to set PRAGMA locking_mode = EXCLUSIVE;
- [PostgreSQL] Postgresql rename column
- [MySQL] UNIX_TIMESTAMP, TO_SECONDS, JSON_ARRAYAGG MySQL functions not recognized
- [SQLite] fix SQLite window functionality
- [IDE Plugin] Run the goto handler in an empty progress indicator (#2990)
- [IDE Plugin] Ensure the highlight visitor doesnt run if the project isnt configured (#2981, #2976)
- [IDE Plugin] Ensure transitive generated code is also updated in the IDE (#1837)
- [IDE Plugin] Invalidate indexes when updating the dialect

## [2.0.0-alpha01] - 2022-03-31
[2.0.0-alpha01]: https://github.com/sqldelight/sqldelight/releases/tag/2.0.0-alpha01

This is the first alpha release for 2.0 and has some breaking changes. We expect more ABI breaking changes to come so don't publish any libraries with dependencies on this release (applications should be fine).

### Breaking Changes

- First, you'll need to replace all occurrences of `com.squareup.sqldelight` with `app.cash.sqldelight`
- Second, you'll need to replace all occurrences of `app.cash.sqldelight.android` with `app.cash.sqldelight.driver.android`
- Third, you'll need to replace all occurrences of `app.cash.sqldelight.sqlite.driver` with `app.cash.sqldelight.driver.jdbc.sqlite`
- Fourth, you'll need to replace all occurrences of `app.cash.sqldelight.drivers.native` with `app.cash.sqldelight.driver.native`
- The IDE plugin must be updated to a 2.X version, which can be found in the [alpha or eap channel](https://plugins.jetbrains.com/plugin/8191-sqldelight/versions/alpha)
- Dialects are now dependencies which you can specify within gradle:

```gradle
sqldelight {
  MyDatabase {
    packageName = "com.example"
    dialect = "app.cash.sqldelight:mysql-dialect:2.0.0-alpha01"
  }
}
```

The currently supported dialects are `mysql-dialect`, `postgresql-dialect`, `hsql-dialect`, `sqlite-3-18-dialect`, `sqlite-3-24-dialect`, `sqlite-3-25-dialect`, `sqlite-3-30-dialect`, and `sqlite-3-35-dialect`

- Primitive types must now be imported (for example `INTEGER AS Boolean` you have to `import kotlin.Boolean`), some previously supported types now need an adapter. Primitive adapters are available in `app.cash.sqldelight:primitive-adapters:2.0.0-alpha01` for most conversions (like `IntColumnAdapter` for doing `Integer AS kotlin.Int`).

### Added
- [IDE Plugin] Basic suggested migration (by @aperfilyev)
- [IDE Plugin] Add import hint action (by @aperfilyev)
- [IDE Plugin] Add kotlin class completion (by @aperfilyev)
- [Gradle Plugin] Add shortcut for Gradle type safe project accessors (by @hfhbd)
- [Compiler] Customize codegen based on dialect (by @MariusVolkhart)
- [JDBC Driver] Add common types to JdbcDriver (by @MariusVolkhart)
- [SQLite] Add support for the sqlite 3.35 (by @eygraber)
- [SQLite] Add support for ALTER TABLE DROP COLUMN (by @eygraber)
- [SQLite] Add support for Sqlite 3.30 dialect (by @eygraber)
- [SQLite] Support NULLS FIRST/LAST in sqlite (by @eygraber)
- [HSQL] Add HSQL support for generated clause (by @MariusVolkhart)
- [HSQL] Add support for named parameters in HSQL (by @MariusVolkhart)
- [HSQL] Customize the HSQL insert query (by @MariusVolkhart)

### Changed
- [Everything] Package name has changed from com.squareup.sqldelight to app.cash.sqldelight.
- [Runtime] Move dialects into their own isolated gradle modules
- [Runtime] Switch to driver-implemented query notifications.
- [Runtime] Extract default column adapters to separate module (#2056, #2060)
- [Compiler] Let modules generate the queries implementations instead of redoing it in each module
- [Compiler] Remove the custom toString generation of generated data classes. (by @PaulWoitaschek)
- [JS Driver] Remove sql.js dependency from sqljs-driver (by @dellisd)
- [Paging] Remove the android paging 2 extension
- [IDE Plugin] Add an editor banner while SQLDelight is syncing (#2511)
- [IDE Plugin] Minimum supported IntelliJ version is 2021.1

### Fixed
- [Runtime] Flatten listener list to reduce allocations and pointer chasing. (by @andersio)
- [IDE Plugin] Fix error message to allow jumping to error (by @hfhbd)
- [IDE Plugin] Add missing inspection descriptions (#2768 by @aperfilyev)
- [IDE Plugin] Fix exception in GotoDeclarationHandler (#2531, #2688, #2804 by @aperfilyev)
- [IDE Plugin] Highlight import keyword (by @aperfilyev)
- [IDE Plugin] Fix unresolved kotlin types (#1678 by @aperfilyev)
- [IDE Plugin] Fix highlighting for unresolved package (#2543 by @aperfilyev)
- [IDE Plugin] Dont attempt to inspect mismatched columns if the project index is not yet initialized
- [IDE Plugin] Dont initialize the file index until a gradle sync has occurred
- [IDE Plugin] Cancel the SQLDelight import if a gradle sync begins
- [IDE Plugin] Regenerate the database outside of the thread an undo action is performed on
- [IDE Plugin] If a reference cannot be resolves use a blank java type
- [IDE Plugin] Correctly move off the main thread during file parsing and only move back on to write
- [IDE Plugin] Improve compatibility with older IntelliJ versions (by @3flex)
- [IDE Plugin] Use faster annotation API
- [Gradle Plugin] Explicitly support js/android plugins when adding runtime (by @ZacSweers)
- [Gradle Plugin] Register migration output task without derviving schemas from migrations (#2744 by @kevincianfarini)
- [Gradle Plugin] If the migration task crashes, print the file it crashed running
- [Gradle Plugin] Sort files when generating code to ensure idempotent outputs (by @ZacSweers)
- [Compiler] Use faster APIs for iterating files and dont explore the entire PSI graph
- [Compiler] Add keyword mangling to select function parameters (#2759 by @aperfilyev)
- [Compiler] Fix packageName for migration adapter (by @hfhbd)
- [Compiler] Emit annotations on properties instead of types (#2798 by @aperfilyev)
- [Compiler] Sort arguments before passing to a Query subtype (#2379 by @aperfilyev)

## [1.5.3] - 2021-11-23
[1.5.3]: https://github.com/sqldelight/sqldelight/releases/tag/1.5.3

### Added
- [JDBC Driver] Open JdbcDriver for 3rd party driver implementations (#2672 by @hfhbd)
- [MySQL Dialect] Add missing functions for time increments (#2671 by @sdoward)
- [Coroutines Extension] Add M1 targets for coroutines-extensions (by @PhilipDukhov)

### Changed
- [Paging3 Extension] Distribute sqldelight-android-paging3 as JAR instead of AAR (#2634 by @julioromano)
- Property names which are also soft keywords will now be suffixed with underscores. For instance `value` will be exposed as `value_`

### Fixed
- [Compiler] Don't extract variables for duplicate array parameters (by @aperfilyev)
- [Gradle Plugin] add kotlin.mpp.enableCompatibilityMetadataVariant. (#2628 by @martinbonnin)
- [IDE Plugin] Find usages processing requires a read action


## [1.5.2] - 2021-10-12
[1.5.2]: https://github.com/sqldelight/sqldelight/releases/tag/1.5.2

### Added
- [Gradle Plugin] HMPP support (#2548 by @martinbonnin)
- [IDE Plugin] Add NULL comparison inspection (by @aperfilyev)
- [IDE Plugin] Add inspection suppressor (#2519 by @aperfilyev)
- [IDE Plugin] Mixed named and positional parameters inspection (by @aperfilyev)
- [SQLite Driver] Add mingwX86 target. (#2558 by @enginegl)
- [SQLite Driver] Add M1 targets
- [SQLite Driver] Add linuxX64 support (#2456 by @chippmann)
- [MySQL Dialect] Add ROW_COUNT function to mysql (#2523)
- [PostgreSQL Dialect] postgres rename, drop column (by @pabl0rg)
- [PostgreSQL Dialect] PostgreSQL grammar doesn't recognize CITEXT
- [PostgreSQL Dialect] Include TIMESTAMP WITH TIME ZONE and TIMESTAMPTZ
- [PostgreSQL Dialect] Add grammar for PostgreSQL GENERATED columns
- [Runtime] Provide SqlDriver as a parameter to AfterVersion (#2534, 2614 by @ahmedre)

### Changed
- [Gradle Plugin] explicitely require Gradle 7.0 (#2572 by @martinbonnin)
- [Gradle Plugin] Make VerifyMigrationTask support Gradle's up-to-date checks (#2533 by @3flex)
- [IDE Plugin] Don't warn with "Join compares two columns of different types" when joining nullable with non-nullable type (#2550 by @pchmielowski)
- [IDE Plugin] Clarify the error for the lowercase 'as' in column type (by @aperfilyev)

### Fixed
- [IDE Plugin] Do not reparse under a new dialect if the project is already disposed (#2609)
- [IDE Plugin] If the associated virtual file is null, the module is null (#2607)
- [IDE Plugin] Avoid crashing during the unused query inspection (#2610)
- [IDE Plugin] Run the database sync write inside of a write action (#2605)
- [IDE Plugin] Let the IDE schedule SQLDelight syncronization
- [IDE Plugin] Fix npe in JavaTypeMixin (#2603 by @aperfilyev)
- [IDE Plugin] Fix IndexOutOfBoundsException in MismatchJoinColumnInspection (#2602 by @aperfilyev)
- [IDE Plugin] Add description for UnusedColumnInspection (#2600 by @aperfilyev)
- [IDE Plugin] Wrap PsiElement.generatedVirtualFiles into read action (#2599 by @aperfilyev)
- [IDE Plugin] Remove unnecessary nonnull cast (#2596)
- [IDE Plugin] Properly handle nulls for find usages (#2595)
- [IDE Plugin] Fix IDE autocomplete for generated files for Android (#2573 by @martinbonnin)
- [IDE Plugin] Fix npe in SqlDelightGotoDeclarationHandler (by @aperfilyev)
- [IDE Plugin] Mangle kotlin keywords in arguments inside insert stmt (#2433 by @aperfilyev)
- [IDE Plugin] Fix npe in SqlDelightFoldingBuilder (#2382 by @aperfilyev)
- [IDE Plugin] Catch ClassCastException in CopyPasteProcessor (#2369 by @aperfilyev)
- [IDE Plugin] Fix update live template (by @IliasRedissi)
- [IDE Plugin] Adds descriptions to intention actions (#2489 by @aperfilyev)
- [IDE Plugin] Fix exception in CreateTriggerMixin if table is not found (by @aperfilyev)
- [Compiler] Topologically sort table creation statemenets
- [Compiler] Stop invoking `forDatabaseFiles` callback on directories (#2532)
- [Gradle Plugin] Propagate generateDatabaseInterface task dependency to potential consumers (#2518 by @martinbonnin)


## [1.5.1] - 2021-07-16
[1.5.1]: https://github.com/sqldelight/sqldelight/releases/tag/1.5.1

### Added
- [PostgreSQL Dialect] PostgreSQL JSONB and ON Conflict Do Nothing (by @satook)
- [PostgreSQL Dialect] Adds support for PostgreSQL ON CONFLICT (column, ...) DO UPDATE (by @satook)
- [MySQL Dialect] Support MySQL generated columns (by @JGulbronson)
- [Native Driver] Add watchosX64 support
- [IDE Plugin] Add parameter types and annotations (by @aperfilyev)
- [IDE Plugin] Add action to generate 'select all' query (by @aperfilyev)
- [IDE Plugin] Show column types in autocomplete (by @aperfilyev)
- [IDE Plugin] Add icons to autocomplete (by @aperfilyev)
- [IDE Plugin] Add action to generate 'select by primary key' query (by @aperfilyev)
- [IDE Plugin] Add action to generate 'insert into' query (by @aperfilyev)
- [IDE Plugin] Add highlighting for column names, stmt identifiers, function names (by @aperfilyev)
- [IDE Plugin] Add remaining query generation actions (#489 by @aperfilyev)
- [IDE Plugin] Show parameter hints from insert-stmt (by @aperfilyev)
- [IDE Plugin] Table alias intention action (by @aperfilyev)
- [IDE Plugin] Qualify column name intention (by @aperfilyev)
- [IDE Plugin] Go to declaration for kotlin property (by @aperfilyev)

### Changed
- [Native Driver] Improve native transaction performance by avoiding freezing and shareable data structures when possible (by @andersio)
- [Paging 3] Bump Paging3 version to 3.0.0 stable
- [JS Driver] Upgrade sql.js to 1.5.0

### Fixed
- [JDBC SQLite Driver] Call close() on connection before clearing the ThreadLocal (#2444 by @hannesstruss)
- [RX extensions] Fix subscription / disposal race leak (#2403 by @pyricau)
- [Coroutines extension] Ensure we register query listener before notifying
- [Compiler] Sort notifyQueries to have consistent kotlin output file (by @thomascjy)
- [Compiler] Don't annotate select query class properties with @JvmField (by @eygraber)
- [IDE Plugin] Fix import optimizer (#2350 by @aperfilyev)
- [IDE Plugin] Fix unused column inspection (by @aperfilyev)
- [IDE Plugin] Add nested classes support to import inspection and class annotator (by @aperfilyev)
- [IDE Plugin] Fix npe in CopyPasteProcessor (#2363 by @aperfilyev)
- [IDE Plugin] Fix crash in InlayParameterHintsProvider (#2359 by @aperfilyev)
- [IDE Plugin] Fix insertion of blank lines when copy-pasting any text into create table stmt (#2431 by @aperfilyev)


## [1.5.0] - 2021-04-23
[1.5.0]: https://github.com/sqldelight/sqldelight/releases/tag/1.5.0

### Added
- [SQLite Javascript Driver] Enable sqljs-driver publication (#1667 by @dellisd)
- [Paging3 Extension] Extension for Android Paging 3 Library (#1786 by @kevincianfarini)
- [MySQL Dialect] Adds support for mysql's ON DUPLICATE KEY UPDATE conflict resolution. (by @rharter)
- [SQLite Dialect] Add compiler support for SQLite offsets() (by @qjroberts)
- [IDE Plugin] Add import quick fix for unknown type (#683 by @aperfilyev)
- [IDE Plugin] Add unused import inspection (#1161 by @aperfilyev)
- [IDE Plugin] Add unused query inspection (by @aperfilyev)
- [IDE Plugin] Add unused column inspection (#569 by @aperfilyev)
- [IDE Plugin] Automatically bring imports on copy/paste (#684 by @aperfilyev)
- [IDE Plugin] Pop a balloon when there are incompatibilities between gradle/intellij plugin versions
- [IDE Plugin] Insert Into ... VALUES(?) parameter hints (#506 by @aperfilyev)
- [IDE Plugin] Inline parameter hints (by @aperfilyev)
- [Runtime] Include an API in the runtime for running migrations with callbacks (#1844)

### Changed
- [Compiler] Smart cast "IS NOT NULL" queries (#867)
- [Compiler] Protect against keywords that will fail at runtime (#1471, #1629)
- [Gradle Plugin] Reduce size of gradle plugin from 60mb -> 13mb.
- [Gradle Plugin] Properly support android variants, and remove support for KMM target-specific sql (#1039)
- [Gradle Plugin] Pick a minimum sqlite version based on minsdk (#1684)
- [Native Driver] Native driver connection pool and performance updates

### Fixed
- [Compiler] NBSP before lambdas (by @oldergod)
- [Compiler] Fix incompatible types in generated bind* and cursor.get* statements
- [Compiler] SQL clause should persist adapted type (#2067)
- [Compiler] Column with only NULL keyword should be nullable
- [Compiler] Dont generate mapper lambda with type annotations (#1957)
- [Compiler] If custom queries would clash, use the file name as an additional package suffix (#1057, #1278)
- [Compiler] Ensure foreign key cascades cause query listeners to be notified (#1325, #1485)
- [Compiler] If unioning two of the same type, return the table type (#1342)
- [Compiler] Ensure params to ifnull and coalesce can be nullable (#1263)
- [Compiler] Correctly use query-imposed nullability for expressions
- [MySQL Dialect] Support MySQL if statements
- [PostgreSQL Dialect] Retrieve NUMERIC and DECIMAL as Double in PostgreSQL (#2118)
- [SQLite Dialect] UPSERT notifications should account for BEFORE/AFTER UPDATE triggers. (#2198 by @andersio)
- [SQLite Driver] Use multiple connections for threads in the SqliteDriver unless we are in memory (#1832)
- [JDBC Driver] JDBC Driver assumes autoCommit is true (#2041)
- [JDBC Driver] Ensure that we close connections on exception (#2306)
- [IDE Plugin] Fix GoToDeclaration/FindUsages being broken on Windows due to path separator bug (#2054 by @angusholder)
- [IDE Plugin] Ignore gradle errors instead of crashing in the IDE.
- [IDE Plugin] If a sqldelight file is moved to a non-sqldelight module, do not attempt codegen
- [IDE Plugin] Ignore codegen errors in IDE
- [IDE Plugin] Ensure that we dont try to negatively substring (#2068)
- [IDE Plugin] Also ensure project is not disposed before running gradle action (#2155)
- [IDE Plugin] Arithmetic on nullable types should also be nullable (#1853)
- [IDE Plugin] Make 'expand * intention' work with additional projections (#2173 by @aperfilyev)
- [IDE Plugin] If kotlin resolution fails during GoTo, dont attempt to go to sqldelight files
- [IDE Plugin] If IntelliJ encounters an exception while sqldelight is indexing, dont crash
- [IDE Plugin] Handle exceptions that happen while detecting errors before codegen in the IDE
- [IDE Plugin] Make the IDE plugin compatible with Dynamic Plugins (#1536)
- [Gradle Plugin] Race condition generating a database using WorkerApi (#2062 by @stephanenicolas)
- [Gradle Plugin] classLoaderIsolation prevents custom jdbc usage (#2048 by @benasher44)
- [Gradle Plugin] Improve missing packageName error message (by @vanniktech)
- [Gradle Plugin] SQLDelight bleeds IntelliJ dependencies onto buildscript class path (#1998)
- [Gradle Plugin] Fix gradle build caching (#2075)
- [Gradle Plugin] Do not depend on kotlin-native-utils in Gradle plugin (by @ilmat192)
- [Gradle Plugin] Also write the database if there are only migration files (#2094)
- [Gradle Plugin] Ensure diamond dependencies only get picked up once in the final compilation unit (#1455)

Also just a general shoutout to @3flex who did a lot of work to improve the SQLDelight infrastructure this release.

## [1.4.4] - 2020-10-08
[1.4.4]: https://github.com/sqldelight/sqldelight/releases/tag/1.4.4

### Added
- [PostgreSQL Dialect] Support data-modifying statements in WITH
- [PostgreSQL Dialect] Support substring function
- [Gradle Plugin] Added verifyMigrations flag for validating migrations during SQLDelight compilation (#1872)

### Changed
- [Compiler] Flag SQLite specific functions as unknown in non-SQLite dialects
- [Gradle Plugin] Provide a warning when the sqldelight plugin is applied but no databases are configured (#1421)

### Fixed
- [Compiler] Report an error when binding a column name in an ORDER BY clause (#1187 by @eygraber)
- [Compiler] Registry warnings appear when generating the db interface (#1792)
- [Compiler] Incorrect type inference for case statement (#1811)
- [Compiler] Provide better errors for migration files with no version (#2006)
- [Compiler] Required database type to marshal is incorrect for some database type ColumnAdapter's (#2012)
- [Compiler] Nullability of CAST (#1261)
- [Compiler] Lots of name shadowed warnings in query wrappers (#1946 by @eygraber)
- [Compiler] Generated code is using full qualifier names (#1939)
- [IDE Plugin] Trigger sqldelight code gen from gradle syncs
- [IDE Plugin] Plugin not regenerating database interface when changing .sq files (#1945)
- [IDE Plugin] Issue when moving files to new packages (#444)
- [IDE Plugin] If theres nowhere to move the cursor, do nothing instead of crashing (#1994)
- [IDE Plugin] Use empty package name for files outside of a gradle project (#1973)
- [IDE Plugin] Fail gracefully for invalid types (#1943)
- [IDE Plugin] Throw a better error message when encountering an unknown expression (#1958)
- [Gradle Plugin] SQLDelight bleeds IntelliJ dependencies onto buildscript class path (#1998)
- [Gradle Plugin] "JavadocIntegrationKt not found" compilation error when adding method doc in *.sq file (#1982)
- [Gradle Plugin] SqlDeslight gradle plugin doesn't support Configuration Caching (CoCa). (#1947 by @stephanenicolas)
- [SQLite JDBC Driver] SQLException: database in auto-commit mode (#1832)
- [Coroutines Extension] Fix IR backend for coroutines-extensions (#1918 by @dellisd)

## [1.4.3] - 2020-09-04
[1.4.3]: https://github.com/sqldelight/sqldelight/releases/tag/1.4.3

### Added
- [MySQL Dialect] Add support for MySQL last_insert_id function (by @lawkai)
- [PostgreSQL Dialect] Support SERIAL data type (by @veyndan & @felipecsl)
- [PostgreSQL Dialect] Support PostgreSQL RETURNING (by @veyndan)

### Fixed
- [MySQL Dialect] Treat MySQL AUTO_INCREMENT as having a default value (#1823)
- [Compiler] Fix Upsert statement compiler error (#1809 by @eygraber)
- [Compiler] Fix issue with invalid Kotlin being generated (#1925 by @eygraber)
- [Compiler] Have a better error message for unknown functions (#1843)
- [Compiler] Expose string as the type for the second parameter of instr
- [IDE Plugin] Fix daemon bloat and UI thread stalling for IDE plugin (#1916)
- [IDE Plugin] Handle null module scenario (#1902)
- [IDE Plugin] In unconfigured sq files return empty string for the package name (#1920)
- [IDE Plugin] Fix grouped statements and add an integration test for them (#1820)
- [IDE Plugin] Use built in ModuleUtil to find the module for an element (#1854)
- [IDE Plugin] Only add valid elements to lookups (#1909)
- [IDE Plugin] Parent can be null (#1857)

## [1.4.2] - 2020-08-27
[1.4.2]: https://github.com/sqldelight/sqldelight/releases/tag/1.4.2

### Added
- [Runtime] Support new JS IR backend
- [Gradle Plugin] Add generateSqlDelightInterface Gradle task. (by @vanniktech)
- [Gradle Plugin] Add verifySqlDelightMigration Gradle task. (by @vanniktech)

### Fixed
- [IDE Plugin] Use the gradle tooling API to facilitate data sharing between the IDE and gradle
- [IDE Plugin] Default to false for schema derivation
- [IDE Plugin] Properly retrieve the commonMain source set
- [MySQL Dialect] Added minute to mySqlFunctionType() (by @maaxgr)

## [1.4.1] - 2020-08-21
[1.4.1]: https://github.com/sqldelight/sqldelight/releases/tag/1.4.1

### Added
- [Runtime] Support Kotlin 1.4.0 (#1859)

### Changed
- [Gradle Plugin] Make AGP dependency compileOnly (#1362)

### Fixed
- [Compiler] Add optional javadoc to column defintion rule and to table interface generator (#1224 by @endanke)
- [SQLite Dialect] Add support for sqlite fts5 auxiliary functions highlight, snippet, and bm25 (by @drampelt)
- [MySQL Dialect] Support MySQL bit data type
- [MySQL Dialect] Support MySQL binary literals
- [PostgreSQL Dialect] Expose SERIAL from sql-psi (by @veyndan)
- [PostgreSQL Dialect] Add BOOLEAN data type (by @veyndan)
- [PostgreSQL Dialect] Add NULL column constraint (by @veyndan)
- [HSQL Dialect] Adds `AUTO_INCREMENT` support to HSQL (by @rharter)

## [1.4.0] - 2020-06-22
[1.4.0]: https://github.com/sqldelight/sqldelight/releases/tag/1.4.0

### Added
- [MySQL Dialect] MySQL support (by @JGulbronson & @veyndan)
- [PostgreSQL Dialect] Experimental PostgreSQL support (by @veyndan)
- [HSQL Dialect] Experimental H2 support (by @MariusVolkhart)
- [SQLite Dialect] SQLite FTS5 support (by @benasher44 & @jpalawaga)
- [SQLite Dialect] Support alter table rename column (#1505 by @angusholder)
- [IDE] IDE support for migration (.sqm) files
- [IDE] Add SQLDelight Live Templates that mimic built-in SQL Live Templates (#1154 by @veyndan)
- [IDE] Add new SqlDelight file action (#42 by @romtsn)
- [Runtime] transactionWithReturn API for transactions that return results
- [Compiler] Syntax for grouping multiple SQL statements together in a .sq file
- [Compiler] Support generating schemas from migration files
- [Gradle Plugin] Add a task for outputting migration files as valid sql

### Changed
- [Documentation] Overhaul of the documentation website (by @saket)
- [Gradle Plugin] Improve unsupported dialect error message (by @veyndan)
- [IDE] Dynamically change file icon based on dialect (by @veyndan)
- [JDBC Driver] Expose a JdbcDriver constructor off of javax.sql.DataSource (#1614)

### Fixed
- [Compiler]Support Javadoc on tables and fix multiple javadoc in one file (#1224)
- [Compiler] Enable inserting a value for synthesized columns (#1351)
- [Compiler] Fix inconsistency in directory name sanitizing (by @ZacSweers)
- [Compiler] Synthesized columns should retain nullability across joins (#1656)
- [Compiler] Pin the delete statement on the delete keyword (#1643)
- [Compiler] Fix quoting (#1525 by @angusholder)
- [Compiler] Fix the between operator to properly recurse into expressions (#1279)
- [Compiler] Give better error for missing table/column when creating an index (#1372)
- [Compiler] Enable using the outer querys projection in join constraints (#1346)
- [Native Driver] Make execute use transationPool (by @benasher44)
- [JDBC Driver] Use the jdbc transaction APIs instead of sqlite (#1693)
- [IDE] Fix virtualFile references to always be the original file (#1782)
- [IDE] Use the correct throwable when reporting errors to bugsnag (#1262)
- [Paging Extension] Fix leaky DataSource (#1628)
- [Gradle Plugin] If the output db file already exists when generating a schema, delete it (#1645)
- [Gradle Plugin] Fail migration validation if there are gaps
- [Gradle Plugin] Explicitely use the file index we set (#1644)

## [1.3.0] - 2020-04-03
[1.3.0]: https://github.com/sqldelight/sqldelight/releases/tag/1.3.0

* New: [Gradle] Dialect property to specify with sql dialect to compile against.
* New: [Compiler] #1009 Experimental support of the mysql dialect.
* New: [Compiler] #1436 Support of sqlite:3.24 dialect and upsert.
* New: [JDBC Driver] Split out JDBC driver from sqlite jvm driver.
* Fix: [Compiler] #1199 Support lambdas of any length.
* Fix: [Compiler] #1610 Fix the return type of avg() to be nullable.
* Fix: [IntelliJ] #1594 Fix path separator handling which broke Goto and Find Usages on Windows.

## [1.2.2] - 2020-01-22
[1.2.2]: https://github.com/sqldelight/sqldelight/releases/tag/1.2.2

* New: [Runtime] Support for Windows (mingW), tvOS, watchOS, and macOS architectures.
* Fix: [Compiler] Return type of sum() should be nullable.
* Fix: [Paging] Pass Transacter into QueryDataSourceFactory to avoid race conditions.
* Fix: [IntelliJ Plugin] Don't search through dependencies when looking for a file's package name.
* Fix: [Gradle] #862 Change validator logs in Gradle to debug level.
* Enhancement: [Gradle] Convert GenerateSchemaTask to use Gradle worker.
* Note: sqldelight-runtime artifact renamed to runtime.


## [1.2.1] - 2019-12-11
[1.2.1]: https://github.com/sqldelight/sqldelight/releases/tag/1.2.1

* Fix: [Gradle] Kotlin Native 1.3.60 support.
* Fix: [Gradle] #1287 Warning when syncing.
* Fix: [Compiler] #1469 SynetheticAccessor creation for query.
* Fix: [JVM Driver] Fixed memory leak.
* NOTE: The coroutine extension artifact requires kotlinx bintray maven repository be added to your buildscript.

## [1.2.0] - 2019-08-30
[1.2.0]: https://github.com/sqldelight/sqldelight/releases/tag/1.2.0

* New: [Runtime] Stable Flow api.
* Fix: [Gradle] Kotlin Native 1.3.50 support.
* Fix: [Gradle] #1380 Clean build sometimes fails.
* Fix: [Gradle] #1348 Running verify tasks prints "Could not retrieve functions".
* Fix: [Compile] #1405 Can't build project if query contains FTS table joined.
* Fix: [Gradle] #1266 Sporadic gradle build failure while having multiple database modules.

## [1.1.4] - 2019-07-11
[1.1.4]: https://github.com/sqldelight/sqldelight/releases/tag/1.1.4

* New: [Runtime] Experimental kotlin Flow api.
* Fix: [Gradle] Kotlin/Native 1.3.40 compatibility.
* Fix: [Gradle] #1243 Fix for usage of SQLDelight with Gradle configure on demand.
* Fix: [Gradle] #1385 Fix for usage of SQLDelight with incremental annotation processing.
* Fix: [Gradle] Allow gradle tasks to cache.
* Fix: [Gradle] #1274 Enable usage of sqldelight extension with kotlin dsl.
* Fix: [Compiler] Unique ids are generated for each query deterministically.
* Fix: [Compiler] Only notify listening queries when a transaction is complete.
* Fix: [JVM Driver] #1370 Force JdbcSqliteDriver users to supply a DB URL.

## [1.1.3] - 2019-04-14
[1.1.3]: https://github.com/sqldelight/sqldelight/releases/tag/1.1.3

* Gradle Metadata 1.0 release.

## [1.1.2] - 2019-04-14
[1.1.2]: https://github.com/sqldelight/sqldelight/releases/tag/1.1.2

* New: [Runtime] #1267 Logging driver decorator.
* Fix: [Compiler] #1254 Split string literals which are longer than 2^16 characters.
* Fix: [Gradle] #1260 generated sources are recognized as iOS source in Multiplatform Project.
* Fix: [IDE] #1290 kotlin.KotlinNullPointerException in CopyAsSqliteAction.kt:43.
* Fix: [Gradle] #1268 Running linkDebugFrameworkIos* tasks fail in recent versions.

## [1.1.1] - 2019-03-01
[1.1.1]: https://github.com/sqldelight/sqldelight/releases/tag/1.1.1

* Fix: [Gradle] Fix module dependency compilation for android projects.
* Fix: [Gradle] #1246 Set up api dependencies in afterEvaluate.
* Fix: [Compiler] Array types are properly printed.

## [1.1.0] - 2019-02-27
[1.1.0]: https://github.com/sqldelight/sqldelight/releases/tag/1.1.0

* New: [Gradle] #502 Allow specifying schema module dependencies.
* Enhancement: [Compiler] #1111 Table errors are sorted before other errors.
* Fix: [Compiler] #1225 Return the correct type for REAL literals.
* Fix: [Compiler] #1218 docid propagates through triggers.

## [1.0.3] - 2019-01-30
[1.0.3]: https://github.com/sqldelight/sqldelight/releases/tag/1.0.3

* Enhancement: [Runtime] #1195 Native Driver/Runtime Arm32.
* Enhancement: [Runtime] #1190 Expose the mapper from the Query type.

## [1.0.2] - 2019-01-26
[1.0.2]: https://github.com/sqldelight/sqldelight/releases/tag/1.0.2

* Fix: [Gradle Plugin] Update to kotlin 1.3.20.
* Fix: [Runtime] Transactions no longer swallow exceptions.

## [1.0.1] - 2019-01-21
[1.0.1]: https://github.com/sqldelight/sqldelight/releases/tag/1.0.1

* Enhancement: [Native Driver] Allow passing directory name to DatabaseConfiguration.
* Enhancement: [Compiler] #1173 Files without a package fail compilation.
* Fix: [IDE] Properly report IDE errors to Square.
* Fix: [IDE] #1162 Types in the same package show as error but work fine.
* Fix: [IDE] #1166 Renaming a table fails with NPE.
* Fix: [Compiler] #1167 Throws an exception when trying to parse complex SQL statements with UNION and SELECT.

## [1.0.0] - 2019-01-08
[1.0.0]: https://github.com/sqldelight/sqldelight/releases/tag/1.0.0

* New: Complete overhaul of generated code, now in kotlin.
* New: RxJava2 extensions artifact.
* New: Android Paging extensions artifact.
* New: Kotlin Multiplatform support.
* New: Android, iOS and JVM SQLite driver artifacts.
* New: Transaction API.

## [0.7.0] - 2018-02-12
[0.7.0]: https://github.com/sqldelight/sqldelight/releases/tag/0.7.0

 * New: Generated code has been updated to use the Support SQLite library only. All queries now generate statement objects instead of a raw strings.
 * New: Statement folding in the IDE.
 * New: Boolean types are now automatically handled.
 * Fix: Remove deprecated marshals from code generation.
 * Fix: Correct 'avg' SQL function type mapping to be REAL.
 * Fix: Correctly detect 'julianday' SQL function.


## [0.6.1] - 2017-03-22
[0.6.1]: https://github.com/sqldelight/sqldelight/releases/tag/0.6.1

 * New: Delete Update and Insert statements without arguments get compiled statements generated.
 * Fix: Using clause within a view used in a subquery doesn't error.
 * Fix: Duplicate types on generated Mapper removed.
 * Fix: Subqueries can be used in expressions that check against arguments.

## [0.6.0] - 2017-03-06
[0.6.0]: https://github.com/sqldelight/sqldelight/releases/tag/0.6.0

 * New: Select queries are now exposed as a `SqlDelightStatement` factory instead of string constants.
 * New: Query JavaDoc is now copied to statement and mapper factories.
 * New: Emit string constants for view names.
 * Fix: Queries on views which require factories now correctly require those factories are arguments.
 * Fix: Validate the number of arguments to an insert matches the number of columns specified.
 * Fix: Properly encode blob literals used in where clauses.
 * Gradle 3.3 or newer is required for this release.

## [0.5.1] - 2016-10-24
[0.5.1]: https://github.com/sqldelight/sqldelight/releases/tag/0.5.1

 * New: Compiled statements extend an abstract type.
 * Fix: Primitive types in parameters will be boxed if nullable.
 * Fix: All required factories for bind args are present in factory method.
 * Fix: Escaped column names are marshalled correctly.

## [0.5.0] - 2016-10-19
[0.5.0]: https://github.com/sqldelight/sqldelight/releases/tag/0.5.0

 * New: SQLite arguments can be passed typesafely through the Factory
 * New: IntelliJ plugin performs formatting on .sq files
 * New: Support for SQLite timestamp literals
 * Fix: Parameterized types can be clicked through in IntelliJ
 * Fix: Escaped column names no longer throw RuntimeExceptions if grabbed from Cursor.
 * Fix: Gradle plugin doesn't crash trying to print exceptions.

## [0.4.4] - 2016-07-20
[0.4.4]: https://github.com/sqldelight/sqldelight/releases/tag/0.4.4

 * New: Native support for shorts as column java type
 * New: Javadoc on generated mappers and factory methods
 * Fix: group_concat and nullif functions have proper nullability
 * Fix: Compatibility with Android Studio 2.2-alpha
 * Fix: WITH RECURSIVE no longer crashes plugin

## [0.4.3] - 2016-07-07
[0.4.3]: https://github.com/sqldelight/sqldelight/releases/tag/0.4.3

 * New: Compilation errors link to source file.
 * New: Right-click to copy SQLDelight code as valid SQLite.
 * New: Javadoc on named statements will appear on generated Strings.
 * Fix: Generated view models include nullability annotations.
 * Fix: Generated code from unions has proper type and nullability to support all possible columns.
 * Fix: sum and round SQLite functions have proper type in generated code.
 * Fix: CAST's, inner selects bugfixes.
 * Fix: Autocomplete in CREATE TABLE statements.
 * Fix: SQLite keywords can be used in packages.

## [0.4.2] - 2016-06-16
[0.4.2]: https://github.com/sqldelight/sqldelight/releases/tag/0.4.2

 * New: Marshal can be created from the factory.
 * Fix: IntelliJ plugin generates factory methods with proper generic order.
 * Fix: Function names can use any casing.

## [0.4.1] - 2016-06-14
[0.4.1]: https://github.com/sqldelight/sqldelight/releases/tag/0.4.1

 * Fix: IntelliJ plugin generates classes with proper generic order.
 * Fix: Column definitions can use any casing.

## [0.4.0] - 2016-06-14
[0.4.0]: https://github.com/sqldelight/sqldelight/releases/tag/0.4.0

 * New: Mappers are generated per query instead of per table.
 * New: Java types can be imported in .sq files.
 * New: SQLite functions are validated.
 * Fix: Remove duplicate errors.
 * Fix: Uppercase column names and java keyword column names do not error.

## [0.3.2] - 2016-05-14
[0.3.2]: https://github.com/sqldelight/sqldelight/releases/tag/0.3.2

 * New: Autocompletion and find usages now work for views and aliases.
 * Fix: Compile-time validation now allows functions to be used in selects.
 * Fix: Support insert statements which only declare default values.
 * Fix: Plugin no longer crashes when a project not using SQLDelight is imported.


## [0.3.1] - 2016-04-27
[0.3.1]: https://github.com/sqldelight/sqldelight/releases/tag/0.3.1

  * Fix: Interface visibility changed back to public to avoid Illegal Access runtime exceptions from method references.
  * Fix: Subexpressions are evaluated properly.


## [0.3.0] - 2016-04-26
[0.3.0]: https://github.com/sqldelight/sqldelight/releases/tag/0.3.0

  * New: Column definitions use SQLite types and can have additional 'AS' constraint to specify java type.
  * New: Bug reports can be sent from the IDE.
  * Fix: Autocomplete functions properly.
  * Fix: SQLDelight model files update on .sq file edit.
  * Removed: Attached databases no longer supported.


## [0.2.2] - 2016-03-07
[0.2.2]: https://github.com/sqldelight/sqldelight/releases/tag/0.2.2

 * New: Compile-time validation of the columns used by insert, update, delete, index, and trigger statements.
 * Fix: Don't crash IDE plugin on file move/create.


## [0.2.1] - 2016-03-07
[0.2.1]: https://github.com/sqldelight/sqldelight/releases/tag/0.2.1

 * New: Ctrl+`/` (Cmd+`/` on OSX) toggles comment of the selected line(s).
 * New: Compile-time validation of the columns used by SQL queries.
 * Fix: Support Windows paths in both the IDE and Gradle plugin.


## [0.2.0] - 2016-02-29
[0.2.0]: https://github.com/sqldelight/sqldelight/releases/tag/0.2.0

 * New: Added copy constructor to Marshal class.
 * New: Update to Kotlin 1.0 final.
 * Fix: Report 'sqldelight' folder structure problems in a non-failing way.
 * Fix: Forbid columns named `table_name`. Their generated constant clashes with the table name constant.
 * Fix: Ensure IDE plugin generates model classes immediately and regardless of whether `.sq` files were opened.
 * Fix: Support Windows paths in both the IDE and Gradle plugin.


## [0.1.2] - 2016-02-13
[0.1.2]: https://github.com/sqldelight/sqldelight/releases/tag/0.1.2

 * Fix: Remove code which prevented the Gradle plugin from being used in most projects.
 * Fix: Add missing compiler dependency on the Antlr runtime.


## [0.1.1] - 2016-02-12
[0.1.1]: https://github.com/sqldelight/sqldelight/releases/tag/0.1.1

 * Fix: Ensure the Gradle plugin points to the same version of the runtime as itself.


## [0.1.0] - 2016-02-12
[0.1.0]: https://github.com/sqldelight/sqldelight/releases/tag/0.1.0

Initial release.
