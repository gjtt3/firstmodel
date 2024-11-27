package utility;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigManager_Market {
    private static ConfigManager_Market configManager = null;

    public  String jdbcUrl;
    public  String dbUserName;
    public  String dbPassword;
    public  Map<String,String> dbUserMap;
    public List<String> userList;
    public ConfigManager_Market() {
        jdbcUrl = "jdbc:mysql://60.210.41.164/markvolcorr";
        dbUserName = "fsp";
        dbPassword = "qsqh@2024";

        dbUserMap = new HashMap<>();
        dbUserMap.put("绿盟", "fsp_uat");
        dbUserMap.put("雨哲", "fsp_uat2");
        dbUserMap.put("清特", "fsp_uat3");

        userList = new ArrayList<>();
        userList.add("绿盟");
        userList.add("雨哲");
        userList.add("清特");
    }

    public static ConfigManager_Market GetConfigManager(){
        if(configManager == null){
           configManager = new ConfigManager_Market();
        }
        return configManager;
    }


}


