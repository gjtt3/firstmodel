import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class TimeSeriesDataLoader {
    public static void main(String[] args) {
        TimeSeriesDataLoader TDL = new TimeSeriesDataLoader();
//        TDL.plot();
    };

    public void plot(String TradeID,String ShowItem) {
        //System.out.println("Hello from ClassB!");
        //Database connection details
        String jdbcUrl  = "jdbc:mysql://140.207.239.100:3306/fsp_uat"; // Replace with your database URL
        String username = "root"; // Replace with your database username
        String password = "Drkj@123456"; // Replace with your database password
    
        Connection connection= null;
        ResultSet resultSet  = null;
        PreparedStatement statement= null;

        List<Timestamp> timestamps = new ArrayList<>();
        List<Double> values = new ArrayList<>();

        try {
            // Establish a database connection
            connection = DriverManager.getConnection(jdbcUrl, username, password);

            // Query to select time series data
            String sql = "SELECT trade_date,"+ShowItem 
                      + " FROM pnltable where trade_id='"+TradeID+"' ORDER BY trade_date";
            statement = connection.prepareStatement(sql);

            // Execute the query and get the result set
            resultSet = statement.executeQuery();

            while (resultSet.next()) {
                // Extract timestamp and value from the result set
                Timestamp timestamp = resultSet.getTimestamp("trade_date");
                double value = resultSet.getDouble(ShowItem);

                // Store the data in lists
                timestamps.add(timestamp);
                values.add(value);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            // Close resources
            try {
                if (resultSet != null) resultSet.close();
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // Now you have the data, you can proceed to plot it
        TimeSeriesPlotter.plotTimeSeries(timestamps, values, TradeID,ShowItem);
    }

    public void plot2(String TradeID,String ShowItem,String SC_Label) {
        //System.out.println("Hello from ClassB!");
        //Database connection details
        String jdbcUrl  = "jdbc:mysql://140.207.239.100:3306/fsp_uat"; // Replace with your database URL
        String username = "root"; // Replace with your database username
        String password = "Drkj@123456"; // Replace with your database password
    
        Connection connection= null;
        ResultSet resultSet  = null;
        PreparedStatement statement= null;

        List<Timestamp> timestamps = new ArrayList<>();
        List<Double> values = new ArrayList<>();

        try {
            // Establish a database connection
            connection = DriverManager.getConnection(jdbcUrl, username, password);

            // Query to select time series data
            String sql = "SELECT trade_date,"+ShowItem 
                      + " FROM pnltable_sc where trade_id='"+TradeID
                      +"' and sc_label='"+SC_Label+"' ORDER BY trade_date";
            statement = connection.prepareStatement(sql);

            // Execute the query and get the result set
            resultSet = statement.executeQuery();

            while (resultSet.next()) {
                // Extract timestamp and value from the result set
                Timestamp timestamp = resultSet.getTimestamp("trade_date");
                double value = resultSet.getDouble(ShowItem);

                // Store the data in lists
                timestamps.add(timestamp);
                values.add(value);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            // Close resources
            try {
                if (resultSet != null) resultSet.close();
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // Now you have the data, you can proceed to plot it
        TimeSeriesPlotter.plotTimeSeries(timestamps, values, TradeID,ShowItem);
    }    

}

