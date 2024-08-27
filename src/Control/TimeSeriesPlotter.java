package Control;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.time.Second;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import javax.swing.*;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;

public class TimeSeriesPlotter {
    public static void plotTimeSeries(List<Timestamp> timestamps,
     List<Double> values,String TradeID,String ShowItem) {
        // Create a time series
        TimeSeries series = new TimeSeries("历史记录");

        for (int i = 0; i < timestamps.size(); i++) {
            series.add(new Second(timestamps.get(i)), values.get(i));
        }

        // Create a dataset
        TimeSeriesCollection dataset = new TimeSeriesCollection();
        dataset.addSeries(series);

        // Create the chart
        JFreeChart chart = ChartFactory.createTimeSeriesChart(
                "Historical "+ ShowItem+  " for Trade:"+ TradeID,    // Chart title
                "Time",                 // X-Axis Label
                "Value",                // Y-Axis Label
                dataset,                // Dataset
                true,                   // Show legend
                true,                   // Use tooltips
                false                   // Configure chart to generate URLs?
        );

        // Customize the plot
        XYPlot plot = (XYPlot) chart.getPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(true, false);
        plot.setRenderer(renderer);

        // Customize the date format on the X axis
        //plot.getDomainAxis().setDateFormatOverride(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

        // Create and display a frame
        JFrame frame = new JFrame("Time Series Plot");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.getContentPane().add(new ChartPanel(chart));
        frame.pack();
        frame.setVisible(true);
    }
}
