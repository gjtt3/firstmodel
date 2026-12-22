package Control;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.StackedBarRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import utility.MysqlConnection;

/**
 * 物流/交割流量图。
 *
 * 数据来源: {schema}.swapsettlement
 *   - cum_settlement    累计交割吨数
 *   - non_settle_amount 未交割吨数
 *   - unpricedamount    未定价数量
 *   - settlement        当日交割吨数
 *   - Terms             腿(Leg1/Leg2) / 类别
 *
 * 提供两种图:
 *   1) plotSettlementFlow  多序列时间曲线 (累计交割 / 未交割 / 未定价)
 *   2) plotStageFlow       按 物流环节/腿 堆叠柱状图 (每日交割量)
 */
public class LogisticsFlowPlotter {

    /** 1) 多序列时间曲线：累计交割 / 未交割 / 未定价。 */
    public static void plotSettlementFlow(String dbSchema, String tradeId, MysqlConnection conn) {
        if (dbSchema == null || dbSchema.isBlank()) {
            showMessage("未指定数据库 schema");
            return;
        }
        if (conn == null) {
            showMessage("数据库连接为空");
            return;
        }

        String query =
            " SELECT S.date, S.cum_settlement, S.non_settle_amount, S.unpricedamount "
          + " FROM " + dbSchema + ".swapsettlement S "
          + " WHERE S.trade_id = '" + tradeId + "' "
          + " ORDER BY S.date ASC ";

        TimeSeries settled   = new TimeSeries("累计交割");
        TimeSeries unsettled = new TimeSeries("未交割");
        TimeSeries unpriced  = new TimeSeries("未定价");
        List<java.sql.Date> dates = new ArrayList<>();

        try {
            ResultSet rs = conn.Query(query);
            if (rs == null) {
                showMessage("没有查到成交 " + tradeId + " 的交割数据");
                return;
            }
            try {
                while (rs.next()) {
                    java.sql.Date d = rs.getDate("date");
                    if (d == null) continue;
                    Day day = new Day(d);
                    settled.addOrUpdate(day, rs.getDouble("cum_settlement"));
                    unsettled.addOrUpdate(day, rs.getDouble("non_settle_amount"));
                    unpriced.addOrUpdate(day, rs.getDouble("unpricedamount"));
                    dates.add(d);
                }
            } finally {
                conn.ReleaseStatement();
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            showMessage("读取 swapsettlement 失败: " + e.getMessage());
            return;
        }

        if (dates.isEmpty()) {
            showMessage("成交 " + tradeId + " 尚无交割记录");
            return;
        }

        TimeSeriesCollection dataset = new TimeSeriesCollection();
        dataset.addSeries(settled);
        dataset.addSeries(unsettled);
        dataset.addSeries(unpriced);

        JFreeChart chart = ChartFactory.createTimeSeriesChart(
                "物流/交割流量 - " + tradeId,
                "日期", "数量(吨)",
                dataset,
                true,   // legend
                true,   // tooltip
                false);

        XYPlot plot = (XYPlot) chart.getPlot();
        plot.setRenderer(new XYLineAndShapeRenderer(true, false));

        showChart(chart, "物流流量图 - " + tradeId);
    }

    /**
     * 2) 堆叠柱状图：按 物流环节/腿 的每日交割量。
     *    Terms 列形如 "...Leg1", "...Leg2"，这里归类为 原料(Leg1) / 产品(Leg2)。
     */
    public static void plotStageFlow(String dbSchema, String tradeId, MysqlConnection conn) {
        if (dbSchema == null || dbSchema.isBlank()) {
            showMessage("未指定数据库 schema");
            return;
        }
        if (conn == null) {
            showMessage("数据库连接为空");
            return;
        }

        String query =
            " SELECT S.date, "
          + "   CASE WHEN S.Terms LIKE '%Leg1' THEN '原料' "
          + "        WHEN S.Terms LIKE '%Leg2' THEN '产品' "
          + "        ELSE S.Terms END AS stage, "
          + "   SUM(S.settlement) AS qty "
          + " FROM " + dbSchema + ".swapsettlement S "
          + " WHERE S.trade_id = '" + tradeId + "' "
          + " GROUP BY S.date, stage "
          + " ORDER BY S.date ASC ";

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        int rows = 0;

        try {
            ResultSet rs = conn.Query(query);
            if (rs == null) {
                showMessage("没有查到成交 " + tradeId + " 的交割数据");
                return;
            }
            try {
                while (rs.next()) {
                    java.sql.Date d = rs.getDate("date");
                    if (d == null) continue;
                    String stage = rs.getString("stage");
                    if (stage == null || stage.isBlank()) stage = "未知";
                    dataset.addValue(rs.getDouble("qty"), stage, d.toString());
                    rows++;
                }
            } finally {
                conn.ReleaseStatement();
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            showMessage("读取 swapsettlement 失败: " + e.getMessage());
            return;
        }

        if (rows == 0) {
            showMessage("成交 " + tradeId + " 尚无交割记录");
            return;
        }

        JFreeChart chart = ChartFactory.createStackedBarChart(
                "物流环节流量(按日) - " + tradeId,
                "日期", "当日交割量(吨)",
                dataset);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setRenderer(new StackedBarRenderer());

        showChart(chart, "物流环节堆叠图 - " + tradeId);
    }

    // ---- helpers ----

    private static void showChart(JFreeChart chart, String title) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(title);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            ChartPanel panel = new ChartPanel(chart);
            panel.setPreferredSize(new Dimension(900, 500));
            frame.getContentPane().add(panel, BorderLayout.CENTER);
            frame.pack();
            frame.setVisible(true);
        });
    }

    private static void showMessage(String msg) {
        SwingUtilities.invokeLater(() ->
            JOptionPane.showMessageDialog(null, msg, "提示", JOptionPane.INFORMATION_MESSAGE));
    }
}
