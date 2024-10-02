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
    public List<String> userList;
    public ConfigManager() {
        jdbcUrl = "jdbc:mysql://114.55.94.104:3306/fsp_uat";
        dbUserName = "root";
        dbPassword = "Drkj@123456";

        dbUserMap = new HashMap<>();
        dbUserMap.put("绿盟", "fsp_uat");
        dbUserMap.put("雨哲", "fsp_uat2");
        dbUserMap.put("市场", "fsp_uat3");

        userList = new ArrayList<>();
        userList.add("绿盟");
        userList.add("雨哲");
        userList.add("市场");        
    }

    public static ConfigManager GetConfigManager(){
        if(configManager == null){
            configManager = new ConfigManager();
        }
        return configManager;
    }


}


