# Data Model

The client reads/writes MySQL tables across several schemas. There is **no
schema definition file in the repo** — the tables below were derived from the
SQL embedded in `src/`. Column lists are the ones the code actually references
(not exhaustive).

## 1. Schemas

| Schema | What it holds | Config source |
|---|---|---|
| `fsp_uat`, `fsp_uat2`, `fsp_uat3`, `fsp_uat6`, `fsp_uat7`, `fsp_nj`, `fsp_sh01`, `fsp_wus01`, `fsp_wus02`, `fsp_uat_model`, `fsp_uat4`, `fsp_xhh`, `fsp_sh` | **Per-role** trading/PNL/physical data (one schema per account) | `ConfigManager.dbUserMap` (user → schema) |
| `market_maker` | Reference/master data: quotes, accumulators, spot index definitions, accounts | Hard-coded `market_maker.*` in SQL |
| `ctp_data` | Exchange/market data: contracts, positions, futures prices | Hard-coded `ctp_data.*` in SQL |
| `investment_research` | `quantitative_scoring` (research scores) | Hard-coded |
| `fsp_uat` (shared) | `astria_users` (login), `holidays` (calendar) | `LoginFrame`, `PhysicalControl` |

`ConfigManager.getPhysicalDB()` and `getOracleDB()` return:

```java
Physical_DBStr = "fsp_xhh";
Oracle_DBStr   = "market_maker";
```

`ConfigManager.getQtAccDB()` → `"fsp_uat2"`.

## 2. Role → schema map (`ConfigManager`)

| userCode | 显示名 | schema |
|---|---|---|
| LM | 绿盟 | fsp_uat |
| MM1 | 雨哲 | fsp_uat2 |
| QT | 清特 | fsp_uat3 |
| CHJ | 诚汇金 | fsp_uat6 |
| NJ | 南胶 | fsp_nj |
| QT_Option | 清特期权 | fsp_uat7 |
| SH01 | 山海一号 | fsp_sh01 |
| WUS01 | 骛实一号 | fsp_wus01 |
| WUS02 | 骛实二号 | fsp_wus02 |
| Test | 测试账户一 | fsp_uat_model |
| XM | 测试账户二 | fsp_uat4 |
| XHH | 新恒汇 | fsp_xhh |
| RX | 仁信 | fsp_sh |

`ConfigManager.Physical_DBStr` is `fsp_xhh` but panels select the schema
dynamically from the `userCmb` selection via `dbUserMap`.

## 3. Tables

### 3.1 User / auth

| Table | Schema | Columns used | Read by |
|---|---|---|---|
| `astria_users` | fsp_uat | `user_name`, `user_pwd`, `user_role` | `LoginFrame.Login()` |

### 3.2 PNL / reporting (per-role schema)

| Table | Purpose | Columns seen in SQL |
|---|---|---|
| `pnltable` | main PNL snapshot | `pnltable` joins across many panels |
| `pnltable_sc` | scenario PNL | `SenarioPanel` |
| `pnltable2` | second PNL view | `DaliyPnlPanel2`, reports |
| `pnltable_live` | live position PNL | `LivePnlPanel`, `TimeSeriesDataLoader` |
| `daily` | daily PNL | `PnlPanel` etc. |
| `headline` | header/total rows | reports |
| `report1` | report summary | `ReportPanel` |
| `ranked_trades` | ranked trade list | `AnalysisPanel` |
| `cashflow_management` | cash-flow / balance-sheet rows | `Report_Cashflow`, reports |
| `tradesettlement` | settlement rows | PNL panels |
| `trade_future` , `trade_future2` | futures trades | booking / PNL |
| `trade_option` | option trades | `OptionAnalysisPanel` |
| `trade_accumulator` | accumulator trades | accumulator panels |
| `trade_spreadaccumulator` | spread-accumulator trades | `QTSACCPanel`, reports |

### 3.3 Physical / 现货

| Table | Purpose | Key columns |
|---|---|---|
| `trade_physicalswap` | swap trade header; `details` is JSON with `Legs.Leg1/Leg2` | `trade_id`, `client_id`, `trade_date`, `account`, `tradingaccount`, `strategy`, `asset`, `swapindex`, `quantity`, `start_date`, `end_date`, `type`, `details` |
| `swapsettlement` | daily settlement rows (chart source) | `trade_id`, `date`, `asset`, `contract`, `Terms`, `valueindex`, `priceindex`, `basis`, `future`, `settlement`, `cum_settlement`, `non_settle_amount`, `avg_settle_cost`, `cumpnl`, `unpricedamount`, `action_type`, `nomination_qty`, `update_time` |
| `trade_future_physical` | 点价 (pricing) rows linked to physical trades | `client_id`, `account`, `tradingaccount`, `trade_id`, `parent_id`, `date`, `strategy`, `instrument`, `indexname`, `price`, `quantity`, `fee` |
| `physicalschedule` | delivery calendar generated from a trade | `trade_id`, `date`, `market_index`, `strike`, `exc_volume`, `settlement`, `action` |
| `holidays` | business-day calendar (schema `fsp_uat`) | `HolidayDate` |

**`trade_physicalswap.details` JSON** (written by `PhysicalControl.submitForm`):

```json
{
  "account": "...", "counterparty": "...", "strategy": "采购",
  "asset": "...", "procedure": "生产", "stockcheckedin": "否",
  "pricefixed": "否", "quantity": "1000", "frequency": "多日",
  "withpricenomination": "false",
  "Legs": {
    "numoflegs": 2,
    "Leg1": { "assetname", "priceindex", "priceindextype", "fixedprice",
              "valueindex", "valueindextype", "valueadj", "direction",
              "tradedate", "startdate", "enddate", "calendar", "productionratio" },
    "Leg2": { ... }
  }
}
```

### 3.4 Quotes / market-maker (`market_maker`)

| Table | Purpose |
|---|---|
| `quote_accumulator` | accumulator quotes |
| `quote_spreadaccumulator` | spread-accumulator quotes |
| `quote_spreadoption2d` | 2-D spread option quotes |
| `setup_accumulator` | accumulator setups (insert target) |
| `setup_spreadaccumulator` | spread-accumulator setups |
| `setup_spreadoption2d` | spread option setups |
| `spotindex_definition` | spot index master: `asset`, `type`, `note` |
| `account_management` | account master: `AccountName`, `Address` |

### 3.5 Market data (`ctp_data`)

| Table | Purpose |
|---|---|
| `astria_contract` | contract master |
| `future_pos` | futures positions |
| `futures_price` | futures prices: `product`, `code`, `date` |

### 3.6 Research (`investment_research`)

| Table | Purpose |
|---|---|
| `quantitative_scoring` | quantitative research scores |

## 4. Schema access by screen

| Screen / panel | Main tables |
|---|---|
| `LoginFrame` | `fsp_uat.astria_users` |
| `PnlPanel` (P1) | `{schema}.pnltable`, `daily`, `tradesettlement` |
| `SenarioPanel` (P2) | `{schema}.pnltable_sc` |
| `DaliyPnlPanel` (P3) | `{schema}.pnltable`, `headline` |
| `DaliyPnlPanel2` (P3_2) | `{schema}.pnltable2` |
| `LivePnlPanel` (P4) | `{schema}.pnltable_live` |
| `ReportPanel` (P5) | `{schema}.report1`, `cashflow_management` |
| `AnalysisPanel` (P6) | `{schema}.ranked_trades`, `ctp_data.*`, `investment_research.quantitative_scoring` |
| `StrategyPanel` (P7) | `{schema}.pnltable*`, `trade_future` |
| `BookPanel` (P8) | `{schema}.trade_future`, `trade_option`, `tradesettlement` |
| `QuotationACCPanel` (P9) | `market_maker.quote_accumulator`, `setup_accumulator` |
| `MMPanel` (P10) | `market_maker.quote_spreadoption2d` |
| `QuotationSpreadACCPanel` (P11) | `market_maker.quote_spreadaccumulator` |
| `QTACCPanel` (P12) | `{schema}.trade_accumulator` |
| `QTSACCPanel` (P13) | `{schema}.trade_spreadaccumulator` |
| `OptionAnalysisPanel` (P14) | `{schema}.trade_option` |
| `ClientProxyPanel` (P15) | `{schema}.trade_option` / `trade_accumulator` |
| `AccountSummaryPanel` (P16) | `{schema}.pnltable*`, account masters |
| `QuoteRequestForm` / `_ACC` (P17/P18) | `market_maker.setup_*` (inserts) |
| `PhysicalControl` (P19) | `market_maker.spotindex_definition`, `account_management`, `ctp_data.futures_price`, `{schema}.trade_physicalswap`, `physicalschedule`, `fsp_uat.holidays` |
| `PhysicalTradePanel` (P20) | `{schema}.trade_physicalswap`, `swapsettlement`, `trade_future_physical` |
| `PhysicalInventoryPanel` (P21) | `{schema}.swapsettlement`, `trade_physicalswap` |

## 5. SQL conventions in the code

- **String-concatenated SQL** everywhere (`"... where trade_id = '" + id + "'"`).
  Only a few write paths use `PreparedStatement`.
- Schema is chosen by string format: `"... FROM " + dbSchema + ".table ..."`.
- Date formatting: `DATETIME` → `SimpleDateFormat("yyyy-MM-dd")`; `DOUBLE`/
  `DECIMAL` → `String.format("%.2f", ...)`; `DATE` values are `java.sql.Date`.
- `swapsettlement` queries join `trade_future_physical` with
  `strategy = '点价'` to compute `nominated_qty = unpricedamount + sum(quantity)`.
- Bill-day math in `PhysicalControl` uses `HOLIDAYS` loaded from
  `fsp_uat.holidays` + weekend skips (`spanBusinessDays`, `addBusinessDays`).
