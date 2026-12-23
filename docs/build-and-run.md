# Build & Run

## 1. Toolchain

| Item | Value |
|---|---|
| Java | 21 (`maven.compiler.source/target = 21`) |
| Build | Maven |
| Source root | `src/` (`<sourceDirectory>src</sourceDirectory>` in `pom.xml`) |
| Output | `target/` (Maven) or `bin/` (VS Code) |
| Dependencies | FlatLaf 3.4 (+extras), Jackson 2.22.0, mysql-connector-j 9.7.0, jfreechart 1.5.5, jcommon 1.0.24, org.json 20230227 |

## 2. Maven

```bash
mvn -o compile        # offline; needs deps in ~/.m2
mvn compile           # online
```

`pom.xml` declares all dependencies; `mvn compile` produces
`target/classes/...`. There is no `exec`/`shade` plugin configured, so run via
the IDE or with an explicit classpath.

## 3. VS Code

`.vscode/settings.json`:

```json
{
  "java.project.referencedLibraries": ["lib/**/*.jar"],
  "java.project.sourcePaths": ["src"],
  "java.project.outputPath": "bin"
}
```

`.vscode/launch.json` launches the currently open file's `mainClass`. Open a
class with a `main` (e.g. `AstriaApplication.java`) and Run.

## 4. Entry points

| Main class | What it starts |
|---|---|
| `AstriaApplication` | **Normal app**: `LoginFrame` → `AstriaFrame` (role-based UI). |
| `QutationApplication` | `Control.QuotationFrame` — quotes only (3 tabs). |
| `Astria_MainEntry` | Legacy `交易分析` report launcher. |
| `Report_PNLTable_withPlot` | Standalone PNL report frame |
| `Report_PNLSC_withPlot` | Standalone scenario PNL report frame |
| `Report_CashFlow` / `Report_Cashflow`* | Standalone cash-flow frame |
| `Report_PNLTable`, `Report_TableStruct`, `Report_TableSystem`, `Report_TableSystem_withGraph` | Standalone report frames |
| `TimeSeriesDataLoader`, `MultipleTimeSeriesChart`, `PlotWithMouseTracking`, `RightClickMenuExample` | Chart/menu demos |
| `CombineTest.Test` | JTable cell-merge demo |

\* class name is `Report_Cashflow` (file `Report_Cashflow.java`).

### Running with Maven without a shade plugin

```bash
mvn -o compile
java -cp "target/classes:lib/mysql-connector-j-9.0.0.jar:lib/jfreechart-1.5.5.jar:lib/jcommon-1.0.23.jar:lib/json-20230227.jar" <MainClass>
```

(Adjust jar file names to match `lib/`; `lib/` is the vendored copy used by VS
Code, while Maven uses `~/.m2`.)

## 5. Database prerequisites

The app connects immediately at `LoginFrame` construction:

```
jdbc:mysql://140.207.239.100:3306/fsp_uat   (root / hard-coded password)
```

Required schemas/tables are listed in `data-model.md`. `fsp_uat.astria_users`
must contain the login user with `user_role` set (e.g. `QT_ACC`,
`LM_FINANCE`, or a regular role).

## 6. Known rough edges / known issues

- **Hard-coded credentials** in `ConfigManager` and `ConfigManager0` /
  `ConfigManager_Market`; `userconfig.txt` stores the password in plaintext.
- **SQL injection**: login and most queries are built by string concatenation.
  Only a few write paths use `PreparedStatement`.
- `LoginFrame` success check `if(!user_role.isEmpty() || user_role == null)`
  is logically always true — an unknown user with an empty role still opens
  `AstriaFrame`.
- **Shared static `Connection`** in `MysqlConnection` reused across panels
  and a background heartbeat thread; no connection pooling.
- **EDT blocking**: DB queries run on the Swing event thread from listeners
  and `InitData()`.
- **All panels built eagerly** at startup → slow login, high memory.
- **Duplicate classes**: `TimeSeriesPlotter` / `TimeSeriesDataLoader` exist in
  both the default package and `Control`; `ConfigManager` / `ConfigManager0`
  duplicate config. Default-package classes can't be imported from `Control`.
- `ExcelExporter` writes TSV, not real `.xls` (files are named `.xls`).
- `MysqlThread` is an unused stub.
- `src/test/java` has no tests.
- Untracked/stale files can appear in `src/` (e.g. a stray
  `src/PhysicalTradePanel.java`); the real source is under `src/Control/`.

## 7. Recent history (git)

```
02c9996 Added: more variables for inventory summary
e53aec5 Updated: add plotting functions
c09266b Updated: added new features to inventory manangement
1eec7f6 Updated: added new features for inventory summary
...   (inventory/settlement focus)
```

Active development is concentrated in `PhysicalInventoryPanel` /
`PhysicalTradePanel` (现货库存/交割) and charting.
