# Code Note — Logistics Flow Charts (JFreeChart)

> A working note on how "logistics flow" is charted in this repo, what library is
> actually used, and how to extend it.

---

## 1. Library reality check

**Vaadin Charts is NOT used in this project.**

`pom.xml` declares JFreeChart only:

```xml
<dependency>
    <groupId>org.jfree</groupId>
    <artifactId>jfreechart</artifactId>
    <version>1.5.5</version>
</dependency>
<dependency>
    <groupId>org.jfree</groupId>
    <artifactId>jcommon</artifactId>
    <version>1.0.24</version>
</dependency>
```

This is a **Swing desktop app** (`JFrame` / `JPanel`), so Vaadin (a web
framework) would be a separate module, not a drop-in dependency.

A grep for `com.vaadin` across `src/` returns nothing.

### Existing chart code in the repo

| File | What it does |
|---|---|
| `src/TimeSeriesPlotter.java` | `ChartFactory.createTimeSeriesChart(...)` — single-series line |
| `src/MultipleTimeSeriesChart.java` | two `ChartPanel`s stacked in one frame |
| `src/PlotWithMouseTracking.java` | `XYLineChart` + `ChartMouseListener` |
| `src/Control/TimeSeriesDataLoader.java` | loads series from MySQL and calls `TimeSeriesPlotter` |
| `src/Control/LogisticsFlowPlotter.java` | **new** — logistics/settlement flow charts |

> Note: in `TimeSeriesDataLoader`, the "CapitalFlow" option means
> **capital flow = `dOI * Price`**, *not* physical logistics flow. Do not
> confuse the two.

---

## 2. The logistics domain model

"Logistics flow" here means the **现货 / physical swap** lifecycle:

```
采购 (purchase) → 库存 (inventory) → 生产 (production) → 销售 (sale)
```

Relevant tables (per-user schema, resolved from `ConfigManager.getPhysicalDB()`):

| Table | Used for |
|---|---|
| `trade_physicalswap` | the trade header; `details` JSON holds legs |
| `swapsettlement` | daily settlement rows — **chart data source** |
| `trade_future_physical` | 点价 (pricing) quantities |
| `physicalschedule` | delivery calendar |

### Chartable columns in `swapsettlement`

| column | 中文 | meaning |
|---|---|---|
| `date` | 结算日 | X axis |
| `settlement` | 当日交割吨数 | daily delivered qty (stacked bars) |
| `cum_settlement` | 累计交割吨数 | cumulative delivered |
| `non_settle_amount` | 未交割吨数 | not yet delivered |
| `unpricedamount` | 未定价数量 | not yet priced |
| `Terms` | 腿 | contains `Leg1` / `Leg2` → 原料 / 产品 |
| `trade_id`, `asset`, `contract` | | keys / grouping |

---

## 3. `Control.LogisticsFlowPlotter`

Location: `src/Control/LogisticsFlowPlotter.java`
Package: `Control` (same package as `PhysicalTradePanel`, so no import needed).

### API

```java
public static void plotSettlementFlow(String dbSchema, String tradeId, MysqlConnection conn)
public static void plotStageFlow(String dbSchema, String tradeId, MysqlConnection conn)
```

Both are `static`, take the schema + trade id + a shared `MysqlConnection`, and
open a disposable `JFrame` containing a `ChartPanel` (same pattern as
`TimeSeriesPlotter`).

### 3.1 `plotSettlementFlow` — inventory curve

Three `TimeSeries` on one `XYPlot`:

```
累计交割  (cum_settlement)
未交割    (non_settle_amount)
未定价    (unpricedamount)
```

SQL:

```sql
SELECT S.date, S.cum_settlement, S.non_settle_amount, S.unpricedamount
FROM {schema}.swapsettlement S
WHERE S.trade_id = ?
ORDER BY S.date ASC          -- 曲线图必须升序
```

Chart creation mirrors the rest of the repo:

```java
JFreeChart chart = ChartFactory.createTimeSeriesChart(
        "物流/交割流量 - " + tradeId,
        "日期", "数量(吨)",
        dataset, true, true, false);
XYPlot plot = (XYPlot) chart.getPlot();          // note the cast
plot.setRenderer(new XYLineAndShapeRenderer(true, false));
```

### 3.2 `plotStageFlow` — stacked bar by 物流环节

Sums daily `settlement` per leg and maps `Terms` to a stage:

```sql
SELECT S.date,
       CASE WHEN S.Terms LIKE '%Leg1' THEN '原料'
            WHEN S.Terms LIKE '%Leg2' THEN '产品'
            ELSE S.Terms END AS stage,
       SUM(S.settlement) AS qty
FROM {schema}.swapsettlement S
WHERE S.trade_id = ?
GROUP BY S.date, stage
ORDER BY S.date ASC
```

`DefaultCategoryDataset` → `ChartFactory.createStackedBarChart(...)` with a
`StackedBarRenderer` on the `CategoryPlot`.

---

## 4. Wiring into the UI

`Control.PhysicalTradePanel.createRightClickMenuTrade()` now appends two items
after a separator:

```java
JMenuItem flowCurveItem = new JMenuItem("物流流量图");
JMenuItem flowStageItem = new JMenuItem("物流环节堆叠图");
// ...
rightClickMenu.add(detailItem);
rightClickMenu.add(ExportItem);
rightClickMenu.addSeparator();
rightClickMenu.add(flowCurveItem);
rightClickMenu.add(flowStageItem);
```

Each handler reads the selected row's `trade_id` from `tableAccTrade`
(column 0) and calls the plotter:

```java
int row = tableAccTrade.getSelectedRow();
if (row < 0 || row >= tableAccTrade.getRowCount()) return;
String tradeId = (String) tableAccTrade.getValueAt(row, 0);
SwingUtilities.invokeLater(() ->
    LogisticsFlowPlotter.plotSettlementFlow(dbSchema, tradeId, conn));
```

`dbSchema` and `conn` are existing fields of `PhysicalTradePanel`
(`dbSchema` is set by `InitUserCmb()`).

### Usage

1. Open the physical-trade panel.
2. Right-click a trade row.
3. Choose **物流流量图** or **物流环节堆叠图**.

If the trade has no settlement rows, a dialog ("尚无交割记录") is shown instead
of an empty chart.

---

## 5. Gotchas / conventions

- **`swapsettlement` date ordering**: table queries in `PhysicalTradePanel` use
  `ORDER BY S.date DESC`; the chart queries deliberately use `ASC` so the line
  reads left→right in time.
- **Package placement**: the plotter is in `package Control` on purpose. A
  class in the default package cannot be imported from `Control`.
- **`ReleaseStatement()`**: called in a `finally` inside each SQL block, matching
  `PhysicalTradePanel`'s style.
- **Null handling**: `date` null → row skipped; `stage` null → `"未知"`.
- **`ChartFactory.createTimeSeriesChart` returns a `Plot`** — downcast to
  `XYPlot` (or `CategoryPlot` for the stacked bar).
- **`trade_id` is string-concatenated into SQL**, matching the rest of the
  file. If trade ids can ever come from untrusted input, convert these two
  queries to `PreparedStatement`.

---

## 6. Possible extensions

| Idea | How |
|---|---|
| 累计入库 vs 累计交割 curve | add `cum_settlement` and received-quantity series |
| 流量 by 品种 | `GROUP BY S.date, S.asset` instead of `Terms` |
| 生产 two-leg flow (原料→产品) | group by `Terms` and use `productionratio` |
| Supplier → plant → customer network | **not a JFreeChart job** — needs a Sankey/network renderer (e.g. JGraphX) or a web chart lib |
| Interactive tooltips | reuse `ChartMouseListener` pattern from `PlotWithMouseTracking.java` |
| Export chart image | `ChartUtilities.saveChartAsPNG(...)` |

---

## 7. Build

```bash
mvn -o compile     # uses JFreeChart 1.5.5 + Java 21
```

`target/classes/Control/LogisticsFlowPlotter.class` is produced on success.
