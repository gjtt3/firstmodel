import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class Astria_MainEntry {

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("Astria Commodity Trading Risk Management");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1400,1200);

        // Create a text area to display the file content
        JTextArea textArea = new JTextArea();
        textArea.setEditable(false); // Make it read-only

        // Add the text area to a scroll pane (to handle large files)
        JScrollPane scrollPane = new JScrollPane(textArea);
        frame.add(scrollPane);

        // Create the menu bar
        JMenuBar menuBar = new JMenuBar();

        // Create the "File" menu
        JMenu ReportMenu = new JMenu("交易分析");

        // Create the "Open" menu item
        JMenuItem pnlItem   = new JMenuItem("持仓损益风险报告");
        JMenuItem setItem   = new JMenuItem("持仓损益场景分析");        
        JMenuItem CFBSItem  = new JMenuItem("现金流资产负债表");                

        // Add action listener to the "Open" menu item
        pnlItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Load the MySQL JDBC driver
                // Create and display the GUI
                SwingUtilities.invokeLater(() -> new Report_PNLTable_withPlot());       
            }
        });

        setItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Load the MySQL JDBC driver
                // Create and display the GUI
                SwingUtilities.invokeLater(() -> new Report_PNLSC_withPlot());       
            }
        });

        CFBSItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Load the MySQL JDBC driver
                // Create and display the GUI
                SwingUtilities.invokeLater(() -> new Report_Cashflow());       
            }
        });

        // Add the "Open" menu item to the "File" menu
        ReportMenu.add(pnlItem);
        ReportMenu.add(setItem);        

        // Add the "File" menu to the menu bar
        menuBar.add(ReportMenu);

        // Set the menu bar for the frame
        frame.setJMenuBar(menuBar);

        // Make the frame visible
        frame.setVisible(true);
    }
}
