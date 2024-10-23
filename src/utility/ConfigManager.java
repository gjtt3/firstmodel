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
    public List<String> userList;
    public List<String> bookingUserList;
    public List<String> bookingDirectionList;
    public List<String> bookingStrategyList;
    public ConfigManager() {
        jdbcUrl = "jdbc:mysql://114.55.94.104:3306/fsp_uat";
        dbUserName = "root";
        dbPassword = "Drkj@123456";

        dbUserMap = new HashMap<>();
        dbUserMap.put("绿盟", "fsp_uat");
        dbUserMap.put("雨哲", "fsp_uat2");
        dbUserMap.put("市场", "fsp_uat3");

        bookingUserMap= new HashMap<>();
        bookingUserMap.put("绿盟", "fsp_uat");
        bookingUserMap.put("雨哲", "fsp_uat2");

        bookingDirectionMap= new HashMap<>();
        bookingDirectionMap.put("买", "buy");
        bookingDirectionMap.put("卖", "sell");

        userValueMap= new HashMap<>();
        userValueMap.put("绿盟", "LM");
        userValueMap.put("雨哲", "YZ");

        userList = new ArrayList<>();
        userList.add("绿盟");
        userList.add("雨哲");
        userList.add("市场");

        bookingUserList= new ArrayList<>();
        bookingUserList.add("绿盟");
        bookingUserList.add("雨哲");

        bookingDirectionList = new ArrayList<>();
        bookingDirectionList.add("买");
        bookingDirectionList.add("卖");

        bookingStrategyList = new ArrayList<>();
        bookingStrategyList.add("autosettle");
        bookingStrategyList.add("settle");
        bookingStrategyList.add("hedge");
    }

    public static ConfigManager GetConfigManager(){
        if(configManager == null){
            configManager = new ConfigManager();
        }
        return configManager;
    }
}


