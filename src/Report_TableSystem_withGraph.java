import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import java.awt.*;
import java.sql.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;

public class Report_TableSystem_withGraph extends JFrame {
    private JButton loadButton;
    private JButton loadButton1;
    private JTable table0;
    private JTable table1;
    private JTable table2;
    private JTable table3;
    private JTable table4;    

    private DefaultTableModel tableModel0;
    private DefaultTableModel tableModel1;
    private DefaultTableModel tableModel2;
    private DefaultTableModel tableModel3;
    private DefaultTableModel tableModel4;

    private JTextField stField;   
    private JTextField etField;   

    //private JTextField queryField;

    //private Connection connection;
    public Report_TableSystem_withGraph() {
        setTitle("Database Table Display");
        setSize(1400,1200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        JPanel inputPanel = new JPanel(new GridLayout());//1,2));
        
        stField    = new JTextField();
        etField    = new JTextField();
        loadButton = new JButton("Load HeadLine");
        loadButton1= new JButton("Load PNLTable");

        inputPanel.add(new JLabel("Start:"));
        inputPanel.add(stField);
        inputPanel.add(new JLabel("End:"));
        inputPanel.add(etField);   
        inputPanel.add(new JLabel());     
        inputPanel.add(loadButton); 
        inputPanel.add(loadButton1);       

        // Create a table model and a table
        tableModel0 = new DefaultTableModel();
        tableModel1 = new DefaultTableModel();
        tableModel2 = new DefaultTableModel();
        tableModel3 = new DefaultTableModel();
        tableModel4 = new DefaultTableModel();        


        table0 = new JTable(tableModel0);
        table1 = new JTable(tableModel1);    
        table2 = new JTable(tableModel2);
        table3 = new JTable(tableModel3);    
        table4 = new JTable(tableModel4);            


        JPanel outputPanel = new JPanel(new GridBagLayout());//2, 2)); // Arrange tables in a vertical layout
        JScrollPane scrollPanel1 = new JScrollPane(table0);
        JScrollPane scrollPanel2 = new JScrollPane(table1);   
        JScrollPane scrollPanel3 = new JScrollPane(table2);
        JScrollPane scrollPanel4 = new JScrollPane(table3);           
        JScrollPane scrollPanel5 = new JScrollPane(table4);                   

        scrollPanel1.setPreferredSize(new Dimension(1000, 400));
        scrollPanel2.setPreferredSize(new Dimension(400, 400));  
        scrollPanel3.setPreferredSize(new Dimension(1000, 400));
        scrollPanel4.setPreferredSize(new Dimension(400, 400));          
        scrollPanel5.setPreferredSize(new Dimension(1000, 400));                  

        GridBagConstraints gbc = new GridBagConstraints();    
        gbc.gridx = 0;gbc.gridy = 0;    
        outputPanel.add(scrollPanel1,gbc);//new JScrollPane(table0));
        gbc.gridx = 1;gbc.gridy = 0;    
        outputPanel.add(scrollPanel2,gbc);//new JScrollPane(table1));
        gbc.gridx = 0;gbc.gridy = 1;    
        outputPanel.add(scrollPanel3,gbc);//new JScrollPane(table0));
        gbc.gridx = 1;gbc.gridy = 1;    
        outputPanel.add(scrollPanel4,gbc);//new JScrollPane(table1));        
        gbc.gridx = 0;gbc.gridy = 2;    
        outputPanel.add(scrollPanel5,gbc);//new JScrollPane(table1));                

        java.sql.Date MaxDate = maxDate();     
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String DateStr = formatter.format(MaxDate);
        //loadData(DateStr);
        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadData(DateStr);
            }
        });        



        

        // Create menu items
      
        table0.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row    = table0.getSelectedRow();
                int column = table0.getSelectedColumn();
                JPanel panel = new JPanel();
                JPopupMenu popupMenu = new JPopupMenu();
                JMenuItem menuItem1  = new JMenuItem("Plot Variable");
                //JMenuItem menuItem2 = new JMenuItem("Action 2");
                //JMenuItem menuItem3 = new JMenuItem("Action 3");
        
                // Add action listeners to menu items
                menuItem1.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        if (column == 0) { // Check if the clicked column is the "ID" column
                        String id = (String) table0.getValueAt(row, column);
                        showEmbeddedTable(id);
                    }
                    }
                });   

                popupMenu.add(menuItem1);   
                panel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (SwingUtilities.isRightMouseButton(e)) {
                            // Show the popup menu at the location of the mouse click
                            popupMenu.show(panel, e.getX(), e.getY());
                        }
                    }
                });  
                add(panel);
                setVisible(true);          

            }
        });
        //table0.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
        //    @Override
        //    public void valueChanged(ListSelectionEvent e) {
        //        if (!e.getValueIsAdjusting()) {
        //            int selectedRow = table0.getSelectedRow();
        //            if (selectedRow >= 0) {
        //                String selectedId = (String) table0.getValueAt(selectedRow, 0);
        //                showEmbeddedTable(selectedId);
        //            }
        //        }
        //    }
        //});
        
        // Make the frame visible
        add(inputPanel,  BorderLayout.SOUTH);
        add(outputPanel, BorderLayout.NORTH);
        setVisible(true);
    }

    private void showEmbeddedTable(String TradeID) {
        JFrame embeddedFrame = new JFrame("Embedded Table for ID: " + TradeID);
        embeddedFrame.setSize(1200, 600);        
        // Database credentials
        String jdbcUrl  = "jdbc:mysql://114.55.94.104:3306/fsp_uat"; // Replace with your database URL
        String username = "root"; // Replace with your database username
        String password = "Drkj@123456"; // Replace with your database password
        String columns  = "date,strike,exc_volume,"
                        + "non_exc_volume,unit_premium,daily_premium";          
        String columns1 = "trade_id,account,premium_type,"
                        + "premium,trade_date,contract,"
                        + "start_date,end_date,obs_days,deal_type,strike,"
                        + "init_price,quantity,leverage";   
        try (Connection conn = DriverManager.getConnection(jdbcUrl, username, password)) {
                String query   = "SELECT DISTINCT "+columns + " FROM tradesettlement where trade_id = ?";// and date<=?";
                String query2  = "SELECT DISTINCT "+columns1+ " FROM trade_accumulator where trade_id = ?";// and date<=?";
                String query3  = "SELECT DISTINCT account,date,strategy,instrument,"
                +   "price,quantity FROM trade_future where trade_id like '%"+TradeID+"%'";// and date<=?";

                PreparedStatement stmt  = conn.prepareStatement(query);
                PreparedStatement stmt2 = conn.prepareStatement(query2);
                PreparedStatement stmt3 = conn.prepareStatement(query3);                
                stmt.setString(1, TradeID);
                stmt2.setString(1, TradeID);
                //stmt3.setString(1, '%'+TradeID+ '%');                
                ResultSet rs   = stmt.executeQuery();
                ResultSet rs2  = stmt2.executeQuery();
                ResultSet rs3  = stmt3.executeQuery();                

                // Get column names
            ResultSetMetaData metaData = rs.getMetaData();
            ResultSetMetaData metaData2= rs2.getMetaData();
            ResultSetMetaData metaData3= rs3.getMetaData();            
            int columnCount = metaData.getColumnCount();
            int columnCount2= metaData2.getColumnCount();
            int columnCount3= metaData3.getColumnCount();            
            String[] columnNames = new String[columnCount];
            String[] columnNames2= new String[columnCount2];
            String[] columnNames3= new String[columnCount3];            

            String[] columnTypes = new String[columnCount];
            String[] columnTypes2= new String[columnCount2];
            String[] columnTypes3= new String[columnCount3];            

            for (int i = 1; i <= columnCount; i++) {
                columnNames[i-1] = metaData.getColumnName(i);
                columnTypes[i-1] = metaData.getColumnTypeName(i);                
            }
            for (int i = 1; i <= columnCount2; i++) {
                columnNames2[i-1]= metaData2.getColumnName(i);
                columnTypes2[i-1]= metaData2.getColumnTypeName(i);                
            }
            for (int i = 1; i <= columnCount3; i++) {
                columnNames3[i-1]= metaData3.getColumnName(i);
                columnTypes3[i-1]= metaData3.getColumnTypeName(i);                
            }

            // Clear existing data
            //DefaultTableModel tableModel = new DefaultTableModel();
            String[] Title2 = {"Name","Value"};
            tableModel2.setRowCount(0);
            tableModel2.setColumnIdentifiers(columnNames);
            tableModel3.setRowCount(0);
            tableModel3.setColumnIdentifiers(Title2);
            tableModel4.setRowCount(0);
            tableModel4.setColumnIdentifiers(columnNames3);


            // Load new data
            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    if (columnTypes[i-1]=="DOUBLE" && rs.getObject(i)!=null){
                        row[i - 1] = String.format("%.0f", rs.getObject(i)); //decimalFormat.format(rs.getObject(i));
                    }
                    else{
                        row[i - 1] = rs.getObject(i);}}
                tableModel2.addRow(row);
            }
            while (rs2.next()) {
                Object[] row2;
                for (int i = 1; i <= columnCount2; i++) {
                    row2 = new Object[2];
                    row2[0] = columnNames2[i-1];
                    if (columnTypes2[i-1]=="DOUBLE" && rs2.getObject(i)!=null){
                        row2[1] = String.format("%.0f", rs2.getObject(i)); //decimalFormat.format(rs.getObject(i));
                    }
                    else{
                        row2[1] = rs2.getObject(i);
                    }
                    tableModel3.addRow(row2);
                }
            }
            while (rs3.next()) {
                Object[] row3 = new Object[columnCount3];
                for (int i = 1; i <= columnCount3; i++) {
                    if (columnTypes3[i-1]=="DOUBLE" && rs3.getObject(i)!=null){
                        row3[i - 1] = String.format("%.0f", rs3.getObject(i)); //decimalFormat.format(rs.getObject(i));
                    }
                    else{
                        row3[i - 1] = rs3.getObject(i);}}
                tableModel4.addRow(row3);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load data from the database", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static Date maxDate(){
        String jdbcUrl  = "jdbc:mysql://114.55.94.104:3306/fsp_uat"; // Replace with your database URL
        String username = "root"; // Replace with your database username
        String password = "Drkj@123456"; // Replace with your database password
        try (Connection conn = DriverManager.getConnection(jdbcUrl, username, password)) {
                String query   = "SELECT MAX(trade_date) as max_date FROM pnltable";
                PreparedStatement stmt = conn.prepareStatement(query);
                ResultSet rs    = stmt.executeQuery();
                java.sql.Date MaxDate = null;
                if (rs.next()) {
                    MaxDate = rs.getDate("max_date");}
                return MaxDate;
            }
        catch (SQLException ex) {
                ex.printStackTrace();
                return null;
                //JOptionPane.showMessageDialog(this, "Failed to load data from the database", "Error", JOptionPane.ERROR_MESSAGE);
            }

    }
    private void loadData(String RecordDate) {
        // Database credentials
        String jdbcUrl  = "jdbc:mysql://114.55.94.104:3306/fsp_uat"; // Replace with your database URL
        String username = "root"; // Replace with your database username
        String password = "Drkj@123456"; // Replace with your database password
        String columns  = "trade_id,trade_date, pnl_index, pnl_index1, delta,"
                         +"delta1, pv, pv1, settle, total_pnl, var, capital";
                    

        String[] stringArray = {"合同编号","日期",     "价格", "昨日价格",
                                "delta",  "昨日delta","现值", "昨日估值", "结算",
                                "今日估值损益","风险值VaR","资金占用"};               
        try (Connection conn = DriverManager.getConnection(jdbcUrl, username, password)) {
                String query   = "SELECT DISTINCT "+columns+ " FROM pnltable where trade_date >= ?";// and date<=?";
                String query_s = "SELECT sum(settle) as settle, sum(total_pnl) as pnl, sum(pv) as pv, "
                             +   "sum(var) as var,sum(capital) as capital "
                             +   " FROM pnltable where trade_date >= ?";// and date<=?";
                String[] ColumnTitle = {"本日现金收益", "本日盯市损益","存量期权估值","风险值VaR","资金占用"};
                PreparedStatement stmt  = conn.prepareStatement(query);
                PreparedStatement stmt2 = conn.prepareStatement(query_s);                
                stmt.setString(1, RecordDate);
                stmt2.setString(1, RecordDate);
                ResultSet rs   = stmt.executeQuery();
                ResultSet rs_s = stmt2.executeQuery();


            // Get column names
            ResultSetMetaData metaData = rs.getMetaData();
            ResultSetMetaData metaData2= rs_s.getMetaData();            
            int columnCount = metaData.getColumnCount();
            int columnCount2= metaData2.getColumnCount();            
            String[] columnNames = new String[columnCount];
            String[] columnTypes = new String[columnCount];

            for (int i = 1; i <= columnCount; i++) {
                columnNames[i-1] = metaData.getColumnName(i);
                columnTypes[i-1] = metaData.getColumnTypeName(i);                
            }

            // Clear existing data
            tableModel0.setRowCount(0);
            tableModel0.setColumnIdentifiers(stringArray);

            String[] Title = {"项目","数值"};
            tableModel1.setRowCount(0);
            tableModel1.setColumnIdentifiers(Title);
            //DecimalFormat decimalFormat = new DecimalFormat("%.0f"); // For 2 decimal places

            // Load new data
            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    if ((columnTypes[i-1]=="DOUBLE"||columnTypes[i-1]=="DECIMAL" )&& rs.getObject(i)!=null){
                        row[i - 1] = String.format("%.0f", rs.getObject(i)); //decimalFormat.format(rs.getObject(i));
                    }
                    else{
                        row[i - 1] = rs.getObject(i);}
                }
                tableModel0.addRow(row);
            }
            while (rs_s.next()) {
                Object[] row2;
                for (int i = 1; i <= columnCount2; i++) {
                    row2 = new Object[2];
                    row2[0] = ColumnTitle[i-1];
                    row2[1] = rs_s.getObject(i);
                    tableModel1.addRow(row2);
                }

            }            
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load data from the database", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Load the MySQL JDBC driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        
        // Create and display the GUI
        SwingUtilities.invokeLater(() -> new Report_TableSystem_withGraph());
    }
}
