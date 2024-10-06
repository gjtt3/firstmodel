import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartMouseEvent;
import org.jfree.chart.ChartMouseListener;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.ui.ApplicationFrame;
import org.jfree.ui.RefineryUtilities;

import javax.swing.*;
import java.awt.Dimension;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

public class PlotWithMouseTracking extends ApplicationFrame {

    public PlotWithMouseTracking(String title) {
        super(title);

        // Create dataset
        XYSeries series = new XYSeries("Data");
        series.add(1, 5);
        series.add(2, 7);
        series.add(3, 6);
        series.add(4, 8);
        series.add(5, 4);

        XYSeriesCollection dataset = new XYSeriesCollection(series);

        // Create chart
        JFreeChart chart = ChartFactory.createXYLineChart(
                "XY Chart with Mouse Tracking",
                "X-Axis", "Y-Axis",
                dataset
        );

        // Create chart panel
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 600));

        // Add mouse listener to track mouse movement
        chartPanel.addChartMouseListener(new ChartMouseListener() {
            @Override
            public void chartMouseClicked(ChartMouseEvent event) {
                // You can handle mouse click events here if needed
            }

            @Override
            public void chartMouseMoved(ChartMouseEvent event) {
                // Get the plot and renderer
                XYPlot plot = (XYPlot) chart.getPlot();
                XYItemRenderer renderer = plot.getRenderer();
                
                // Get the x, y coordinates of the mouse
                Point2D p = chartPanel.translateScreenToJava2D(event.getTrigger().getPoint());
                Rectangle2D plotArea = chartPanel.getScreenDataArea();
                double chartX = plot.getDomainAxis().java2DToValue(p.getX(), plotArea, plot.getDomainAxisEdge());
                double chartY = plot.getRangeAxis().java2DToValue(p.getY(), plotArea, plot.getRangeAxisEdge());
                
                // Set a tooltip to display the coordinates
                chartPanel.setToolTipText(String.format("X: %.2f, Y: %.2f", chartX, chartY));
            }
        });

        // Set the content pane
        setContentPane(chartPanel);
    }

    public static void main(String[] args) {
        PlotWithMouseTracking chart = new PlotWithMouseTracking("Plot With Mouse Tracking");
        chart.pack();
        RefineryUtilities.centerFrameOnScreen(chart);
        chart.setVisible(true);
    }
}
