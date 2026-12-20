package utility;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Central configuration for the Astria client.
 *
 * Every account is declared exactly once in {@link #ROLES_BY_USER_CODE}; the
 * per-role lookup maps and parameter lists are derived from that table, so
 * adding or changing an account is a one-line edit.
 */
public class ConfigManager {
    private static ConfigManager configManager = null;

    private static final String ALL = "ALL";
    private static final String MARKET = "市场";

    /** One account role: its code, display name and database schema. */
    public static final class Role {
        public final String userCode;      // e.g. "LM"
        public final String userValue;     // e.g. "绿盟"
        public final String schema;        // e.g. "fsp_uat"
        public final String bookingSchema; // schema used by 交易簿记

        private Role(String userCode, String userValue, String schema) {
            this.userCode = userCode;
            this.userValue = userValue;
            this.schema = schema;
            this.bookingSchema = schema;
        }
    }

    private static final Map<String, Role> ROLES_BY_USER_CODE = new LinkedHashMap<>();

    private static void role(String userCode, String userValue, String schema) {
        ROLES_BY_USER_CODE.put(userCode, new Role(userCode, userValue, schema));
    }

    static {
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
    }

    public String jdbcUrl;
    public String dbUserName;
    public String dbPassword;

    public Map<String,String> dbUserMap;
    public Map<String,String> bookingUserMap;
    public Map<String,String> bookingDirectionMap;
    public Map<String,String> userValueMap;
    public Map<String,String> roleValueMap;

    // Parameter lists. Derived from ROLES_BY_USER_CODE; kept public for
    // backwards compatibility with existing callers.
    public List<String> userParamList_ALL;
    public List<String> bookingUserParamList_ALL;
    public List<String> userParamList_LM;
    public List<String> bookingUserParamList_LM;
    public List<String> userParamList_YZ;
    public List<String> bookingUserParamList_YZ;
    public List<String> userParamList_XM;
    public List<String> bookingUserParamList_XM;
    public List<String> userParamList_Test;
    public List<String> bookingUserParamList_Test;
    public List<String> userParamList_XHH;
    public List<String> bookingUserParamList_XHH;
    public List<String> userParamList_QT;
    public List<String> bookingUserParamList_QT;
    public List<String> userParamList_CHJ;
    public List<String> bookingUserParamList_CHJ;
    public List<String> userParamList_NJ;
    public List<String> bookingUserParamList_NJ;
    public List<String> userParamList_SH01;
    public List<String> bookingUserParamList_SH01;
    public List<String> userParamList_WUS01;
    public List<String> bookingUserParamList_WUS01;
    public List<String> userParamList_WUS02;
    public List<String> bookingUserParamList_WUS02;
    public List<String> userParamList_QTOption;
    public List<String> bookingUserParamList_QTOption;
    public List<String> userParamList_RX;
    public List<String> bookingUserParamList_RX;
    public List<String> userParamList_Market;

    public List<String> bookingDirectionList;
    public List<String> bookingStrategyList;

    public String QTACC_roleStr;
    public String QTACC_DBStr;
    public String Physical_DBStr;
    public String Oracle_DBStr;

    public String QTACC_DataAccount;
    public String Physical_Account;
    public String QTACC_DataStrategy;
    public String str_userConfig;
    public String LMFinance_roleStr;
    public String LMFinance_DataAccount;

    public ConfigManager() {
        jdbcUrl = "jdbc:mysql://140.207.239.100:3306/fsp_uat";
        dbUserName = "root";
        dbPassword = "Drkj@20261215";

        // Per-role lookup maps, derived from the role table.
        dbUserMap = new HashMap<>();
        bookingUserMap = new HashMap<>();
        userValueMap = new HashMap<>();
        for (Role r : ROLES_BY_USER_CODE.values()) {
            dbUserMap.put(r.userValue, r.schema);
            bookingUserMap.put(r.userValue, r.bookingSchema);
            userValueMap.put(r.userValue, r.userCode);
        }
        // "市场" is the pseudo-account shown on the market/analysis pages.
        dbUserMap.put(MARKET, ROLES_BY_USER_CODE.get("QT").schema);

        roleValueMap = new HashMap<>();
        roleValueMap.put("LM", "Prop");
        roleValueMap.put("MM1", "MarketMaker");
        roleValueMap.put("QT", "Prop");
        roleValueMap.put("QT_Option", "Prop");

        bookingDirectionMap = new HashMap<>();
        bookingDirectionMap.put("买", "buy");
        bookingDirectionMap.put("卖", "sell");

        bookingDirectionList = new ArrayList<>();
        bookingDirectionList.add("买");
        bookingDirectionList.add("卖");

        bookingStrategyList = new ArrayList<>();
        bookingStrategyList.add("autosettle");
        bookingStrategyList.add("settle");
        bookingStrategyList.add("hedge");

        // Per-role parameter lists, derived from the role table.
        userParamList_ALL = paramListOfAllRoles();
        bookingUserParamList_ALL = paramListOfAllRoles();

        userParamList_LM         = paramList("LM");         bookingUserParamList_LM         = paramList("LM");
        userParamList_YZ         = paramList("MM1");        bookingUserParamList_YZ         = paramList("MM1");
        userParamList_XM         = paramList("XM");         bookingUserParamList_XM         = paramList("XM");
        userParamList_Test       = paramList("Test");       bookingUserParamList_Test       = paramList("Test");
        userParamList_XHH        = paramList("XHH");        bookingUserParamList_XHH        = paramList("XHH");
        userParamList_QT         = paramList("QT");         bookingUserParamList_QT         = paramList("QT");
        userParamList_CHJ        = paramList("CHJ");        bookingUserParamList_CHJ        = paramList("CHJ");
        userParamList_NJ         = paramList("NJ");         bookingUserParamList_NJ         = paramList("NJ");
        userParamList_SH01       = paramList("SH01");       bookingUserParamList_SH01       = paramList("SH01");
        userParamList_WUS01      = paramList("WUS01");      bookingUserParamList_WUS01      = paramList("WUS01");
        userParamList_WUS02      = paramList("WUS02");      bookingUserParamList_WUS02      = paramList("WUS02");
        userParamList_QTOption   = paramList("QT_Option");  bookingUserParamList_QTOption   = paramList("QT_Option");
        userParamList_RX         = paramList("RX");         bookingUserParamList_RX         = paramList("RX");

        userParamList_Market = new ArrayList<>();
        userParamList_Market.add(MARKET);

        str_userConfig = "userconfig.txt";

        QTACC_roleStr = "QT_ACC";
        QTACC_DBStr = "fsp_uat2";
        QTACC_DataAccount = "MM1";
        QTACC_DataStrategy = "ACC";
        Oracle_DBStr = "market_maker";
        Physical_DBStr = "fsp_xhh";
        Physical_Account = "雨哲现货";

        LMFinance_roleStr = "LM_FINANCE";
        LMFinance_DataAccount = "18110166";
    }

    private static List<String> paramList(String userCode) {
        List<String> list = new ArrayList<>();
        Role r = ROLES_BY_USER_CODE.get(userCode);
        if (r != null)
            list.add(r.userValue);
        return list;
    }

    private static List<String> paramListOfAllRoles() {
        List<String> list = new ArrayList<>();
        for (Role r : ROLES_BY_USER_CODE.values())
            list.add(r.userValue);
        return list;
    }

    public static ConfigManager GetConfigManager(){
        if(configManager == null){
            configManager = new ConfigManager();
        }
        return configManager;
    }

    public List<String> getUserList(String userRole,Boolean marketFlag){
        if(Boolean.TRUE.equals(marketFlag))
            return userParamList_Market;
        return paramListFor(userRole, false);
    }

    public List<String> getBookUserList(String userRole){
        return paramListFor(userRole, true);
    }

    /**
     * Resolves a role code to its parameter list.
     * "ALL" is a pseudo-role; "LM_FINANCE" resolves to the LM list.
     */
    private List<String> paramListFor(String userRole, boolean booking){
        if(userRole == null)
            return new ArrayList<>();
        if(userRole.equalsIgnoreCase(ALL))
            return booking ? bookingUserParamList_ALL : userParamList_ALL;

        String code = userRole.toUpperCase();
        if(code.equals("LM_FINANCE"))
            code = "LM";
        else if(code.equals("YZ"))
            code = "MM1";   // legacy spelling of the 雨哲 role code

        List<String> list = selectParamList(code, booking);
        return list != null ? list : new ArrayList<>();
    }

    private List<String> selectParamList(String code, boolean booking){
        switch(code){
            case "LM":        return booking ? bookingUserParamList_LM       : userParamList_LM;
            case "MM1":       return booking ? bookingUserParamList_YZ       : userParamList_YZ;
            case "XM":        return booking ? bookingUserParamList_XM       : userParamList_XM;
            case "QT":        return booking ? bookingUserParamList_QT       : userParamList_QT;
            case "CHJ":       return booking ? bookingUserParamList_CHJ      : userParamList_CHJ;
            case "NJ":        return booking ? bookingUserParamList_NJ       : userParamList_NJ;
            case "SH01":      return booking ? bookingUserParamList_SH01     : userParamList_SH01;
            case "WUS01":     return booking ? bookingUserParamList_WUS01    : userParamList_WUS01;
            case "WUS02":     return booking ? bookingUserParamList_WUS02    : userParamList_WUS02;
            case "XHH":       return booking ? bookingUserParamList_XHH      : userParamList_XHH;
            case "RX":        return booking ? bookingUserParamList_RX       : userParamList_RX;
            case "TEST":      return booking ? bookingUserParamList_Test     : userParamList_Test;
            case "QT_OPTION": return booking ? bookingUserParamList_QTOption : userParamList_QTOption;
            default:          return null;
        }
    }

    public String getQtAccRole(){
        return QTACC_roleStr;
    }

    public String getLMFinanceRole(){
        return LMFinance_roleStr;
    }

    public String getQtAccDB(){
        return QTACC_DBStr;
    }

    public String getPhysicalDB(){
        return Physical_DBStr;
    }

    public String getOracleDB(){
        return Oracle_DBStr;
    }

    public String getQtAccAccount(){return QTACC_DataAccount;}

    public String getPhysicalAccount(){return Physical_Account;}

    public String getLMFinanceAccount(){return LMFinance_DataAccount;}

    public String getQtAccDataStrategy(){return QTACC_DataStrategy;}
}
