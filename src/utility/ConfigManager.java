package utility;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigManager {
    private static ConfigManager configManager = null;

    public  String jdbcUrl;
    public  String dbUserName;
    public  String dbPassword;
    public  Map<String,String> dbUserMap;
    public  Map<String,String> bookingUserMap;
    public  Map<String,String> bookingDirectionMap;
    public Map<String,String>  userValueMap;
    public Map<String,String>  roleValueMap;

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
        dbPassword = "Drkj@123456";

        dbUserMap = new HashMap<>();
        dbUserMap.put("绿盟", "fsp_uat");
        dbUserMap.put("雨哲", "fsp_uat2");
        dbUserMap.put("清特", "fsp_uat3");
        dbUserMap.put("市场", "fsp_uat3");
        dbUserMap.put("诚汇金", "fsp_uat6");
        dbUserMap.put("南胶", "fsp_nj");
        dbUserMap.put("清特期权", "fsp_uat7");
        dbUserMap.put("山海一号", "fsp_sh01");
        dbUserMap.put("骛实一号", "fsp_wus01");
        dbUserMap.put("骛实二号", "fsp_wus02");
        dbUserMap.put("测试账户一", "fsp_uat_model");
        dbUserMap.put("测试账户二", "fsp_uat4");
        dbUserMap.put("新恒汇", "fsp_xhh");
        dbUserMap.put("仁信", "fsp_sh");        
        
        bookingUserMap= new HashMap<>();
        bookingUserMap.put("绿盟", "fsp_uat");
        bookingUserMap.put("雨哲", "fsp_uat2");
        bookingUserMap.put("清特", "fsp_uat3");
        bookingUserMap.put("诚汇金", "fsp_uat6");
        bookingUserMap.put("南胶", "fsp_nj");
        bookingUserMap.put("清特期权", "fsp_uat7");        
        bookingUserMap.put("山海一号", "fsp_sh01");
        bookingUserMap.put("骛实一号", "fsp_wus01");
        bookingUserMap.put("骛实二号", "fsp_wus02");
        bookingUserMap.put("测试账户一", "fsp_uat_model");        
        bookingUserMap.put("测试账户二", "fsp_uat4");
        bookingUserMap.put("新恒汇", "fsp_xhh");
        bookingUserMap.put("仁信", "fsp_sh");


        bookingDirectionMap= new HashMap<>();
        bookingDirectionMap.put("买", "buy");
        bookingDirectionMap.put("卖", "sell");

        userValueMap= new HashMap<>();
        userValueMap.put("绿盟", "LM");
        userValueMap.put("雨哲", "MM1");
        userValueMap.put("清特", "QT");
        userValueMap.put("诚汇金", "CHJ");
        userValueMap.put("南胶", "NJ");        
        userValueMap.put("清特期权", "QT_Option");
        userValueMap.put("山海一号", "SH01");
        userValueMap.put("骛实一号", "WUS01");
        userValueMap.put("骛实二号", "WUS02");
        userValueMap.put("测试账户一", "Test");   
        userValueMap.put("测试账户二", "XM");   
        userValueMap.put("新恒汇", "XHH");  
        userValueMap.put("仁信", "RX");                

        roleValueMap= new HashMap<>();
        roleValueMap.put("LM","Prop");
        roleValueMap.put("MM1","MarketMaker");
        roleValueMap.put("QT","Prop");
        roleValueMap.put("QT_Option","Prop");        

        bookingDirectionList = new ArrayList<>();
        bookingDirectionList.add("买");
        bookingDirectionList.add("卖");

        bookingStrategyList = new ArrayList<>();
        bookingStrategyList.add("autosettle");
        bookingStrategyList.add("settle");
        bookingStrategyList.add("hedge");

        userParamList_ALL =  new ArrayList<>();
        userParamList_ALL.add("绿盟");
        userParamList_ALL.add("雨哲");
        userParamList_ALL.add("清特");
        userParamList_ALL.add("诚汇金");
        userParamList_ALL.add("南胶");
        userParamList_ALL.add("清特期权");
        userParamList_ALL.add("山海一号");
        userParamList_ALL.add("骛实一号");
        userParamList_ALL.add("骛实二号");
        userParamList_ALL.add("测试账户一");
        userParamList_ALL.add("测试账户二");
        userParamList_ALL.add("新恒汇");
        userParamList_ALL.add("仁信");

        bookingUserParamList_ALL= new ArrayList<>();
        bookingUserParamList_ALL.add("绿盟");
        bookingUserParamList_ALL.add("雨哲");
        bookingUserParamList_ALL.add("清特");
        bookingUserParamList_ALL.add("诚汇金");
        bookingUserParamList_ALL.add("南胶");
        bookingUserParamList_ALL.add("清特期权");        
        bookingUserParamList_ALL.add("山海一号");
        bookingUserParamList_ALL.add("骛实一号");
        bookingUserParamList_ALL.add("骛实二号");
        bookingUserParamList_ALL.add("测试账户一");
        bookingUserParamList_ALL.add("测试账户二");
        bookingUserParamList_ALL.add("新恒汇");
        bookingUserParamList_ALL.add("仁信");

        userParamList_LM =  new ArrayList<>();
        userParamList_LM.add("绿盟");

        bookingUserParamList_LM= new ArrayList<>();
        bookingUserParamList_LM.add("绿盟");

        userParamList_YZ =  new ArrayList<>();
        userParamList_YZ.add("雨哲");

        bookingUserParamList_YZ= new ArrayList<>();
        bookingUserParamList_YZ.add("雨哲");

        userParamList_XM =  new ArrayList<>();
        userParamList_XM.add("测试账户二");

        bookingUserParamList_XM= new ArrayList<>();
        bookingUserParamList_XM.add("测试账户二");

        userParamList_Test =  new ArrayList<>();
        userParamList_Test.add("测试账户一");

        bookingUserParamList_Test= new ArrayList<>();
        bookingUserParamList_Test.add("测试账户一");

        userParamList_QT =  new ArrayList<>();
        userParamList_QT.add("清特");

        bookingUserParamList_QT= new ArrayList<>();
        bookingUserParamList_QT.add("清特");

        userParamList_CHJ =  new ArrayList<>();
        userParamList_CHJ.add("诚汇金");

        bookingUserParamList_CHJ= new ArrayList<>();
        bookingUserParamList_CHJ.add("诚汇金");        

        userParamList_NJ =  new ArrayList<>();
        userParamList_NJ.add("南胶");

        bookingUserParamList_NJ= new ArrayList<>();
        bookingUserParamList_NJ.add("南胶");        
      
        userParamList_QTOption =  new ArrayList<>();
        userParamList_QTOption.add("清特期权");

        bookingUserParamList_QTOption= new ArrayList<>();
        bookingUserParamList_QTOption.add("清特期权");

        userParamList_SH01 =  new ArrayList<>();
        userParamList_SH01.add("山海一号");

        bookingUserParamList_SH01= new ArrayList<>();
        bookingUserParamList_SH01.add("山海一号");             

        userParamList_WUS01 =  new ArrayList<>();
        userParamList_WUS01.add("骛实一号");

        bookingUserParamList_WUS01= new ArrayList<>();
        bookingUserParamList_WUS01.add("骛实一号");             

        userParamList_WUS02 =  new ArrayList<>();
        userParamList_WUS02.add("骛实二号");

        bookingUserParamList_WUS02= new ArrayList<>();
        bookingUserParamList_WUS02.add("骛实二号");             

        userParamList_XHH =  new ArrayList<>();
        userParamList_XHH.add("新恒汇");

        bookingUserParamList_XHH= new ArrayList<>();
        bookingUserParamList_XHH.add("新恒汇");             

        userParamList_XHH =  new ArrayList<>();
        userParamList_XHH.add("仁信");

        bookingUserParamList_XHH= new ArrayList<>();
        bookingUserParamList_XHH.add("仁信");          
        
        userParamList_Market= new ArrayList<>();
        userParamList_Market.add("市场");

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

    public static ConfigManager GetConfigManager(){
        if(configManager == null){
            configManager = new ConfigManager();
        }
        return configManager;
    }

    public List<String> getUserList(String userRole,Boolean marketFlag){
        if(marketFlag)
            return userParamList_Market;

        if(userRole.equalsIgnoreCase("ALL"))
            return userParamList_ALL;
        else if(userRole.equalsIgnoreCase("LM"))
            return userParamList_LM;
        else if(userRole.equalsIgnoreCase("YZ"))
            return userParamList_YZ;
        else if(userRole.equalsIgnoreCase("XM"))
            return userParamList_XM;
        else if(userRole.equalsIgnoreCase("QT"))
            return userParamList_QT;
        else if(userRole.equalsIgnoreCase("CHJ"))
            return userParamList_CHJ;
        else if(userRole.equalsIgnoreCase("NJ"))
            return userParamList_NJ;
        else if(userRole.equalsIgnoreCase("XM"))
            return userParamList_XM;
        else if(userRole.equalsIgnoreCase("XHH"))
            return userParamList_XHH;
        else if(userRole.equalsIgnoreCase("Test"))
            return userParamList_Test;
        else if(userRole.equalsIgnoreCase("RX"))
            return userParamList_Test;


        else if(userRole.equalsIgnoreCase("QT_Option"))
            return userParamList_QTOption;

        else if(userRole.equalsIgnoreCase("LM_FINANCE"))
            return userParamList_LM;
        else
            return new ArrayList<>();
    }

    public List<String> getBookUserList(String userRole){
        if(userRole.equalsIgnoreCase("ALL"))
            return bookingUserParamList_ALL;
        else if(userRole.equalsIgnoreCase("LM"))
            return bookingUserParamList_LM;
        else if(userRole.equalsIgnoreCase("YZ"))
            return bookingUserParamList_YZ;
        else if(userRole.equalsIgnoreCase("QT"))
            return bookingUserParamList_QT;
        else if(userRole.equalsIgnoreCase("CHJ"))
            return bookingUserParamList_CHJ;

        else
            return new ArrayList<>();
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


