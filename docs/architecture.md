# Architecture

## 1. Runtime shape

A single-process **Swing desktop client** that talks directly to MySQL over
JDBC. There is no server tier, no message bus, no ORM, and no web layer.

```
┌──────────────────────────────────────────────────────────┐
│  JVM                                                     │
│  ┌──────────────┐   ┌────────────────────────────────┐   │
│  │ LoginFrame   │──▶│ AstriaFrame (JFrame)           │   │
│  │ (auth)       │   │  ├─ JMenuBar (role-based)      │   │
│  └──────────────┘   │  └─ mainPanel: CardLayout      │   │
│                     │       P1..P21 → *Panel (JPanel)│   │
│                     └──────────────┬─────────────────┘   │
│                                    │ each panel has      │
│                                    │ SetConn/InitUI/     │
│                                    │ InitData            │
│                                    ▼                     │
│                     ┌────────────────────────────────┐   │
│                     │ utility.MysqlConnection        │   │
│                     │  - one shared Connection       │   │
│                     │  - Query()/Update()/Release()  │   │
│                     │  - heartbeat thread (5 min)    │   │
│                     └──────────────┬─────────────────┘   │
└────────────────────────────────────┼─────────────────────┘
                                     ▼
                     MySQL 140.207.239.100:3306
                     schemas: fsp_uat, fsp_uat2, fsp_uat3,
                              fsp_uat6, fsp_uat7, fsp_nj, ...
```

## 2. Startup flow

1. `AstriaApplication.main` → `new Control.LoginFrame()`.
2. `LoginFrame` constructs a `MysqlConnection` (opens the connection, starts
   the heartbeat thread).
3. On login, it queries
   `fsp_uat.astria_users` for `user_role` matching `user_name`/`user_pwd`,
   then `new Control.AstriaFrame(conn, user_role)`.
4. `AstriaFrame` builds the menu bar, eagerly constructs every panel for the
   role, wires `SetConn` → `InitUI` → `InitData`, and shows the frame.
5. On window close, `conn.ReleaseConnection()` is called.

Alternative entry points (see `build-and-run.md`):
`Astria_MainEntry` (reports only), `QutationApplication` → `Control.QuotationFrame`
(quotes only), and the seven `Report_*` standalone `JFrame`s.

## 3. Package layout

| Package | Contents | Notes |
|---|---|---|
| *(default)* | `AstriaApplication`, `Astria_MainEntry`, `QutationApplication`, `Report_*`, `TimeSeriesPlotter`, `TimeSeriesDataLoader`, `MultipleTimeSeriesChart`, `PlotWithMouseTracking`, `RightClickMenuExample` | Entry points + legacy/demo chart code |
| `Control` | `AstriaFrame`, `LoginFrame`, 21 `*Panel`, `TimeSeriesPlotter`, `TimeSeriesDataLoader`, `LogisticsFlowPlotter` | The actual application |
| `utility` | `ConfigManager`, `ConfigManager0`, `ConfigManager_Market`, `MysqlConnection`, `MysqlThread`, `ExcelExporter` | Config, DB access, export |
| `CombineTest` | `CombineTable`, `CombineTableUI`, `CombineData`, `CombineColumnRender`, `Test` | Standalone JTable cell-merge demo |
| `test/java` | *(empty)* | No automated tests |

> Classes in the **default package cannot be imported from `Control`** (Java
> rule). That is why `Control` has its own `TimeSeriesPlotter` /
> `TimeSeriesDataLoader` copies and why `LogisticsFlowPlotter` lives in
> `package Control`.

## 4. The panel contract

Every screen is a `JPanel` (some `javax.swing.JPanel`, some `javax.swing.JPanel`
subclasses referenced via `Control.*`) exposing the same lifecycle:

```java
public void SetConn(MysqlConnection conn);   // store shared connection (and raw Connection for prepared statements)
public void InitUI();                        // build the Swing widgets
public void InitData();                      // initial load
```

Exceptions / variations:

- `PhysicalControl` uses `PhysicalControl_Init()` instead of `InitUI()`.
- `QuoteRequestForm` / `QuoteRequestForm_ACC` use `QuoteRequestForm()` /
  `QuoteRequestForm_ACC()` instead of `InitData()`.
- `AstriaFrame` calls panels in the order `InitUI()` → `SetConn()` → `InitData()`
  for most panels (a few are `SetConn()` → `InitUI()` → `InitData()`); panel
  code must tolerate `InitUI()` running before `SetConn()` (it only builds
  widgets; no DB access in `InitUI`).

Common panel fields:

```java
private String dbSchema;     // resolved from ConfigManager.dbUserMap
private JComboBox userCmb;   // account switcher (some panels)
private JTable table0/table1...;
private MysqlConnection conn;
```

## 5. Menu & CardLayout wiring (`AstriaFrame`)

`AstriaFrame.InitUserMenu()` is a single large method that:

1. Builds seven `JMenu`s and their `JMenuItem`s (the labels are the Chinese
   screen names).
2. Branches on `user_role`:
   - `QT_ACC` → only `QTACCPanel`, `QTSACCPanel`, `ClientProxyPanel` (P12/P13/P15).
   - `LM_FINANCE` → only `DaliyPnlPanel` (P3).
   - **else** (all other roles) → all 21 panels, all menus.
3. Each `JMenuItem`'s `ActionListener` sets the frame title and calls
   `cardLayout.show(mainPanel, "P<n>")`.

Card keys: `P1 P2 P3 P3_2 P4 P5 P6 P7 P8 P9 P10 P11 P12 P13 P14 P15 P16 P17 P18 P19 P20 P21`.

| Card | Panel | Menu item |
|---|---|---|
| P1 | `PnlPanel` | 持仓损益风险报告 |
| P2 | `SenarioPanel` | 持仓损益场景分析 |
| P3 | `DaliyPnlPanel` | 损益综合汇报表 |
| P3_2 | `DaliyPnlPanel2` | 损益综合汇报表(New) |
| P4 | `LivePnlPanel` | 实时头寸损益 |
| P5 | `ReportPanel` | 损益总结表 |
| P6 | `AnalysisPanel` | 品种市场分析 |
| P7 | `StrategyPanel` | 策略分析 |
| P8 | `BookPanel` | 交易簿记 |
| P9 | `QuotationACCPanel` | 累计期权报价 |
| P10 | `MMPanel` | 价差期权报价 |
| P11 | `QuotationSpreadACCPanel` | 价差累计期权报价 |
| P12 | `QTACCPanel` | QT累计期权 |
| P13 | `QTSACCPanel` | QT价差累计期权 |
| P14 | `OptionAnalysisPanel` | 期权分析 |
| P15 | `ClientProxyPanel` | 期权代持汇总 |
| P16 | `AccountSummaryPanel` | 账户权益汇总 |
| P17 | `QuoteRequestForm` | 单边累积期权定价设置 |
| P18 | `QuoteRequestForm_ACC` | 价差累积期权定价设置 |
| P19 | `PhysicalControl` | 现货业务 |
| P20 | `PhysicalTradePanel` | 现货交易 |
| P21 | `PhysicalInventoryPanel` | 库存管理 |

## 6. Data-access layer

`utility.MysqlConnection` wraps a **single static JDBC `Connection`**:

```java
public static Connection getConnection()   // lazy reconnect
public ResultSet Query(String sql)         // new Statement, executeQuery
public boolean Update(String sql)          // new Statement, executeUpdate
public boolean ReleaseStatement()          // closes the last Statement
public boolean ReleaseConnection()         // closes the shared Connection
```

Key properties / conventions:

- `jdbcUrl`, `dbUsername`, `dbPassword` come from
  `ConfigManager.GetConfigManager()` (in the constructor).
- A **heartbeat thread** runs `show variables like '%version%'` every 5 min
  (`Thread.sleep(300000)`) and prints `Database connection HeartBeat!`.
- `Query()` returns `null` on SQL error (e.g. error 1146 = table missing), so
  callers must null-check the `ResultSet`.
- `ReleaseStatement()` closes only the **most recent** `dbStatement`; panels
  call it in a `finally` after consuming a `ResultSet`.
- Queries are built by **string concatenation** throughout the codebase
  (`"... where trade_id = '" + tradeId + "'"`). A few newer paths
  (`PhysicalTradePanel.SaveTradeSettlementType`, `swapsettlement` writes) use
  `PreparedStatement` on `conn.getConnection()`.
- Result handling pattern: `ResultSetMetaData` → column names/types →
  `while (rs.next())` → format `DOUBLE`/`DECIMAL` to 2 dp, `DATETIME` to
  `yyyy-MM-dd`, `addRow` to a `DefaultTableModel`.

## 7. Threading model

- Swing work happens on the **EDT** via `SwingUtilities.invokeLater(...)`
  (used when opening report frames and charts).
- DB calls are made **synchronously on the EDT** from button listeners and
  `InitData()` — this can block the UI on slow queries. The `loadButton`
  pattern disables the button and sets text `"Loading...."` around the call
  but still runs on the EDT.
- The only background thread is the `MysqlConnection` heartbeat.
- `utility.MysqlThread` is an **unused stub** (its `run()` is empty).

## 8. Cross-cutting patterns

- **Charts**: `TimeSeriesPlotter` (single-series line), `LogisticsFlowPlotter`
  (multi-series line + stacked bar), `PlotWithMouseTracking` (demo). All
  JFreeChart; see `charts-logistics-flow.md`.
- **Export**: `utility.ExcelExporter.exportTable(JTable, File)` writes
  tab-separated text (despite the `.xls` extension). Triggered from
  right-click "导出" menus via a `FileDialog`.
- **Right-click menus**: `JPopupMenu` + `JMenuItem` built per table, e.g.
  `PhysicalTradePanel.createRightClickMenuTrade()`.
- **Context / account switching**: most panels carry a `userCmb` populated from
  `ConfigManager.getUserList(role, marketFlag)`; selection updates `dbSchema`
  via `ConfigManager.dbUserMap`.

## 9. Known structural issues

- Credentials are **hard-coded** in `ConfigManager` (and `ConfigManager0`,
  `ConfigManager_Market`) and in some panels; `userconfig.txt` stores the last
  login in plaintext.
- `LoginFrame` concatenates credentials into SQL (injection risk).
- Duplicate/legacy config classes: `ConfigManager` vs `ConfigManager0` vs
  `ConfigManager_Market`.
- Two copies of `TimeSeriesPlotter` / `TimeSeriesDataLoader`
  (default package + `Control`).
- Panels are all created eagerly at startup (slow start, high memory) and all
  live for the frame's lifetime.
- Heavy copy-paste across panels (same `SetConn/InitUI/InitData` skeleton).
- Default-package classes can't be reused from `Control`.
