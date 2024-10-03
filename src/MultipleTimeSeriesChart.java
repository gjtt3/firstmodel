import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.ui.ApplicationFrame;
import org.jfree.ui.RefineryUtilities;

import javax.swing.*;
import java.awt.*;

public class MultipleTimeSeriesChart extends ApplicationFrame {

    public MultipleTimeSeriesChart(String title) {
        super(title);

        // Create two different charts
        JFreeChart chart1 = createChart1();
        JFreeChart chart2 = createChart2();

        // Create panels for each chart
        ChartPanel chartPanel1 = new ChartPanel(chart1);
        ChartPanel chartPanel2 = new ChartPanel(chart2);

        // Set size for the chart panels
        chartPanel1.setPreferredSize(new java.awt.Dimension(800, 300));
        chartPanel2.setPreferredSize(new java.awt.Dimension(800, 300));

        // Create a panel with a vertical layout and add both chart panels
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(chartPanel1);
        panel.add(chartPanel2);

        // Add the panel to the application frame
        setContentPane(panel);
    }

    private JFreeChart createChart1() {
        // Create the first time series dataset
        TimeSeries series1 = new TimeSeries("Time Series 1");
        series1.add(new Day(1, 1, 2023), 100);
        series1.add(new Day(2, 1, 2023), 120);
        series1.add(new Day(3, 1, 2023), 150);

        TimeSeriesCollection dataset1 = new TimeSeriesCollection();
        dataset1.addSeries(series1);

        // Create a time series chart for the first dataset
        return ChartFactory.createTimeSeriesChart(
            "Time Series 1 Chart",  // chart title
            "Date",                 // domain axis label
            "Value",                // range axis label
            dataset1,               // data
            true,                   // include legend
            true,                   // tooltips
            false                   // URLs
        );
    }

    private JFreeChart createChart2() {
        // Create the second time series dataset
        TimeSeries series2 = new TimeSeries("Time Series 2");
        series2.add(new Day(1, 1, 2023), 50);
        series2.add(new Day(2, 1, 2023), 60);
        series2.add(new Day(3, 1, 2023), 80);

        TimeSeriesCollection dataset2 = new TimeSeriesCollection();
        dataset2.addSeries(series2);

        // Create a time series chart for the second dataset
        return ChartFactory.createTimeSeriesChart(
            "Time Series 2 Chart",  // chart title
            "Date",                 // domain axis label
            "Value",                // range axis label
            dataset2,               // data
            true,                   // include legend
            true,                   // tooltips
            false                   // URLs
        );
    }

    public static void main(String[] args) {
        MultipleTimeSeriesChart chart = new MultipleTimeSeriesChart("Multiple Time Series in One Frame");
        chart.pack();
        RefineryUtilities.centerFrameOnScreen(chart);
        chart.setVisible(true);
    }
}
