package utility;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MysqlConnection {
    private static String jdbcUrl;
    private static String dbUsername;
    private static String dbPassword;
    private static Connection dbConn;
    private Statement dbStatement;

    public MysqlConnection(int Mode) {
        if (Mode== 1 ){
            jdbcUrl = ConfigManager.GetConfigManager().jdbcUrl;
            dbUsername = ConfigManager.GetConfigManager().dbUserName;
            dbPassword = ConfigManager.GetConfigManager().dbPassword;
            Init();}
        else{
            jdbcUrl    = ConfigManager_Market.GetConfigManager().jdbcUrl;
            dbUsername = ConfigManager_Market.GetConfigManager().dbUserName;
            dbPassword = ConfigManager_Market.GetConfigManager().dbPassword;
            Init();

        }
    }

    public static Connection getConnection() {
        try{
            if (dbConn == null || dbConn.isClosed()) {
                dbConn = DriverManager.getConnection(jdbcUrl, dbUsername, dbPassword);
            }
        }catch(SQLException e){
            System.out.println(e.getMessage());
            return null;
        }
        return dbConn;
    }

    private boolean Init(){
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
            return false;
        }

        Thread thread = new Thread(() -> {
            try{
                while(true){
                    String querySql = "show variables like '%version%'";
                    Query(querySql);
                    System.out.println("Database connection HeartBeat!");
                    Thread.currentThread().sleep(300000);
                }

            }catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        thread.start();
        return true;
    }

    public ResultSet Query(String querySql) {
        try{
            this.dbStatement = getConnection().createStatement();
            ResultSet resultSet = this.dbStatement.executeQuery(querySql);
            return resultSet;
        }catch (SQLException e){
            System.out.println(e.getMessage());
            if (e.getErrorCode() == 1146) //表不存在
                return null;
            getConnection();
            System.out.println("Database Reconnect!");
            return null;
        }
    }

    public boolean Update(String updateSql){
        try{
            this.dbStatement = getConnection().createStatement();
            this.dbStatement.executeUpdate(updateSql);
            return true;
        }catch (SQLException e){
            System.out.println(e.getMessage());
            dbConn = null;
            getConnection();
            return Update(updateSql);
        }
    }

    public boolean ReleaseStatement(){
        try{
            this.dbStatement.close();
            return true;
        }catch (SQLException e){
            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean ReleaseConnection(){
        try{
            this.dbConn.close();
            return true;
        }catch (SQLException e){
            System.out.println(e.getMessage());
            return false;
        }
    }
}
