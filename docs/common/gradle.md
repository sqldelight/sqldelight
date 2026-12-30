# Gradle

For greater customization, you can declare databases explicitly using the Gradle DSL.

## SQLDelight Configuration

### `databases`

Container for databases. Configures SQLDelight to create each database with the given name.

=== "Kotlin"
    ```kotlin
    sqldelight {
      databases {
        create("MyDatabase") {
          // Database configuration here.
        }
      }
    }
    ```
=== "Groovy"
    ```groovy
    sqldelight {
      databases {
        MyDatabase {
          // Database configuration here.
        }
      }
    }
    ```

----

### `linkSqlite`

Type: `Property<Boolean>`

For native targets. Whether sqlite should be automatically linked.
This adds the necessary metadata for linking sqlite when the project is compiled to a dynamic framework (which is the default in recent versions of KMP).

Note that for a static framework, this flag has no effect.
The XCode build that imports the project should add `-lsqlite3` to the linker flags.
Alternatively [add a project dependency](https://kotlinlang.org/docs/native-cocoapods-libraries.html) on the [sqlite3](https://cocoapods.org/pods/sqlite3) pod via the cocoapods plugin.
Another option that may work is adding `sqlite3` to the cocoapods [`spec.libraries` setting](https://guides.cocoapods.org/syntax/podspec.html#libraries) e.g. in Gradle Kotlin DSL: `extraSpecAttributes["libraries"] = "'c++', 'sqlite3'".`

Defaults to `true`.

=== "Kotlin"
    ```kotlin
    linkSqlite.set(true)
    ```
=== "Groovy"
    ```groovy
    linkSqlite = true
    ```

## Database Configuration

### `packageName`

Type: `Property<String>`

Package name used for the database class.

=== "Kotlin"
    ```kotlin
    packageName.set("com.example.db")
    ```
=== "Groovy"
    ```groovy
    packageName = "com.example.db"
    ```

----

### `srcDirs`

Type: `ConfigurableFileCollection`

A collection of folders that the plugin will look in for your `.sq` and `.sqm` files.

Defaults to `src/[prefix]main/sqldelight` with prefix depending on the applied Kotlin plugin, e.g., `common` for multiplatform.

=== "Kotlin"
    ```kotlin
    srcDirs.setFrom("src/main/sqldelight")
    ```
=== "Groovy"
    ```groovy
    srcDirs = ['src/main/sqldelight']
    ```

#### `srcDirs(vararg objects: Any)`

A collection of objects that the plugin will look in for your `.sq` and `.sqm` files.

=== "Kotlin"
    ```kotlin
    srcDirs("src/main/sqldelight", "main/sqldelight")
    ```
=== "Groovy"
    ```groovy
    srcDirs('src/main/sqldelight', 'main/sqldelight')
    ```

----

### `schemaOutputDirectory`

Type: `DirectoryProperty`

The directory where `.db` schema files should be stored, relative to the project root.
These files are used to verify that migrations yield a database with the latest schema.

Defaults to `null`.
If `null`, the migration verification tasks will not be created.

=== "Kotlin"
    ```kotlin
    schemaOutputDirectory.set(file("src/main/sqldelight/databases"))
    ```
=== "Groovy"
    ```groovy
    schemaOutputDirectory = file("src/main/sqldelight/databases")
    ```

----

### `dependency`

Type: `Project`

Optionally specify schema dependencies on other gradle projects [(see below)](#schema-dependencies).

=== "Kotlin"
    ```kotlin
    dependency(project(":other-project"))
    ```
=== "Groovy"
    ```groovy
    dependency project(":other-project")
    ```

----

### `dialect`

Type: `String` or `Provider<MinimalExternalModuleDependency>`

The SQL dialect you would like to target. Dialects are selected using a gradle dependency.
These dependencies can be specified as `app.cash.sqldelight:{dialect module}:{{ versions.sqldelight }}`.
See below for available dialects.

For Android projects, the SQLite version is automatically selected based on your `minSdk`.
Otherwise defaults to SQLite 3.18.

Available dialects:

* HSQL: `hsql-dialect`
* MySQL: `mysql-dialect`
* PostgreSQL: `postgresql-dialect`
* SQLite 3.18: `sqlite-3-18-dialect`
* SQLite 3.24: `sqlite-3-24-dialect`
* SQLite 3.25: `sqlite-3-25-dialect`
* SQLite 3.30: `sqlite-3-30-dialect`
* SQLite 3.33: `sqlite-3-33-dialect`
* SQLite 3.35: `sqlite-3-35-dialect`
* SQLite 3.37: `sqlite-3-37-dialect`
* SQLite 3.38: `sqlite-3-38-dialect`
* SQLite 3.39: `sqlite-3-39-dialect`
* SQLite 3.44: `sqlite-3-44-dialect`
* SQLite 3.45: `sqlite-3-45-dialect`

=== "Kotlin"
    ```kotlin
    dialect("app.cash.sqldelight:sqlite-3-24-dialect:{{ versions.sqldelight }}")
    ```
=== "Groovy"
    ```groovy
    dialect 'app.cash.sqldelight:sqlite-3-24-dialect:{{ versions.sqldelight }}'
    ```

----

### `verifyMigrations`

Type: `Property<Boolean>`

If set to true, migration files will fail during the build process if there are any errors in them.

Defaults to `false`.

=== "Kotlin"
    ```kotlin
    verifyMigrations.set(true)
    ```
=== "Groovy"
    ```groovy
    verifyMigrations = true
    ```

----

### `treatNullAsUnknownForEquality`

Type: `Property<Boolean>`

If set to true, SQLDelight will not replace an equality comparison with a nullable typed value when using `IS`.

Defaults to `false`.

=== "Kotlin"
    ```kotlin
    treatNullAsUnknownForEquality.set(true)
    ```
=== "Groovy"
    ```groovy
    treatNullAsUnknownForEquality = true
    ```

----

### `generateAsync`

Type: `Property<Boolean>`

If set to true, SQLDelight will generate suspending query methods for use with asynchronous drivers.

Defaults to `false`.

=== "Kotlin"
    ```kotlin
    generateAsync.set(true)
    ```
=== "Groovy"
    ```groovy
    generateAsync = true
    ```

----

### `kotlinLanguageVersion`

Type: `Property<String>`

Sets the target language version for generated Kotlin code. Use a major and minor
version such as `2.4`. Choose a version supported by every compilation that uses
the generated sources. This option is unset by default and leaves the Kotlin
compiler configuration unchanged.

=== "Kotlin"
    ```kotlin
    kotlinLanguageVersion.set("2.4")
    ```
=== "Groovy"
    ```groovy
    kotlinLanguageVersion = "2.4"
    ```

----

### `generateIgnorableReturnValue`

Type: `Property<Boolean>`

When enabled with `kotlinLanguageVersion` set to `2.2` or higher, SQLDelight adds
`@IgnorableReturnValue` to individual INSERT, UPDATE, and DELETE methods that
return a row count. Queries that return rows and grouped statements are unaffected.

Enable Kotlin's return value checker separately with `-Xreturn-value-checker=check`
or `-Xreturn-value-checker=full` in every compilation that uses these sources.
Kotlin rejects the annotation when the checker is disabled.

Defaults to `false`.

=== "Kotlin"
    ```kotlin
    kotlinLanguageVersion.set("2.4")
    generateIgnorableReturnValue.set(true)
    ```
=== "Groovy"
    ```groovy
    kotlinLanguageVersion = "2.4"
    generateIgnorableReturnValue = true
    ```

----

### `deriveSchemaFromMigrations`

Type: `Property<Boolean>`

If set to true, the schema for your database will be derived from your `.sqm` files as if each migration had been applied.
If false, your schema is defined in `.sq` files.

Defaults to `false`.

=== "Kotlin"
    ```kotlin
    deriveSchemaFromMigrations.set(true)
    ```
=== "Groovy"
    ```groovy
    deriveSchemaFromMigrations = true
    ```

----

### `expandSelectStar`

Type: `Property<Boolean>`

If set to true, SQLDelight will rewrite `SELECT *` statements to explicitly reference each of the actual resulting columns.

For example, the `getAll` query below
```sql
CREATE TABLE hockey_player (
  id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
  name TEXT NOT NULL,
  number INTEGER NOT NULL
);

getAll:
SELECT * FROM hockey_player;
```
will be rewritten as `SELECT hockey_player.id, hockey_player.name, hockey_player.number FROM hockey_player;`.

Defaults to `true`.

=== "Kotlin"
    ```kotlin
    expandSelectStar.set(true)
    ```
=== "Groovy"
    ```groovy
    expandSelectStar = true
    ```

----

### `codegenExcludedColumns`

Type: `SetProperty<String>`

A set of `table.column` values to omit from generated models and expanded `SELECT *` projections.
Table and column names must use the same case as the SQLDelight schema source.
This only affects code generation; it does not change the SQL schema or generated migration output.

This can be used to update generated Kotlin APIs before a follow-up schema migration drops the column.
SQLDelight fails compilation if a configured table or column does not exist, or if a model-bound insert,
`SELECT` result column, or `RETURNING` clause explicitly lists a codegen-excluded column.
Because this is codegen-only, applications are responsible for ensuring any still-existing excluded
column can be omitted from writes until it is dropped, for example with a nullable column or default value.

If your `.sq` files contain `CREATE TABLE` schema definitions, keep the excluded column in the schema
definition until the physical schema migration drops it. Remove explicit query references to the column,
but leave the schema source reflecting the current database shape.

Defaults to empty.

=== "Kotlin"
    ```kotlin
    codegenExcludedColumns.set(setOf("hockey_player.number"))
    ```
=== "Groovy"
    ```groovy
    codegenExcludedColumns = ["hockey_player.number"]
    ```

{% include 'common/gradle-dependencies.md' %}
