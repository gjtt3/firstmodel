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

    public MysqlConnection() {
        jdbcUrl = ConfigManager.jdbcUrl;
        dbUsername = ConfigManager.dbUserName;
        dbPassword = ConfigManager.dbPassword;
        Init();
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

//        try{
//            this.dbConn = DriverManager.getConnection(this.jdbcUrl, this.dbUsername, this.dbPassword);
//        }catch(SQLException e) {
//            System.out.println(e.getMessage());
//            return false;
//        }
        return true;
    }

    public ResultSet Query(String querySql) {
        try{

            this.dbStatement = getConnection().createStatement();
            ResultSet resultSet = this.dbStatement.executeQuery(querySql);
            return resultSet;
        }catch (SQLException e){
            System.out.println(e.getMessage());
            dbConn = null;
            getConnection();
            return Query(querySql);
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
