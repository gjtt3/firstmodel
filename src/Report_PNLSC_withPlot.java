import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import java.awt.*;
import java.sql.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class Report_PNLSC_withPlot extends JFrame {
    private JButton loadButton;
    private JButton loadButton1;
    private JTable table0;
    private JTable table1;
    private JTable table2;
    private JTable table3;
    private JTable table4;    
    private JTable table5;    

    private DefaultTableModel tableModel0;
    private DefaultTableModel tableModel1;
    private DefaultTableModel tableModel2;
    private DefaultTableModel tableModel3;
    private DefaultTableModel tableModel4;
    private DefaultTableModel tableModel5;    

    private JTextField stField;   
    private JTextField etField;   

  //private JTextField queryField;
  //private Connection connection;
    public Report_PNLSC_withPlot() {
        setTitle("PNL/Risk Summary");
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
        tableModel5 = new DefaultTableModel();                

        table0 = new JTable(tableModel0);
        table1 = new JTable(tableModel1);    
        table2 = new JTable(tableModel2);
        table3 = new JTable(tableModel3);    
        table4 = new JTable(tableModel4);            
        table5 = new JTable(tableModel5);                    

        JPanel outputPanel = new JPanel(new GridBagLayout());//2, 2)); // Arrange tables in a vertical layout
        JScrollPane scrollPanel1 = new JScrollPane(table0);
        JScrollPane scrollPanel2 = new JScrollPane(table1);   
        JScrollPane scrollPanel3 = new JScrollPane(table2);
        JScrollPane scrollPanel4 = new JScrollPane(table3);           
        JScrollPane scrollPanel5 = new JScrollPane(table4);                   
        JScrollPane scrollPanel6 = new JScrollPane(table5);    

        scrollPanel1.setPreferredSize(new Dimension(1000, 400));
        scrollPanel2.setPreferredSize(new Dimension(400, 400));  
        scrollPanel3.setPreferredSize(new Dimension(1000, 400));
        scrollPanel4.setPreferredSize(new Dimension(400, 400));          
        scrollPanel5.setPreferredSize(new Dimension(1000, 400));                  
        scrollPanel6.setPreferredSize(new Dimension(400, 400));                  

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
        gbc.gridx = 1;gbc.gridy = 2;    
        outputPanel.add(scrollPanel6,gbc);//new JScrollPane(table1));                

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

        table0.setComponentPopupMenu(createRightClickMenu(DateStr));  // Attach the right-click menu to the text area
        table2.setComponentPopupMenu(createRightClickMenu2(DateStr));  // Attach the right-click menu to the text area

        add(inputPanel,  BorderLayout.SOUTH);
        add(outputPanel, BorderLayout.NORTH);
        setVisible(true);
    }

    //Method to create a right-click (context) menu
    private JPopupMenu createRightClickMenu(String DateStr) {
        //Create the popup menu
        JPopupMenu rightClickMenu = new JPopupMenu();

        //Create menu items
        JMenuItem DetailItem = new JMenuItem("场景分析");
        JMenuItem PlotItem   = new JMenuItem("历史轨迹");
        JMenuItem pasteItem  = new JMenuItem("Paste");
        
        //Add action listeners to menu items
        PlotItem.addActionListener(new ActionListener() {
            //@Override
            public void actionPerformed(ActionEvent e) {
                //table0.addMouseListener(new MouseAdapter() {
                    //@Override
                    //public void mouseClicked(MouseEvent e) {
                        int row    = table0.getSelectedRow();
                        int column = table0.getSelectedColumn();
                        String TradeID = (String) table0.getValueAt(row, 0);
                        final String[] ShowItem = new String[1];
                        if (column==9 ) {// Check if the clicked column is the "ID" column
                            ShowItem[0] =  "total_pnl";}
                        else if (column==8){
                            ShowItem[0] =  "settle";}
                        else if (column ==6){
                            ShowItem[0] =  "pv";}
                        else if (column ==11){
                            ShowItem[0]  =  "capital";} 
                        else {ShowItem[0]=  "delta";}                           

                        //String ShowItem = "delta";
                        SwingUtilities.invokeLater(() -> {
                            TimeSeriesDataLoader TDL = new TimeSeriesDataLoader();
                            TDL.plot(TradeID,ShowItem[0]);});
                            //showEmbeddedTable(id);
                    //}
                //});

            }
        });

        DetailItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                table0.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
                    @Override
                    public void valueChanged(ListSelectionEvent e) {
                        if (!e.getValueIsAdjusting()) {
                            int selectedRow = table0.getSelectedRow();
                            int selectedRow2= table1.getSelectedRow();
                            if (selectedRow >= 0 && selectedRow2 >= 0) {
                                String selectedId = (String) table0.getValueAt(selectedRow, 0);
                                String sc_label   = (String) table1.getValueAt(selectedRow2, 1);                                
                                showEmbeddedTable(selectedId,sc_label);
                            }
                        }
                    }
                });
                            }
        });

        pasteItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.out.println("Paste action triggered");
                // Add paste functionality here
            }
        });

        // Add menu items to the popup menu
        rightClickMenu.add(DetailItem);
        rightClickMenu.add(PlotItem);
        rightClickMenu.add(pasteItem);

        return rightClickMenu;
    }

    private void showEmbeddedTable(String TradeID,String SC_Label) {
        JFrame embeddedFrame = new JFrame("Embedded Table for ID: " + TradeID);
        embeddedFrame.setSize(1200, 600);        
        // Database credentials
        String jdbcUrl  = "jdbc:mysql://140.207.239.100:3306/fsp_uat"; // Replace with your database URL
        String username = "root"; // Replace with your database username
        String password = "Drkj@123456"; // Replace with your database password
        //String columns  = "date,strike,exc_volume,"
        //                + "non_exc_volume,unit_premium,daily_premium";   
        String columns  = "trade_id,trade_date, pnl_index, delta,"
                        +"pv, settle, total_pnl, var, capital, sc_label";                               
        String columns1 = "trade_id,account,premium_type,"
                        + "premium,trade_date,contract,"
                        + "start_date,end_date,obs_days,deal_type,strike,"
                        + "init_price,quantity,leverage";   
        String columns2 = "contract";
        String columns3 = "instrument";
        
        try (Connection conn = DriverManager.getConnection(jdbcUrl, username, password)) {
                String query0  = "SELECT MAX(trade_date) as max_date FROM pnltable";
                PreparedStatement stmt0 = conn.prepareStatement(query0);
                ResultSet rs0   = stmt0.executeQuery();
                java.sql.Date MaxDate = null;
                if (rs0.next()) {
                    MaxDate = rs0.getDate("max_date");}     
                SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String DateStr = formatter.format(MaxDate);
                String query   = "SELECT DISTINCT "+columns + " FROM pnltable_sc where trade_id = ? and sc_label=?";// and date<=?";
                String query2  = "SELECT DISTINCT "+columns1+ " FROM trade_accumulator where trade_id = ?";// and date<=?";
                String query3  = "SELECT DISTINCT account,date,strategy,instrument,"
                +   "price,quantity FROM trade_future where trade_id like '%"+TradeID+"%' and strategy='hedge'";// and date<=?";
                String query3_1= "SELECT DISTINCT account,date,strategy,instrument,"
                +   "price,quantity FROM trade_future where trade_id like '%"+TradeID+"%' and strategy='settle'";// and date<=?";

                String query4 = "SELECT " + columns2+ ",sum(delta) as option_delta FROM pnltable where trade_date>=? group by "+columns2 ;
                String query5 = "SELECT " + columns3+ ",sum(quantity) as future_delta FROM trade_future group by "+columns3 ;


                PreparedStatement stmt  = conn.prepareStatement(query);
                PreparedStatement stmt2 = conn.prepareStatement(query2);
                PreparedStatement stmt3  = conn.prepareStatement(query3);     
                PreparedStatement stmt3_1= conn.prepareStatement(query3_1);     

                PreparedStatement stmt4 = conn.prepareStatement(query4);                                
                PreparedStatement stmt5 = conn.prepareStatement(query5);                                

                stmt.setString(1, TradeID);
                stmt.setString(2,SC_Label);//"sc_20230621_20230721");
                stmt2.setString(1, TradeID);
                stmt4.setString(1, DateStr);                
                //stmt3.setString(1, '%'+TradeID+ '%');                
                ResultSet rs   = stmt.executeQuery();
                ResultSet rs2  = stmt2.executeQuery();
                ResultSet rs3  = stmt3.executeQuery();  
                ResultSet rs3_1= stmt3_1.executeQuery();  

                ResultSet rs4  = stmt4.executeQuery();                
                ResultSet rs5  = stmt5.executeQuery();                

                // Get column names
            ResultSetMetaData metaData = rs.getMetaData();
            ResultSetMetaData metaData2= rs2.getMetaData();
            ResultSetMetaData metaData3= rs3.getMetaData();  
            ResultSetMetaData metaData3_1= rs3_1.getMetaData();              
            ResultSetMetaData metaData4= rs4.getMetaData();                        
            ResultSetMetaData metaData5= rs5.getMetaData();                        

            int columnCount = metaData.getColumnCount();
            int columnCount2= metaData2.getColumnCount();
            int columnCount3= metaData3.getColumnCount();   
            int columnCount3_1= metaData3_1.getColumnCount();               
            int columnCount4= metaData4.getColumnCount();   
            int columnCount5= metaData5.getColumnCount();                        
            String[] columnNames = new String[columnCount];
            String[] columnNames2= new String[columnCount2];
            String[] columnNames3= new String[columnCount3];  
            String[] columnNames3_1= new String[columnCount3_1];              
            String[] columnNames4= new String[columnCount4];            
            String[] columnNames5= new String[columnCount5];            


            String[] columnTypes = new String[columnCount];
            String[] columnTypes2= new String[columnCount2];
            String[] columnTypes3= new String[columnCount3]; 
            String[] columnTypes3_1= new String[columnCount3_1];             
            String[] columnTypes4= new String[columnCount4]; 
            String[] columnTypes5= new String[columnCount5];            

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
            for (int i = 1; i <= columnCount3_1; i++) {
                columnNames3_1[i-1]= metaData3_1.getColumnName(i);
                columnTypes3_1[i-1]= metaData3_1.getColumnTypeName(i);                
            }            
            for (int i = 1; i <= columnCount4; i++) {
                columnNames4[i-1]= metaData4.getColumnName(i);
                columnTypes4[i-1]= metaData4.getColumnTypeName(i);                
            }
            for (int i = 1; i <= columnCount5; i++) {
                columnNames5[i-1]= metaData5.getColumnName(i);
                columnTypes5[i-1]= metaData5.getColumnTypeName(i);                
            }

            // Clear existing data
            //DefaultTableModel tableModel = new DefaultTableModel();
            String[] Title2 = {"Name","Value"};
            String[] Title3 = {"Date","Instrument","Strategy","Quantity","均价"};
            tableModel2.setRowCount(0);
            tableModel2.setColumnIdentifiers(columnNames);
            tableModel3.setRowCount(0);
            tableModel3.setColumnIdentifiers(Title2);
            tableModel4.setRowCount(0);
            tableModel4.setColumnIdentifiers(Title3);//columnNames3);
            tableModel5.setRowCount(0);
            tableModel5.setColumnIdentifiers(columnNames4);

            // Load new data
            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    if ((columnTypes[i-1]=="DOUBLE"||columnTypes[i-1]=="DECIMAL") && rs.getObject(i)!=null){
                        row[i - 1] = String.format("%,.0f", rs.getObject(i)); //decimalFormat.format(rs.getObject(i));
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
                        row2[1] = String.format("%,.0f", rs2.getObject(i)); //decimalFormat.format(rs.getObject(i));
                    }
                    else{
                        row2[1] = rs2.getObject(i);
                    }
                    tableModel3.addRow(row2);
                }
            }
            double sum1_1 = 0;double sum1_2=0;
            double sum2_1 = 0;double sum2_2=0;
            Date EndDate = null;
            String Instrument = null;
            String Strategy_1 = null;String Strategy_2=null;
            if (rs3.isBeforeFirst()) {
                while (rs3.next()) {
                    Object[] row3 = new Object[columnCount3];
                    for (int i = 1; i <= columnCount3; i++) {
                        if (columnTypes3[i-1]=="DOUBLE" && rs3.getObject(i)!=null){
                            row3[i - 1] = String.format("%,.0f", rs3.getObject(i)); }
                        else{
                            row3[i - 1] = rs3.getObject(i);}
                        }
                    sum1_1+=rs3.getDouble("price")*rs3.getDouble("quantity");
                    sum1_2+=rs3.getDouble("quantity");
                    Strategy_1 = rs3.getString("strategy");
                    
                    EndDate    = rs3.getDate("date");
                    Instrument = rs3.getString("instrument");
                    //tableModel4.addRow(row3);
                }
                double wav1= sum1_1/sum1_2;
                tableModel4.addRow(new Object[]{EndDate,Instrument,Strategy_1,sum1_2, wav1});
            }
            if (rs3_1.isBeforeFirst()) {
                while (rs3_1.next()) {
                    Object[] row3 = new Object[columnCount3];
                    for (int i = 1; i <= columnCount3; i++) {
                        if (columnTypes3_1[i-1]=="DOUBLE" && rs3_1.getObject(i)!=null){
                            row3[i - 1] = String.format("%,.0f", rs3_1.getObject(i)); }
                        else{
                            row3[i - 1] = rs3_1.getObject(i);}
                        }
                    sum2_1+=rs3_1.getDouble("price")*rs3_1.getDouble("quantity");
                    sum2_2+=rs3_1.getDouble("quantity");
                    Strategy_2 = rs3_1.getString("strategy");
                    
                    EndDate    = rs3_1.getDate("date");
                    Instrument = rs3_1.getString("instrument");
                    //tableModel4.addRow(row3);
                }
                double wav2= sum2_1/sum2_2;
                tableModel4.addRow(new Object[]{EndDate,Instrument,Strategy_2,sum2_2, wav2});
            }
            while (rs4.next()) {
                Object[] row4 = new Object[columnCount4];
                for (int i = 1; i <= columnCount4; i++) {
                    if (columnTypes4[i-1]=="DOUBLE" && rs4.getObject(i)!=null){
                        row4[i - 1] = String.format("%,.0f", rs4.getObject(i)); //decimalFormat.format(rs.getObject(i));
                    }
                    else{
                        row4[i - 1] = rs4.getObject(i);}}
                tableModel5.addRow(row4);
            }
            while (rs5.next()) {
                Object[] row5 = new Object[columnCount4];
                for (int i = 1; i <= columnCount5; i++) {
                    if (columnTypes5[i-1]=="DOUBLE" && rs5.getObject(i)!=null){
                        row5[i - 1] = String.format("%,.0f", rs5.getObject(i)); //decimalFormat.format(rs.getObject(i));
                    }
                    else{
                        row5[i - 1] = rs5.getObject(i);}}
                tableModel5.addRow(row5);
            }


        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load data from the database", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static Date maxDate(){
        String jdbcUrl  = "jdbc:mysql://140.207.239.100:3306/fsp_uat"; // Replace with your database URL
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
        String jdbcUrl  = "jdbc:mysql://140.207.239.100:3306/fsp_uat"; // Replace with your database URL
        String username = "root"; // Replace with your database username
        String password = "Drkj@123456"; // Replace with your database password
        String columns  = "trade_id,trade_date, pnl_index, pnl_index1, delta,"
                         +"delta1, pv, pv1, settle, total_pnl, var, capital";
                    
        String[] stringArray = {"合同编号","日期",     "价格", "昨日价格",
                                "delta",  "昨日delta","现值", "昨日估值", "结算",
                                "今日估值损益","风险值VaR","资金占用"};               
        try (Connection conn = DriverManager.getConnection(jdbcUrl, username, password)) {
                String query   = "SELECT DISTINCT "+columns+ " FROM pnltable where trade_date >= ?";// and date<=?";
                String query_s = "SELECT DISTINCT sc_label "
                             +   " FROM pnltable_sc";// and date<=?";
                //String[] ColumnTitle = {"本日现金收益", "本日盯市损益","存量期权估值","风险值VaR","资金占用"};
                PreparedStatement stmt  = conn.prepareStatement(query);
                PreparedStatement stmt2 = conn.prepareStatement(query_s);                
                stmt.setString(1, RecordDate);
                //stmt2.setString(1, RecordDate);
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
                        row[i - 1] = String.format("%,.0f", rs.getObject(i)); //decimalFormat.format(rs.getObject(i));
                    }
                    else if ((columnTypes[i-1]=="DATETIME" )&& rs.getObject(i)!=null){
                        Date tmpDate = rs.getDate(columnNames[i-1]);
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                        String formattedDate = dateFormat.format(tmpDate);                     
                        row[i - 1] = formattedDate; 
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
                    row2[0] = i;
                    row2[1] = rs_s.getObject(i);
                    tableModel1.addRow(row2);
                }
            }   
            
            DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
            rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
            for (int i = 1; i <= columnCount; i++) {
                table0.getColumnModel().getColumn(i-1).setCellRenderer(rightRenderer); // Age column
            }
                     
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load data from the database", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPopupMenu createRightClickMenu2(String DateStr) {
        //Create the popup menu
        JPopupMenu rightClickMenu = new JPopupMenu();

        //Create menu items
        JMenuItem PlotItem   = new JMenuItem("历史轨迹");
        
        //Add action listeners to menu items
        PlotItem.addActionListener(new ActionListener() {
            //@Override
            public void actionPerformed(ActionEvent e) {
                //table0.addMouseListener(new MouseAdapter() {
                    //@Override
                    //public void mouseClicked(MouseEvent e) {
                        int row    = table0.getSelectedRow();
                        int column = table2.getSelectedColumn();
                        int row1   = table1.getSelectedRow();
                        String TradeID = (String) table0.getValueAt(row, 0);
                        String SC_Label= (String) table1.getValueAt(row1, 1);
                        final String[] ShowItem = new String[1];
                        if (column==2 ) {// Check if the clicked column is the "ID" column
                            ShowItem[0] =  "pnl_index";}
                        else if (column==3){ShowItem[0]="delta";}
                        else if (column==4){ShowItem[0]="pv";}
                        else if (column==5){ShowItem[0]="settle";}
                        else if (column==6){ShowItem[0]="total_pnl";}
                        else if (column==7){ShowItem[0]="capital";}
                        else {ShowItem[0]=  "delta";}                           

                        //String ShowItem = "delta";
                        SwingUtilities.invokeLater(() -> {
                            TimeSeriesDataLoader TDL = new TimeSeriesDataLoader();
                            TDL.plot2(TradeID,ShowItem[0],SC_Label);});
                            //showEmbeddedTable(id);
                    //}
                //});

            }
        });

        rightClickMenu.add(PlotItem);

        return rightClickMenu;
    }

    public static void main(String[] args) {
        // Load the MySQL JDBC driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        
        // Create and display the GUI
        SwingUtilities.invokeLater(() -> new Report_PNLSC_withPlot());
    }
}
