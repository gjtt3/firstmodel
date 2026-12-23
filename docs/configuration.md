# Configuration

## 1. `utility.ConfigManager` (singleton)

`ConfigManager.GetConfigManager()` returns a lazily-created singleton. It holds
the DB credentials, the role→schema map, and the user parameter lists.

### Connection settings

```java
jdbcUrl   = "jdbc:mysql://140.207.239.100:3306/fsp_uat";
dbUserName = "root";
dbPassword = "Drkj@20261215";      // NOTE: hard-coded in source
```

### Roles

Declared once in a private table `ROLES_BY_USER_CODE` and derived into the
lookup maps:

```java
role("LM",        "绿盟",     "fsp_uat");
role("MM1",       "雨哲",     "fsp_uat2");
role("QT",        "清特",     "fsp_uat3");
role("CHJ",       "诚汇金",   "fsp_uat6");
role("NJ",        "南胶",     "fsp_nj");
role("QT_Option", "清特期权", "fsp_uat7");
role("SH01",      "山海一号", "fsp_sh01");
role("WUS01",     "骛实一号", "fsp_wus01");
role("WUS02",     "骛实二号", "fsp_wus02");
role("Test",      "测试账户一", "fsp_uat_model");
role("XM",        "测试账户二", "fsp_uat4");
role("XHH",       "新恒汇",   "fsp_xhh");
role("RX",        "仁信",     "fsp_sh");
```

Derived maps:

- `dbUserMap` — 显示名 → schema
- `bookingUserMap` — 显示名 → booking schema (same value as schema)
- `userValueMap` — 显示名 → userCode
- `roleValueMap` — userCode → role (`LM`→Prop, `MM1`→MarketMaker, `QT`→Prop, `QT_Option`→Prop)
- `bookingDirectionMap` — 买→buy, 卖→sell
- `bookingStrategyList` — `autosettle`, `settle`, `hedge`
- `"市场"` is a pseudo-account mapped to `QT`'s schema.

### User lists

`getUserList(userRole, marketFlag)`:

- `marketFlag == true` → `[市场]`
- `userRole == "ALL"` → all roles
- otherwise → the single role's display name (`LM_FINANCE` → 绿盟, `YZ` → 雨哲)
- **Caveat:** the `ROLES_BY_USER_CODE` map is keyed by **userCode** (`LM`), but
  `dbUserMap` is keyed by **display name** (`绿盟`). `InitUserCmb()` in the
  panels looks up `dbUserMap.get(DFUser)` where `DFUser` is the combo's
  selected item; when the list contains display names this matches, but when a
  list contains a code it will not — keep the distinction in mind.

### Fixed identifiers

| Getter | Value |
|---|---|
| `getQtAccRole()` | `QT_ACC` |
| `getLMFinanceRole()` | `LM_FINANCE` |
| `getQtAccDB()` | `fsp_uat2` |
| `getQtAccAccount()` | `MM1` |
| `getQtAccDataStrategy()` | `ACC` |
| `getPhysicalDB()` | `fsp_xhh` |
| `getPhysicalAccount()` | `雨哲现货` |
| `getOracleDB()` | `market_maker` |
| `getLMFinanceAccount()` | `18110166` |
| `str_userConfig` | `userconfig.txt` |

### Legacy / parallel config classes

| Class | Notes |
|---|---|
| `ConfigManager0` | Older copy; only 4 accounts (绿盟/雨哲/清特/清特期权) + 市场; hard-codes a different port-less JDBC URL and a different password. NOT the active class. |
| `ConfigManager_Market` | Separate config for the `markvolcorr` DB (60.210.41.164), users 绿盟/雨哲/清特. Used for market vol/corr lookups. |

Nothing in the app switches to `ConfigManager0`/`ConfigManager_Market` by
default; they appear to be residue from different deployment targets.

## 2. Login & `userconfig.txt`

- `LoginFrame` reads `userconfig.txt` (path = `ConfigManager.str_userConfig`,
  relative to the working directory) and pre-fills username/password.
- On successful login it overwrites `userconfig.txt` with the submitted
  username on line 1 and password on line 2.
- **Security note:** plaintext credentials on disk; the login SQL is
  string-concatenated (`"where user_name = '"+username+"' and user_pwd = '"+password+"'"`).

## 3. Database connection lifecycle (`utility.MysqlConnection`)

```
new MysqlConnection()
   ├─ reads ConfigManager credentials
   ├─ Init(): loads com.mysql.cj.jdbc.Driver
   └─ starts heartbeat thread (every 300 s: "show variables like '%version%'")
```

- `getConnection()` → returns the single static connection, reconnecting if
  closed.
- `Query(sql)` → new `Statement`, `executeQuery`; returns `null` on SQL error
  (handles error 1146 = table missing by returning `null`).
- `Update(sql)` → new `Statement`, `executeUpdate`.
- `ReleaseStatement()` → closes the most recent statement.
- `ReleaseConnection()` → closes the shared connection; called from
  `AstriaFrame`/`QuotationFrame` window-closing listeners.

## 4. Per-screen account selection

Most panels create a `userCmb` and call `InitUserCmb()`:

```java
List<String> userList = ConfigManager.GetConfigManager().getUserList(this.user_role, false);
for (String u : userList) userCmb.addItem(u);
dbSchema = ConfigManager.GetConfigManager().dbUserMap.get(selected);
userCmb.addItemListener(... dbSchema = dbUserMap.get(newSelection) ...);
```

This is how one binary serves multiple trading entities: the combo selects the
schema (`fsp_uat2` etc.) that every panel query interpolates.

## 5. `a` / other runtime files

| File | Purpose |
|---|---|
| `userconfig.txt` | last login (username, password), created/updated by `LoginFrame` |
| `bin/` | VS Code Java output directory (`.vscode/settings.json`) |
| `target/` | Maven build output |
| `lib/` | vendored runtime jars used by VS Code classpath |
| `manifest.txt` | `Main-Class`/`Class-Path` for a jar export (legacy) |
