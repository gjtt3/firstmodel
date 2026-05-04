package Control;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import utility.MysqlConnection;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class TimeSeriesDataLoader {
    public void plot(String Schema,String Account,String TradeID, String ShowItem, MysqlConnection conn) {
        List<Timestamp> timestamps = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        // Query to select time series data
        String query = "SELECT trade_date,"+ShowItem
                + " FROM "+ Schema +".pnltable where trade_id='"+TradeID+"' and account = '"+ Account +"' ORDER BY trade_date";
        System.out.println(query);
        ResultSet resultSet = conn.Query(query);
        if (resultSet == null)
            return;
        try {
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
        }finally {
            conn.ReleaseStatement();
        }
        // Now you have the data, you can proceed to plot it
        TimeSeriesPlotter.plotTimeSeries(timestamps, values, TradeID, ShowItem);
    }

    public void plotSC(String Schema,String TradeID,String ShowItem,String SC_Label,MysqlConnection conn) {
        List<Timestamp> timestamps = new ArrayList<>();
        List<Double> values = new ArrayList<>();

        String query = "SELECT trade_date,"+ShowItem
                + " FROM "+ Schema +".pnltable_sc where trade_id='"+TradeID
                +"' and sc_label='"+SC_Label+"' ORDER BY trade_date";

        System.out.println(query);
        ResultSet resultSet = conn.Query(query);
        if (resultSet == null)
            return;
        try {
            while (resultSet.next()) {
                Timestamp timestamp = resultSet.getTimestamp("trade_date");
                double value = resultSet.getDouble(ShowItem);
                timestamps.add(timestamp);
                values.add(value);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }finally {
            conn.ReleaseStatement();
        }
        TimeSeriesPlotter.plotTimeSeries(timestamps, values, TradeID, ShowItem);
    }

    public void plotProductScore(String product, String ShowItem, MysqlConnection conn) {
        List<Timestamp> timestamps = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        // Query to select time series data
        String query = "SELECT qsdate as date,score FROM investment_research.quantitative_scoring where futurecode = '" + product + "' and qsdate>'2024-01-01'";
        System.out.println(query);
        ResultSet resultSet = conn.Query(query);
        if (resultSet == null)
            return;
        try {
            while (resultSet.next()) {
                // Extract timestamp and value from the result set
                Timestamp timestamp = resultSet.getTimestamp("date");
                double value = resultSet.getDouble(ShowItem);
                // Store the data in lists
                timestamps.add(timestamp);
                values.add(value);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }finally {
            conn.ReleaseStatement();
        }
        // Now you have the data, you can proceed to plot it
        TimeSeriesPlotter.plotTimeSeries(timestamps, values, product, ShowItem);
    }

    public void plotStrategyPNL(String Strategy, String ShowItem, MysqlConnection conn) {
        List<Timestamp> timestamps = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        // Query to select time series data
        String query = "SELECT trade_date as date,sum(cumpnl) as pnl FROM fsp_uat2.report1 where strategy = '"
             + Strategy + "' and trade_date>'2025-01-01' and account ='75300296' group by trade_date";

        System.out.println(query);
        ResultSet resultSet = conn.Query(query);
        if (resultSet == null)
            return;
        try {
            while (resultSet.next()) {
                // Extract timestamp and value from the result set
                Timestamp timestamp = resultSet.getTimestamp("date");
                double value = resultSet.getDouble(ShowItem);
                // Store the data in lists
                timestamps.add(timestamp);
                values.add(value);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }finally {
            conn.ReleaseStatement();
        }
        // Now you have the data, you can proceed to plot it
        TimeSeriesPlotter.plotTimeSeries(timestamps, values, Strategy, ShowItem);
    }

    public void plotStrategyPNL2(String Account, String Strategy, String ShowItem, MysqlConnection conn) {
        List<Timestamp> timestamps = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        // Query to select time series data
        //String query = "SELECT trade_date as date,sum(cumpnl) as pnl FROM fsp_uat2.report1 where strategy = '"
        //     + Strategy + "' and trade_date>'2025-01-01' and account ='75300296' group by trade_date";

        String query = "WITH all_dates AS ("
                +" SELECT DISTINCT trade_date AS report_date"
                +" FROM fsp_nj.pnltable2)"
            +" SELECT"
                +" d.report_date,"
                +" pos.account,"
                +" pos.strategy,"
                +" SUM(COALESCE("
                    +" (SELECT cumpnl"
                    +"  FROM fsp_uat6.pnltable2 p"
                    +"  WHERE p.account = pos.account"
                    +"    AND p.strategy = pos.strategy"
                    +"    AND p.trade_date <= d.report_date"
                    +"    AND p.reportstatus = 'expired'"
                    +"  ORDER BY p.trade_date DESC"
                    +"  LIMIT 1),"
                    +" 0"
                +" )) AS cumpnl"
            +" FROM all_dates d"
            +" CROSS JOIN (SELECT DISTINCT account,strategy FROM fsp_uat6.pnltable2) pos"
            +" GROUP BY d.report_date, pos.account,pos.strategy"
            +" ORDER BY d.report_date, pos.account,pos.strategy";


        System.out.println(query);
        ResultSet resultSet = conn.Query(query);
        if (resultSet == null)
            return;
        try {
            while (resultSet.next()) {
                // Extract timestamp and value from the result set
                Timestamp timestamp = resultSet.getTimestamp("date");
                double value = resultSet.getDouble(ShowItem);
                // Store the data in lists
                timestamps.add(timestamp);
                values.add(value);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }finally {
            conn.ReleaseStatement();
        }
        // Now you have the data, you can proceed to plot it
        TimeSeriesPlotter.plotTimeSeries(timestamps, values, Strategy, ShowItem);
    }


    public void plotmarkcap(String Schema, String Asset, String ShowItem, MysqlConnection conn) {
        List<Timestamp> timestamps = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        List<Double> values2= new ArrayList<>();
        List<Double> values3= new ArrayList<>();
        String ShowItem0 = ShowItem;
        if (ShowItem=="CapitalFlow"){
            ShowItem0 = "dOI*Price as CapitalFlow";
        }
        String query = "SELECT Date,Price,Jing_Corr,"+ShowItem0
                + " FROM "+ Schema +".markcap2 where Asset='"+Asset
                +"' ORDER BY Date";
        String ShowItem2 = "Price";
        String ShowItem3 = "Jing_Corr";
        System.out.println(query);
        ResultSet resultSet = conn.Query(query);
        if (resultSet == null)
            return;
        try {
            while (resultSet.next()) {
                Timestamp timestamp = resultSet.getTimestamp("Date");
                double value = resultSet.getDouble(ShowItem);
                double value2= resultSet.getDouble(ShowItem2);
                double value3= resultSet.getDouble(ShowItem3);
                timestamps.add(timestamp);
                values.add(value);
                values2.add(value2);
                values3.add(value3);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }finally {
            conn.ReleaseStatement();
        }
        TimeSeriesPlotter.plotTimeSeries_3D(timestamps, values,values2,values3,Asset,ShowItem,ShowItem2,ShowItem3);
    }

    public List<ChartPanel> plotmarkcap_ChartPanel(String Schema, String Asset, String ShowItem, String StartDate,MysqlConnection conn) {
        List<ChartPanel> chartPanels = new ArrayList<>();
        List<Timestamp> timestamps = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        List<Double> values2= new ArrayList<>();
        List<Double> values3= new ArrayList<>();
        String ShowItem0 = ShowItem;
        if (ShowItem=="CapitalFlow"){
            ShowItem0 = "dOI*Price as CapitalFlow";
        }
        String query = "SELECT Date,Price,Jing_Corr,"+ShowItem0
                + " FROM "+ Schema +".markcap2 where Asset='"+Asset
                + "' and Date>='"+StartDate
                +"' ORDER BY Date";
        String ShowItem2 = "Price";
        String ShowItem3 = "Jing_Corr";
        System.out.println(query);
        ResultSet resultSet = conn.Query(query);
        if (resultSet == null)
            return chartPanels;
        try {
            while (resultSet.next()) {
                Timestamp timestamp = resultSet.getTimestamp("Date");
                double value = resultSet.getDouble(ShowItem);
                double value2= resultSet.getDouble(ShowItem2); 
                double value3= resultSet.getDouble(ShowItem3);                
                timestamps.add(timestamp);
                values.add(value);
                values2.add(value2);   
                values3.add(value3);                
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }finally {
            conn.ReleaseStatement();
        }
        chartPanels.add(TimeSeriesPlotter.plotTimeSeries_3D_CapitalFlow(timestamps, values,values2,Asset,ShowItem,ShowItem2));
        chartPanels.add(TimeSeriesPlotter.plotTimeSeries_3D_Corr(timestamps,values2,values3,Asset,ShowItem2,ShowItem3));
        return chartPanels;
    }

    
    public List<ChartPanel> plotspread_ChartPanel(String Schema, String Asset1,String Asset2, String ShowItem, MysqlConnection conn) {
        List<ChartPanel> chartPanels = new ArrayList<>();
        List<Timestamp> timestamps = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        List<Double> values2= new ArrayList<>();
        List<Double> values3= new ArrayList<>();
        String ShowItem0 = ShowItem;
        if (ShowItem=="CapitalFlow"){
            ShowItem0 = "dOI*Price as CapitalFlow";
        }
        String query = "SELECT date,comp,indicator1,indicator2 "
                + " FROM "+ Schema +".markcap_2d where asset1='"+Asset1
                +"' and asset2 ='"+Asset2+"' ORDER BY date";
        String ShowItem1 = "Comp";
        String ShowItem2 = "Ind-Spread";
        String ShowItem3 = "Ind-Spread";
        System.out.println(query);
        ResultSet resultSet = conn.Query(query);
        String Spread = Asset1 + " - " + Asset2; 
        if (resultSet == null)
            return chartPanels;
        try {
            while (resultSet.next()) {
                Timestamp timestamp = resultSet.getTimestamp("Date");
                double value = resultSet.getDouble(ShowItem1);
                double value2= resultSet.getDouble("indicator1"); 
                double value3= resultSet.getDouble("indicator2");                
                timestamps.add(timestamp);
                values.add(value);
                values2.add(value2-value3);   
                values3.add(value2-value3);                
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }finally {
            conn.ReleaseStatement();
        }
        chartPanels.add(TimeSeriesPlotter.plotTimeSeries_3D_CapitalFlow(timestamps, values,values2,Spread,ShowItem1,ShowItem2));
        chartPanels.add(TimeSeriesPlotter.plotTimeSeries_3D_Corr(timestamps,values,values3,Asset1,ShowItem1,ShowItem3));
        return chartPanels;
    }

}

