# Astria Interface — System Documentation

**Astria Commodity Trading & Risk Management (CTRM)** desktop client.
A Swing-based back-office/risk workspace over a MySQL data warehouse.

| | |
|---|---|
| Language / runtime | Java 21 (`maven.compiler.source/target = 21`) |
| UI toolkit | Swing (FlatLaf 3.4 look & feel) |
| Charts | JFreeChart 1.5.5 (+ jcommon 1.0.24) |
| JSON | org.json 20230227, Jackson databind 2.22.0 |
| Database | MySQL (`mysql-connector-j` 9.7.0), multiple schemas |
| Build | Maven (`mvn -o compile`), source root = `src/` |
| Version string | `Astria_V1.0.18.0` (see `Control.AstriaFrame`) |

> **Note:** this is a **Swing desktop application**. There is no Vaadin, no web
> server, and no REST layer in this repository. Vaadin Charts is *not* used —
> all charts are JFreeChart. See [`charts-logistics-flow.md`](charts-logistics-flow.md).

---

## Documentation map

| Document | What it covers |
|---|---|
| [`architecture.md`](architecture.md) | Package layout, startup flow, `AstriaFrame` menu/CardLayout, panel contract, threading model, data-access layer |
| [`data-model.md`](data-model.md) | Schemas, tables, key columns, and which screen reads/writes which table |
| [`modules.md`](modules.md) | Every screen/panel: purpose, key controls, data sources, right-click actions |
| [`configuration.md`](configuration.md) | `ConfigManager`, roles → schemas, users, logins, `userconfig.txt`, DB connection lifecycle |
| [`build-and-run.md`](build-and-run.md) | Maven/VS Code setup, entry points, packaging, known rough edges |
| [`charts-logistics-flow.md`](charts-logistics-flow.md) | Charting with JFreeChart and the logistics/settlement flow charts |

---

## 10-second mental model

```
AstriaApplication.main
  └─ Control.LoginFrame            (username/password → user_role)
       └─ Control.AstriaFrame      (JFrame, CardLayout, role-based menus)
            ├─ PnlPanel            "持仓损益风险报告"
            ├─ SenarioPanel        "持仓损益场景分析"
            ├─ DaliyPnlPanel       "损益综合汇报表"
            ├─ DaliyPnlPanel2      "损益综合汇报表(New)"
            ├─ LivePnlPanel        "实时头寸损益"
            ├─ ReportPanel         "损益总结表"
            ├─ AnalysisPanel       "品种市场分析"
            ├─ StrategyPanel       "策略分析"
            ├─ BookPanel           "交易簿记"
            ├─ QuotationACCPanel   "累计期权报价"
            ├─ MMPanel             "价差期权报价"
            ├─ QuotationSpreadACCPanel "价差累计期权报价"
            ├─ QTACCPanel          "QT累计期权"
            ├─ QTSACCPanel         "QT价差累计期权"
            ├─ OptionAnalysisPanel "期权分析"
            ├─ ClientProxyPanel    "期权代持汇总"
            ├─ AccountSummaryPanel "账户权益汇总"
            ├─ QuoteRequestForm    "单边累积期权定价设置"
            ├─ QuoteRequestForm_ACC"价差累积期权定价设置"
            ├─ PhysicalControl     "现货业务"
            ├─ PhysicalTradePanel  "现货交易"
            └─ PhysicalInventoryPanel "库存管理"
```

Every panel is a `JPanel` with the same three-method lifecycle:

```java
panel.SetConn(conn);   // inject shared MysqlConnection
panel.InitUI();        // build widgets           (some panels: InitXXX())
panel.InitData();      // initial data load
```

Panels are created **eagerly** in `AstriaFrame.InitUserMenu()` and added to a
`CardLayout` keyed `P1`…`P21`. Menu items only call `cardLayout.show(...)`.

---

## Repository layout

```
src/
├─ AstriaApplication.java      ← main entry (login → AstriaFrame)
├─ Astria_MainEntry.java       ← legacy/second entry (交易分析 reports only)
├─ QutationApplication.java    ← quotes-only entry (QuotationFrame)
├─ Report_*.java (7)           ← standalone report JFrame demos
├─ TimeSeriesPlotter.java      ← JFreeChart single-series line helper
├─ TimeSeriesDataLoader.java   ← legacy plot loader (default pkg)
├─ MultipleTimeSeriesChart.java, PlotWithMouseTracking.java, RightClickMenuExample.java
├─ Control/                    ← the real application: 24 panels + frame + login
│   ├─ AstriaFrame.java
│   ├─ LoginFrame.java
│   ├─ ...Panel.java (21)
│   └─ TimeSeriesPlotter / TimeSeriesDataLoader / LogisticsFlowPlotter
├─ utility/
│   ├─ ConfigManager.java      ← roles, schemas, credentials, user lists
│   ├─ ConfigManager0.java     ← legacy copy
│   ├─ ConfigManager_Market.java ← market-vol/corr DB config
│   ├─ MysqlConnection.java    ← JDBC wrapper + heartbeat thread
│   ├─ MysqlThread.java        ← unused stub
│   └─ ExcelExporter.java      ← JTable → TSV (".xls")
├─ CombineTest/                ← JTable cell-merging demo (not part of app)
└─ test/java/                  ← empty

docs/                          ← this documentation
lib/                           ← vendored jars (jfreechart, json, mysql, jcommon)
bin/, target/                  ← IDE / Maven build output
userconfig.txt                 ← saved login (username line 1, password line 2)
```

See each linked document for detail.
