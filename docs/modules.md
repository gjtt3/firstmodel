# Modules / Screens

Every screen is a `Control.*Panel` (a `JPanel`) hosted in `AstriaFrame`'s
`CardLayout` behind a menu item. Common controls on nearly all panels:

- `userCmb` — account selector (populated from `ConfigManager.getUserList`);
  changing it sets `dbSchema` from `ConfigManager.dbUserMap`.
- `loadButton` — "刷新数据"; disables itself and shows `Loading....` while
  reloading.
- one or more `JTable`s backed by `DefaultTableModel`, with right-click
  context menus (导出 → `ExcelExporter`; 展示明细 → drill-down).

---

## Entry points

| Class | Purpose |
|---|---|
| `AstriaApplication` | Real main: `new Control.LoginFrame()`. |
| `Astria_MainEntry` | Legacy menu (`交易分析`: 持仓损益风险报告, 持仓损益场景分析, 现金流资产负债表). |
| `QutationApplication` | Quotes-only main: `new Control.QuotationFrame()` (`AstriaQuotation_V1.0.6.0`). |
| `Control.QuotationFrame` | `JTabbedPane` with 累计期权报价 / 价差期权报价 / 价差累计期权报价. |
| `Report_*` (7) | Standalone `JFrame` report demos with their own `main()`. |

---

## Authentication

### `Control.LoginFrame`
- Swing login window (`用户名` / `密码`), pre-filled from `userconfig.txt`.
- `Login()` queries `fsp_uat.astria_users` for `user_role`; on success opens
  `AstriaFrame(conn, user_role)` and writes the credentials to `userconfig.txt`.
- Note: the check `if(!user_role.isEmpty() || user_role == null)` is effectively
  always true (an `isEmpty()` or null user_role still proceeds) — see
  `build-and-run.md` known issues.

### `Control.AstriaFrame`
- Main window, title `Astria_V1.0.18.0`.
- Builds the `JMenuBar` and the `CardLayout`; role-based visibility:
  - `QT_ACC` → QT panels only (P12/P13/P15)
  - `LM_FINANCE` → daily PNL only (P3)
  - everyone else → all 21 panels/menus
- See `architecture.md` §5 for the full card/menu table.

---

## 持仓损益 (Position / PNL)

| Panel | Description |
|---|---|
| `PnlPanel` (P1) | 持仓损益风险报告. Filters: account combo, start/end date fields; multiple tables (`table0..table4`). Reads `pnltable`/`daily`/`tradesettlement`. |
| `SenarioPanel` (P2) | 持仓损益场景分析. Scenario PNL (`pnltable_sc`). |
| `DaliyPnlPanel` (P3) | 损益综合汇报表. Daily PNL by date (`dateField`), `pnltable`/`headline`. |
| `DaliyPnlPanel2` (P3_2) | 损益综合汇报表(New). Date-range version (`dateField`, `dateField2`), `pnltable2`. |
| `LivePnlPanel` (P4) | 实时头寸损益. Live positions (`pnltable_live`). |
| `ReportPanel` (P5) | 损益总结表. Summary report (`report1`, `cashflow_management`). |

## 市场分析 (Market analysis)

| Panel | Description |
|---|---|
| `AnalysisPanel` (P6) | 品种市场分析. Joins `ctp_data.*`, `ranked_trades`, and `investment_research.quantitative_scoring`. Has a date filter. |
| `StrategyPanel` (P7) | 策略分析. Strategy-level breakdown over `pnltable*` / `trade_future`. |

## 交易簿记 (Booking)

| Panel | Description |
|---|---|
| `BookPanel` (P8) | 交易簿记. Start-date filter; books futures/options/settlements (`trade_future`, `trade_option`, `tradesettlement`). |

## 期权报价 / QT (Quotes & accumulators)

| Panel | Description |
|---|---|
| `QuotationACCPanel` (P9) | 累计期权报价. Instrument combo (`InitInstrumentCmb`); `market_maker.quote_accumulator`, `setup_accumulator`. |
| `MMPanel` (P10) | 价差期权报价. `market_maker.quote_spreadoption2d`. |
| `QuotationSpreadACCPanel` (P11) | 价差累计期权报价. Two instrument combos (`instrumentCmb_1`, `instrumentCmb_2`); `market_maker.quote_spreadaccumulator`. |
| `QTACCPanel` (P12) | QT累计期权. Trade book for `trade_accumulator`. |
| `QTSACCPanel` (P13) | QT价差累计期权. Trade book for `trade_spreadaccumulator`. |
| `OptionAnalysisPanel` (P14) | 期权分析. Option trade analysis (`trade_option`). |
| `ClientProxyPanel` (P15) | 期权代持汇总. Client proxy summary; also uses `dbSchema_Oracle` (`market_maker`). |
| `AccountSummaryPanel` (P16) | 账户权益汇总. Account equity summary (`pnltable*`, account masters). |

### 定价设置 (Pricing setup forms)

| Panel | Description |
|---|---|
| `QuoteRequestForm` (P17) | 单边累积期权定价设置. Dynamic form built from `QuoteItem(title, parameters[], hint)` rows; inserts into `market_maker.setup_accumulator`. |
| `QuoteRequestForm_ACC` (P18) | 价差累积期权定价设置. Same pattern; inserts into `market_maker.setup_spreadaccumulator`. |

Both use a `GridBagLayout` form: each `QuoteItem` → `JLabel` + editable
`JComboBox` + grey italic hint label, plus a submit button.

## 现货交易 (Physical / logistics)

| Panel | Description |
|---|---|
| `PhysicalControl` (P19) | 现货业务 — **trade capture & schedule generation**. |
| `PhysicalTradePanel` (P20) | 现货交易 — **trade list + drill-down + settlement editing**. |
| `PhysicalInventoryPanel` (P21) | 库存管理 — **inventory/settlement view with charts**. |

### `PhysicalControl` (P19) — 现货业务

Trade-entry form built from `QuoteItem`s in two columns (`buildOriginalUI`):

`业务账户, 交易对手, 策略名称, 商品名称, 挂钩期货, 商品指数, 合同价格调整, 物流费用, 物流环节, 已入库, 已定价, 交易数量, 交货频率, 业务编号`

plus a right-hand `calender` panel of dependent fields (`setPrice` →
`comboMap1`) and a bottom date panel (`setStartEndDate` → `comboMap2`):

`交易日, 交货起始, 交货结束`

and a `CalendarTable` (日期 / 收盘价 / 行权价 / 数量 / 行权模式 / 操作) built by
`setCalendar()`.

Key behaviours:
- `autoGenerateQuoteId()` — `业务编号 = 账户_策略_商品`.
- `autoUpdateIndexList()` — refills 商品指数/挂钩期货 from
  `market_spotindex_definition` and `ctp_data.futures_price`.
- `autoUpdateOtherCells()` — enables/disables fields by 物流环节 (库存/采购/
  销售/生产).
- `submitTrade()` → `submitForm()` writes `trade_physicalswap` (with the
  `Legs` JSON) + `submitCalendar()` writes `physicalschedule`.
- `loadHolidaysFromDB()` + `spanBusinessDays()` compute delivery dates.
- 生产 (production) creates a **2-leg** swap (原料 → 产品) with
  `productionratio`; other procedures create a 1-leg swap.

### `PhysicalTradePanel` (P20) — 现货交易

- Top table `tableAccTrade` lists `trade_physicalswap`.
- Drill-down (right-click **展示明细**): `LoadQTAccHeadlineData` (legs from the
  `details` JSON), `LoadQTAccDailyReportData` (daily settlement),
  `LoadQTAccTradeSettlement` (editable settlement rows).
- Settlement editing: right-click `tableTradeConfirm` → **保存选中行** →
  `SaveTradeSettlementType` (updates `swapsettlement.action_type`,
  inserts `trade_future_physical`).
- **Right-click chart actions** (added for logistics flow):
  - `物流流量图` → `LogisticsFlowPlotter.plotSettlementFlow(...)`
  - `物流环节堆叠图` → `LogisticsFlowPlotter.plotStageFlow(...)`
- Export menus on all tables → `ExcelExporter`.

### `PhysicalInventoryPanel` (P21) — 库存管理

- Inventory/settlement views over `swapsettlement` + `trade_physicalswap`.
- Includes JFreeChart curves (imports `ChartFactory`, `ChartPanel`,
  `XYPlot`, `XYLineAndShapeRenderer`, `XYSeriesCollection`) and mouse-tracking
  (`ChartMouseListener`).
- Recent git history (see `git log`) shows active work here: "inventory
  summary", "switch original inventory sql to procedure", "new swapsettlement
  structure".

---

## Charting helpers

| Class | Package | Role |
|---|---|---|
| `TimeSeriesPlotter` | default + `Control` | single-series JFreeChart line |
| `TimeSeriesDataLoader` | default + `Control` | loads series from `pnltable_live`/DB and plots |
| `LogisticsFlowPlotter` | `Control` | multi-series flow curve + stacked bar (see `charts-logistics-flow.md`) |
| `MultipleTimeSeriesChart` | default | demo: two stacked `ChartPanel`s |
| `PlotWithMouseTracking` | default | demo: `ChartMouseListener` coordinates |

---

## Utility classes

| Class | Role |
|---|---|
| `utility.ConfigManager` | roles, schemas, credentials, user lists (singleton) |
| `utility.ConfigManager0` | legacy copy |
| `utility.ConfigManager_Market` | market-vol/corr DB config |
| `utility.MysqlConnection` | JDBC wrapper + heartbeat |
| `utility.MysqlThread` | unused stub |
| `utility.ExcelExporter` | `JTable` → TSV file |

## Demos / non-application code

| Path | Role |
|---|---|
| `CombineTest/*` | JTable cell-merging demo (`CombineTable`/`CombineTableUI`/`CombineData`/`CombineColumnRender`/`Test`) |
| `RightClickMenuExample` | `JPopupMenu` demo |
| `MultipleTimeSeriesChart`, `PlotWithMouseTracking` | JFreeChart demos |
| `Report_*` | standalone report frames |
