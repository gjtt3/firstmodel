package Control;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import utility.MysqlConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.sql.Date;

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
        String query = "SELECT trade_date as date,sum(cumpnl) as pnl FROM fsp_uat2.pnltable2 where strategy = '"
             + Strategy + "' and trade_date>'2025-01-01' and account ='75300296' and reportstatus = 'active' "
             + " group by trade_date";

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



    public void plotStrategyPNL2(String Strategy, String ShowItem, String Schema,MysqlConnection conn) {
        // 1. Get Active Positions PnL (daily changes)
        String activeQuery = String.format("""
            SELECT trade_date as date, SUM(cumpnl) as pnl 
            FROM %s.pnltable2 
            WHERE strategy = ? 
            AND trade_date > '2025-01-01'
            AND reportstatus = 'active' 
            GROUP BY trade_date 
            ORDER BY trade_date
            """,Schema);

        // 2. Get Expired Positions PnL (realized on expiration day) 累积实现收益
        String expiredQuery = String.format("""
            WITH daily AS (
                SELECT trade_date, SUM(cumpnl) AS daily_pnl FROM %s.pnltable2
                WHERE trade_date > '2025-06-01' AND strategy = ?
                AND reportstatus = 'expired'   GROUP BY trade_date)
            SELECT trade_date as date, SUM(daily_pnl) 
                OVER (ORDER BY trade_date) AS pnl
                FROM daily ORDER BY trade_date;
            """,Schema);

        List<DailyPnl> activeList = fetchPnlData(conn, activeQuery, Strategy);
        List<DailyPnl> expiredList = fetchPnlData(conn, expiredQuery, Strategy);

        // 3. Merge with forward-fill logic for expired PnL 混合
        List<DailyResult> resultSeries = mergeWithFilledExpired(activeList, expiredList);

        // 4. Prepare data for plotting
        List<Timestamp> timestamps = new ArrayList<>();
        List<Double> values = new ArrayList<>();

        for (DailyResult dr : resultSeries) {
            timestamps.add(Timestamp.valueOf(dr.reportDate.atStartOfDay()));

            double plotValue;
            switch (ShowItem.toLowerCase()) {
                case "daily":
                case "totaldaily":
                    plotValue = dr.totalDailyPnl.doubleValue();
                    break;
                case "active":
                    plotValue = dr.activePnl.doubleValue();
                    break;
                case "expired":
                    plotValue = dr.filledExpiredPnl.doubleValue();
                    break;
                case "cumulative":
                default:
                    plotValue = dr.cumulativePnl.doubleValue();
                    break;
            }
            values.add(plotValue);
        }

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
    // Simple data holders
    private static class DailyPnl {
        LocalDate date;
        BigDecimal pnl;

        DailyPnl(LocalDate date, BigDecimal pnl) {
            this.date = date;
            this.pnl = pnl != null ? pnl : BigDecimal.ZERO;
        }
    }

    private static class DailyResult {
        LocalDate reportDate;
        BigDecimal activePnl;
        BigDecimal filledExpiredPnl;
        BigDecimal totalDailyPnl;
        BigDecimal cumulativePnl;

        DailyResult(LocalDate date, BigDecimal active, BigDecimal expiredFilled, BigDecimal total, BigDecimal cum) {
            this.reportDate = date;
            this.activePnl = active;
            this.filledExpiredPnl = expiredFilled;
            this.totalDailyPnl = total;
            this.cumulativePnl = cum;
        }
    }

    // Fetch helper
    private List<DailyPnl> fetchPnlData(MysqlConnection conn, String query, String strategy) {
        List<DailyPnl> list = new ArrayList<>();
        ResultSet rs = null;
        try {
            // Assuming your MysqlConnection supports PreparedStatement or you can adjust
            rs = conn.Query(query.replace("?", "'" + strategy + "'"));  // Simple replacement for now

            while (rs.next()) {
                Date sqlDate = rs.getDate("date");
                BigDecimal pnl = rs.getBigDecimal("pnl");
                list.add(new DailyPnl(sqlDate.toLocalDate(), pnl));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.ReleaseStatement();
        }
        return list;
    }

    private List<DailyResult> mergeWithFilledExpired(List<DailyPnl> activeList, List<DailyPnl> expiredList) {
        // Build maps
        Map<LocalDate, BigDecimal> activeMap = new TreeMap<>();
        Map<LocalDate, BigDecimal> expiredStepMap = new TreeMap<>();

        activeList.forEach(d -> activeMap.put(d.date, d.pnl));
        expiredList.forEach(d -> expiredStepMap.put(d.date, d.pnl));

        // Get ALL unique dates from both active and expired
        Set<LocalDate> allDates = new TreeSet<>();
        allDates.addAll(activeMap.keySet());
        allDates.addAll(expiredStepMap.keySet());

        if (allDates.isEmpty()) return Collections.emptyList();

        List<DailyResult> result = new ArrayList<>();
        BigDecimal runningExpired = BigDecimal.ZERO;
        BigDecimal runningCumulative = BigDecimal.ZERO;

        // Process only on dates that exist in active or expired
        for (LocalDate current : allDates) {
            // Update running expired when new expired PnL appears
            if (expiredStepMap.containsKey(current)) {
                runningExpired = expiredStepMap.get(current); //runningExpired.add(expiredStepMap.get(current));
            }

            BigDecimal activeToday = activeMap.getOrDefault(current, BigDecimal.ZERO);
            BigDecimal totalDaily = activeToday.add(runningExpired);

            runningCumulative = totalDaily; //runningCumulative.add(totalDaily);

            result.add(new DailyResult(current, activeToday, runningExpired, totalDaily, runningCumulative));
        }

        return result;
    }

    private LocalDate getMinDate(Map<LocalDate, BigDecimal> m1, Map<LocalDate, BigDecimal> m2) {
        LocalDate d1 = m1.isEmpty() ? null : m1.keySet().iterator().next();
        LocalDate d2 = m2.isEmpty() ? null : m2.keySet().iterator().next();
        if (d1 == null) return d2;
        if (d2 == null) return d1;
        return d1.isBefore(d2) ? d1 : d2;
    }

    private LocalDate getMaxDate(Map<LocalDate, BigDecimal> m1, Map<LocalDate, BigDecimal> m2) {
        LocalDate d1 = m1.isEmpty() ? null : new ArrayList<>(m1.keySet()).get(m1.size() - 1);
        LocalDate d2 = m2.isEmpty() ? null : new ArrayList<>(m2.keySet()).get(m2.size() - 1);
        if (d1 == null) return d2;
        if (d2 == null) return d1;
        return d1.isAfter(d2) ? d1 : d2;
    }




}

