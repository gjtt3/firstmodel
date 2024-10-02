package Control;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.time.Second;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;

public class MultipleTimeSeriesExample{

    public static void plotTimeSeries_2D(String title,List<Timestamp> timestamps,
         List<Double> values1,List<Double> values2) {
        super(title);

        // Create two panels to hold individual charts
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(2, 1)); // 2 rows, 1 column layout

        // Create and add the first time series chart to the panel
        //TimeSeries series1 = createFirstTimeSeries();
        TimeSeries series1= new TimeSeries("历史记录");
        TimeSeries series2= new TimeSeries("历史记录2");   
        for (int i = 0; i < timestamps.size(); i++) {
            series1.add(new Second(timestamps.get(i)), values1.get(i));
            series2.add(new Second(timestamps.get(i)), values2.get(i));            
        }        
        JFreeChart chart1 = createTimeSeriesChart("Time Series 1", series1);
        panel.add(new ChartPanel(chart1));
        JFreeChart chart2 = createTimeSeriesChart("Time Series 2", series2);
        panel.add(new ChartPanel(chart2));

        // Add the panel with two charts to the frame
        setContentPane(panel);
    }

    // Method to create a chart from a time series
    private JFreeChart createTimeSeriesChart(String title, TimeSeries series) {
        TimeSeriesCollection dataset = new TimeSeriesCollection();
        dataset.addSeries(series);

        JFreeChart chart = ChartFactory.createTimeSeriesChart(
                title,                 // Chart title
                "Time",                // X-axis label
                "Value",               // Y-axis label
                dataset,               // Dataset
                false,                 // Show legend
                true,                  // Tooltips
                false                  // URLs
        );

        // Customize the plot (optional)
        XYPlot plot = chart.getXYPlot();
        DateAxis axis = (DateAxis) plot.getDomainAxis();
        axis.setDateFormatOverride(new SimpleDateFormat("HH:mm:ss"));

        return chart;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MultipleTimeSeriesExample example = new MultipleTimeSeriesExample("Multiple Time Series Chart Example");
            example.setSize(800, 600);
            example.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            example.setVisible(true);
        });
    }
}
