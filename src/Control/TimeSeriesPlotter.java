package Control;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.time.Second;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import javax.swing.*;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Stroke;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.ui.ApplicationFrame;

public class TimeSeriesPlotter {
    public static void plotTimeSeries(List<Timestamp> timestamps,
     List<Double> values,String showLabel,String ShowItem) {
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
                "Historical "+ ShowItem+  " for :"+ showLabel,    // Chart title
                "Time",                 // X-Axis Label
                "Value",                // Y-Axis Label
                dataset,                // Dataset
                true,                   // Show legend
                true,                   // Use tooltips
                false                   // Configure chart to generate URLs?
        );

        // Customize the plot
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(true, false);
        XYPlot plot  = (XYPlot) chart.getPlot();
        plot.setRenderer(renderer);
        // Customize the date format on the X axis
        //plot.getDomainAxis().setDateFormatOverride(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

        // Create and display a frame
        JFrame frame = new JFrame(showLabel);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.getContentPane().add(new ChartPanel(chart));
        frame.pack();
        frame.setVisible(true);
    }
    

    public static void plotTimeSeries_2D2(List<Timestamp> timestamps,
         List<Double> values1,List<Double> values2,String TradeID,String ShowItem,String ShowItem2) {
        String Title =TradeID;
        //super(Title);

        // Create two panels to hold individual charts
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(800, 600));
        // Create and add the first time series chart to the panel
        //TimeSeries series1 = createFirstTimeSeries();
        TimeSeries series1= new TimeSeries("历史记录");
        TimeSeries series2= new TimeSeries("历史记录2");   
        for (int i = 0; i < timestamps.size(); i++) {
            series1.add(new Second(timestamps.get(i)), values1.get(i));
            series2.add(new Second(timestamps.get(i)), values2.get(i));            
        }        
        //JFreeChart chart1 = createTimeSeriesChart("Time Series 1", series1);
        TimeSeriesCollection dataset1 = new TimeSeriesCollection();
        TimeSeriesCollection dataset2 = new TimeSeriesCollection();
        dataset1.addSeries(series1);        
        dataset2.addSeries(series2);        
        JFreeChart chart1 = ChartFactory.createTimeSeriesChart(
            Title+"-"+ShowItem,    // Chart title
            "日期",                 // X-Axis Label
            ShowItem,                // Y-Axis Label
            dataset1,                // Dataset
            true,                   // Show legend
            true,                   // Use tooltips
            false                   // Configure chart to generate URLs?
        );
        JFreeChart chart2 = ChartFactory.createTimeSeriesChart(
            Title+"-"+ShowItem2,    // Chart title
            "日期",                 // X-Axis Label
            ShowItem2,                // Y-Axis Label
            dataset2,                // Dataset
            true,                   // Show legend
            true,                   // Use tooltips
            false                   // Configure chart to generate URLs?
        );
    
        panel.add(new ChartPanel(chart1));
        //JFreeChart chart2 = createTimeSeriesChart("Time Series 2", series2);
        panel.add(new ChartPanel(chart2));
        JFrame frame = new JFrame("pp");
        //frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        //frame.setVisible(true);
        // Add the panel with two charts to the frame
        frame.setContentPane(panel);
        frame.pack();
        frame.setVisible(true);
    }

    public static void plotTimeSeries_2D(List<Timestamp> timestamps,
     List<Double> values,List<Double> values2,String TradeID,String ShowItem,String ShowItem2) {
        // Create a time series
        TimeSeries series = new TimeSeries(ShowItem);
        TimeSeries series2= new TimeSeries("价格指数");        

        for (int i = 0; i < timestamps.size(); i++) {
            series.add(new Second(timestamps.get(i)), values.get(i));
            series2.add(new Second(timestamps.get(i)), values2.get(i));            
        }

        // Create a dataset
        TimeSeriesCollection dataset = new TimeSeriesCollection();
        TimeSeriesCollection dataset2= new TimeSeriesCollection();

        dataset.addSeries(series);
        dataset2.addSeries(series2);        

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
        NumberAxis axis2 = new NumberAxis("Secondary Axis");
        
        // Customize the plot
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(true, false);
        XYPlot plot  = (XYPlot) chart.getPlot();
        plot.setOrientation(PlotOrientation.VERTICAL);
        plot.setRangeAxis(1, axis2);
        plot.setDataset(1, dataset2);
        plot.mapDatasetToRangeAxis(1, 1); // Map dataset 2 to y-axis 2
        XYItemRenderer renderer2 = new XYLineAndShapeRenderer(true, false);
        //plot.setRenderer(renderer);
        plot.setRenderer(1, renderer2);

        // Customize the date format on the X axis
        //plot.getDomainAxis().setDateFormatOverride(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

        // Create and display a frame
        JFrame frame = new JFrame(TradeID);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.getContentPane().add(new ChartPanel(chart));
        frame.pack();
        frame.setVisible(true);
    }    

    public static void plotTimeSeries_3D(List<Timestamp> timestamps,
     List<Double> values,List<Double> values2,List<Double> values3,
     String TradeID,String ShowItem,String ShowItem2,String ShowItem3) {
        // Create a time series
        TimeSeries series = new TimeSeries(ShowItem);
        TimeSeries series2= new TimeSeries("Price");  
        TimeSeries series3= new TimeSeries("Jing_Corr");        

        for (int i = 0; i < timestamps.size(); i++) {
            series.add(new Second(timestamps.get(i)), values.get(i));
            series2.add(new Second(timestamps.get(i)), values2.get(i)); 
            series3.add(new Second(timestamps.get(i)), values3.get(i));            
        }

        // Create a dataset
        TimeSeriesCollection dataset = new TimeSeriesCollection();
        TimeSeriesCollection dataset2= new TimeSeriesCollection();
        TimeSeriesCollection dataset3= new TimeSeriesCollection();        

        dataset.addSeries(series);
        dataset2.addSeries(series2);        
        dataset3.addSeries(series3); 
        // Create the chart
        JFreeChart chart = ChartFactory.createTimeSeriesChart(
                TradeID+ ":"+ ShowItem+  " vs "+ ShowItem2,    // Chart title
                "Date",                 // X-Axis Label
                ShowItem,                // Y-Axis Label
                dataset,                // Dataset
                true,                   // Show legend
                true,                   // Use tooltips
                false                   // Configure chart to generate URLs?
        );
        NumberAxis axis2 = new NumberAxis(ShowItem2);
        
        // Customize the plot
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(true, false);
        XYPlot plot  = (XYPlot) chart.getPlot();
        plot.setOrientation(PlotOrientation.VERTICAL);
        plot.setRangeAxis(1, axis2);
        plot.setDataset(1, dataset2);
        plot.mapDatasetToRangeAxis(1, 1); // Map dataset 2 to y-axis 2
        XYItemRenderer renderer2 = new XYLineAndShapeRenderer(true, false);
        //plot.setRenderer(renderer);
        plot.setRenderer(1, renderer2);

        JFreeChart chart3 = ChartFactory.createTimeSeriesChart(
            TradeID+ ":"+ ShowItem3+  " vs "+ ShowItem2,    // Chart title
            "Date",                 // X-Axis Label
            ShowItem3,                // Y-Axis Label
            dataset3,                // Dataset
            true,                   // Show legend
            true,                   // Use tooltips
            false                   // Configure chart to generate URLs?
        );

        plot  = (XYPlot) chart3.getPlot();
        plot.setOrientation(PlotOrientation.VERTICAL);
        plot.setRangeAxis(1, axis2);
        plot.setDataset(1, dataset2);
        plot.mapDatasetToRangeAxis(1, 1); // Map dataset 2 to y-axis 2
        plot.setRenderer(1, renderer2);

        JFrame frame = new JFrame(TradeID);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel panel = new JPanel(new GridLayout(2, 1));
        ChartPanel chartp1 = new ChartPanel(chart);
        ChartPanel chartp3 = new ChartPanel(chart3);  

        chartp1.setPreferredSize(new Dimension(1800, 650));
        chartp3.setPreferredSize(new Dimension(1800, 650));
    
        panel.add(chartp1);
        panel.add(chartp3);

        frame.setContentPane(panel);
        //frame.getContentPane().add(new ChartPanel(chart3));
        frame.pack();
        frame.setVisible(true);
    }

    public static ChartPanel plotTimeSeries_3D_CapitalFlow(List<Timestamp> timestamps,
                                         List<Double> values,List<Double> values2,
                                         String TradeID,String ShowItem,String ShowItem2) {
        // Create a time series
        TimeSeries series = new TimeSeries(ShowItem);
        TimeSeries series2= new TimeSeries(ShowItem2);

        for (int i = 0; i < timestamps.size(); i++) {
            series.add(new Second(timestamps.get(i)), values.get(i));
            series2.add(new Second(timestamps.get(i)), values2.get(i));
        }

        // Create a dataset
        TimeSeriesCollection dataset = new TimeSeriesCollection();
        TimeSeriesCollection dataset2= new TimeSeriesCollection();

        dataset.addSeries(series);
        dataset2.addSeries(series2);
        // Create the chart
        JFreeChart chart = ChartFactory.createTimeSeriesChart(
                TradeID+ ":"+ ShowItem+  " vs "+ ShowItem2,    // Chart title
                "Date",                 // X-Axis Label
                ShowItem,                // Y-Axis Label
                dataset,                // Dataset
                true,                   // Show legend
                true,                   // Use tooltips
                false                   // Configure chart to generate URLs?
        );
        NumberAxis axis2 = new NumberAxis(ShowItem2);

        // Customize the plot
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(true, false);
        XYPlot plot  = (XYPlot) chart.getPlot();
        plot.setOrientation(PlotOrientation.VERTICAL);
        plot.setRangeAxis(1, axis2);
        plot.setDataset(1, dataset2);
        plot.mapDatasetToRangeAxis(1, 1); // Map dataset 2 to y-axis 2
        XYItemRenderer renderer2 = new XYLineAndShapeRenderer(true, false);
        //plot.setRenderer(renderer);
        plot.setRenderer(1, renderer2);
        DateAxis axisD = (DateAxis) plot.getDomainAxis();
        axisD.setDateFormatOverride(new SimpleDateFormat("MM-dd-yyyy"));
        ChartPanel chartp = new ChartPanel(chart);
        return chartp;
    }

    public static ChartPanel plotTimeSeries_3D_Corr(List<Timestamp> timestamps,
                                         List<Double> values2,List<Double> values3,
                                         String TradeID,String ShowItem1,String ShowItem2) {
        // Create a time series
        TimeSeries series1= new TimeSeries(ShowItem1);
        TimeSeries series2= new TimeSeries(ShowItem2);

        for (int i = 0; i < timestamps.size(); i++) {
            series1.add(new Second(timestamps.get(i)), values2.get(i));
            series2.add(new Second(timestamps.get(i)), values3.get(i));
        }

        // Create a dataset
        TimeSeriesCollection dataset1= new TimeSeriesCollection();
        TimeSeriesCollection dataset2= new TimeSeriesCollection();
        dataset1.addSeries(series1);
        dataset2.addSeries(series2);

        JFreeChart chart = ChartFactory.createTimeSeriesChart(
                TradeID+ ":"+ ShowItem1+  " vs "+ ShowItem2,    // Chart title
                "Date",                 // X-Axis Label
                ShowItem1,                // Y-Axis Label
                dataset1,                // Dataset
                true,                   // Show legend
                true,                   // Use tooltips
                false                   // Configure chart to generate URLs?
        );

        NumberAxis axis2 = new NumberAxis(ShowItem2);
        // Customize the plot
        XYItemRenderer renderer2 = new XYLineAndShapeRenderer(true, false);
        XYPlot plot  = (XYPlot) chart.getPlot();
        Stroke dashed = new BasicStroke(
            2.0f,                      // Line width
            BasicStroke.CAP_BUTT,      // End-cap style
            BasicStroke.JOIN_BEVEL,    // Join style
            0.0f,                      // Miter limit
            new float[]{10.0f, 6.0f},  // Dash pattern
            0.0f                       // Dash phase
        );
        plot.setOrientation(PlotOrientation.VERTICAL);
        plot.setRangeAxis(1, axis2);
        plot.setDataset(1, dataset2);
        plot.mapDatasetToRangeAxis(1, 1); // Map dataset 2 to y-axis 2
        plot.getRenderer().setSeriesStroke(0, dashed);
        plot.setRenderer(1, renderer2);
        DateAxis axisD = (DateAxis) plot.getDomainAxis();
        axisD.setDateFormatOverride(new SimpleDateFormat("MM-dd-yyyy"));
        ChartPanel chartp = new ChartPanel(chart);

        chartp.addChartMouseListener(new org.jfree.chart.ChartMouseListener() {
            @Override
            public void chartMouseClicked(org.jfree.chart.ChartMouseEvent event) {
                // Handle mouse click if needed
            }

            @Override
            public void chartMouseMoved(org.jfree.chart.ChartMouseEvent event) {
                // Show date and value on hover
                org.jfree.chart.entity.ChartEntity entity = event.getEntity();
                if (entity instanceof org.jfree.chart.entity.XYItemEntity) {
                    org.jfree.chart.entity.XYItemEntity itemEntity = (org.jfree.chart.entity.XYItemEntity) entity;

                    // Get dataset and index
                    TimeSeriesCollection dataset = (TimeSeriesCollection) itemEntity.getDataset();
                    int seriesIndex = itemEntity.getSeriesIndex();
                    int itemIndex = itemEntity.getItem();

                    // Get date and value
                    Number value = dataset.getSeries(seriesIndex).getValue(itemIndex);
                    Comparable date = dataset.getSeries(seriesIndex).getTimePeriod(itemIndex);

                    System.out.println("Date: " + date + ", Value: " + value);
                }
            }
        });
        return chartp;
    }
}
