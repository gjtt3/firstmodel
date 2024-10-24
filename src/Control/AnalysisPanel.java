package Control;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import utility.ConfigManager;
import utility.MysqlConnection;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.text.DecimalFormat;
import java.util.Comparator;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


public class AnalysisPanel extends javax.swing.JPanel {
    private JButton loadButton;
    private JComboBox userCmb;
    private String dbSchema;
    private JComboBox accountCmb;
    private JTextField stField;
    private JTextField etField;
    private JTextField dateField;


    private JPanel panel_CapitalFlow;
    private JPanel panel_Corr;
    private JTable table0;
    private JTable table1;
    private JTable table2;
    private JTable table4;

    private DefaultTableModel tableModel0;
    private DefaultTableModel tableModel1;
    private DefaultTableModel tableModel2;
    private DefaultTableModel tableModel4;

    private String currentDate;
    private MysqlConnection conn;
    private List<String> listAccounts;
    private JFrame parentFrame;
    private String user_role;

    public AnalysisPanel(JFrame frame,String user_role) {
        parentFrame = frame;
        this.user_role = user_role;
    }

    public void SetConn(MysqlConnection conn) {
        this.conn = conn;
    }

    public void InitUI(){
        GridBagLayout gbaglayout=new GridBagLayout();    //创建GridBagLayout布局管理器
        GridBagConstraints constraints=new GridBagConstraints();
        setLayout(gbaglayout);    //使用GridBagLayout布局管理器
        constraints.fill=GridBagConstraints.BOTH;    //组件填充显示区域
        constraints.weightx=0.0;    //恢复默认值
        constraints.gridwidth = GridBagConstraints.REMAINDER;    //结束行

        //添加输入框、按钮
        JLabel stlable = new JLabel("Start:");
        stField = new JTextField(18);
        JLabel etlable = new JLabel("End:");
        etField = new JTextField(18);
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,10,1));
        JLabel userlable = new JLabel("用户:");
        userCmb = new JComboBox();
        userCmb.setSize(200,20);
        InitUserCmb();

        JLabel datelable = new JLabel("日期:");
        dateField = new JTextField(18);

        JLabel accountlable = new JLabel("账户:");
        accountCmb = new JComboBox();
        accountCmb.setSize(200,20);
        accountCmb.addItem("ALL");
        loadButton = new JButton("刷新场景分析");
        inputPanel.add(userlable);
        inputPanel.add(userCmb);
        inputPanel.add(accountlable);
        inputPanel.add(accountCmb);
        inputPanel.add(loadButton);
        inputPanel.add(dateField);
        constraints.gridwidth=GridBagConstraints.REMAINDER;    //结束行
        gbaglayout.setConstraints(inputPanel,constraints);
        add(inputPanel);
        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadButton.setText("Loading....");
                loadButton.setEnabled(false);
                AssetSummary();
                AssetRanking(currentDate);
                loadButton.setText("刷新场景分析");
                loadButton.setEnabled(true);
            }
        });
        loadButton.setText("Loading....");
        loadButton.setEnabled(false);

        //添加JTable
        tableModel0 = new DefaultTableModel();
        tableModel1 = new DefaultTableModel();
        tableModel2 = new DefaultTableModel();
        tableModel4 = new DefaultTableModel();
        table0 = new JTable(tableModel0);
        table1 = new JTable(tableModel1);
        table2 = new JTable(tableModel2);
        table4 = new JTable(tableModel4);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel1);
        table1.setRowSorter(sorter);

        JScrollPane scrollPanel0 = new JScrollPane(table0);
        JScrollPane scrollPanel1 = new JScrollPane(table1);
        JScrollPane scrollPanel2 = new JScrollPane(table2);
        panel_CapitalFlow = new JPanel();
        panel_CapitalFlow.setBorder(BorderFactory.createEtchedBorder());
        panel_CapitalFlow.setLayout(new BoxLayout(panel_CapitalFlow, BoxLayout.Y_AXIS));
        JScrollPane scrollPanel4 = new JScrollPane(table4);
        panel_Corr = new JPanel();
        panel_Corr.setBorder(BorderFactory.createEtchedBorder());
        panel_Corr.setLayout(new BoxLayout(panel_Corr, BoxLayout.Y_AXIS));

        constraints.weightx=0.8;    // 指定组件的分配区域
        constraints.weighty=1;
        constraints.gridwidth=2;
        MakePanel(scrollPanel0,this,gbaglayout,constraints);    //调用方法，添加按钮组件
        constraints.gridwidth=GridBagConstraints.REMAINDER;    //结束行
        constraints.weightx=0.4;
        MakePanel(scrollPanel1,this,gbaglayout,constraints);
        constraints.gridwidth=2;    //重新设置gridwidth的值

        MakePanel(scrollPanel2,this,gbaglayout,constraints);
        constraints.gridwidth=GridBagConstraints.REMAINDER;
        MakeJPanel(panel_CapitalFlow,this,gbaglayout,constraints);
        constraints.gridwidth=2;

        MakePanel(scrollPanel4,this,gbaglayout,constraints);
        constraints.gridwidth=GridBagConstraints.REMAINDER;
        MakeJPanel(panel_Corr,this,gbaglayout,constraints);
        constraints.gridwidth=2;

        //右键菜单
        table0.setComponentPopupMenu(createRightClickPNLMenu());
        table1.setComponentPopupMenu(createRightClickSCMenuIII());        
        table2.setComponentPopupMenu(createRightClickSCMenu());
        table4.setComponentPopupMenu(createRightClickSCMenuII());
    }

    public void InitData(){
        GetMaxDate();
        InitAccountCmb();
        dateField.setText(currentDate);
        stField.setText(currentDate);
        etField.setText(currentDate);
        AssetSummary();
        AssetRanking(currentDate);
        loadButton.setText("刷新场景分析");
        loadButton.setEnabled(true);
    }

    private void  InitUserCmb(){
        List<String> userList = ConfigManager.GetConfigManager().getUserList(this.user_role);
        for (int i = 0; i < userList.size(); i++){
            userCmb.addItem(userList.get(i));
        }

        dbSchema = ConfigManager.GetConfigManager().dbUserMap.get(userCmb.getSelectedItem().toString());
        userCmb.addItemListener(new ItemListener(){
            public void itemStateChanged(ItemEvent event) {
                switch (event.getStateChange()){
                    case ItemEvent.SELECTED:
                        System.out.println("选中" + event.getItem());
                        dbSchema = ConfigManager.GetConfigManager().dbUserMap.get(userCmb.getSelectedItem().toString());
                        GetMaxDate();
                        InitAccountCmb();
                        AssetSummary();
                        AssetRanking(currentDate);
                        break;
                    case ItemEvent.DESELECTED:
                        //System.out.println("取消选中"+event.getItem());
                        break;
                }
            }
        });
    }

    private void InitAccountCmb() {
        accountCmb.removeAllItems();
        GetAccount();
        accountCmb.addItem("ALL");
        for (int i = 0; i < listAccounts.size();i++){
            accountCmb.addItem(listAccounts.get(i));
        }

        accountCmb.addItemListener(new ItemListener(){
            public void itemStateChanged(ItemEvent event) {
                switch (event.getStateChange()){
                    case ItemEvent.SELECTED:
                        System.out.println("选中" + event.getItem());
                        AssetSummary();
                        AssetRanking(currentDate);
                        break;
                    case ItemEvent.DESELECTED:
                        //System.out.println("取消选中"+event.getItem());
                        break;
                }
            }
        });

    }

    //获取PNL表中最大日期
    private void GetMaxDate() {
        String query = "SELECT MAX(Date) as max_date FROM "+ dbSchema +".markcap2";
        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null)
            return;
        try{
            java.sql.Date maxDate = null;
            if (resultSet.next()) {
                maxDate = resultSet.getDate("max_date");}
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
            currentDate = formatter.format(maxDate);
            System.out.println(currentDate);
        }catch(SQLException | NullPointerException e){
            System.out.println(e.getMessage());
        }
        finally {
            this.conn.ReleaseStatement();
        }
    }

    private void GetAccount(){
        listAccounts = new ArrayList<>();
        String query   = " SELECT distinct Asset FROM "+ dbSchema +".markcap2";
        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null)
            return;
        try{
            while (resultSet.next()) {
                listAccounts.add(resultSet.getString("Asset"));
            }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    //加载最新PNL数据
    private void AssetSummary(){
        String account = accountCmb.getSelectedItem().toString();
        System.out.println(account + " " + dbSchema);
        String[] stringArray = {"品种", "交易所", "日期", "多空指标", "指数价格", "仓位", "市值", "相关性"};
        tableModel0.setRowCount(0);
        tableModel0.setColumnIdentifiers(stringArray);
        String columns  = "Asset,Exchange,Date,Indicator,Price,OI,markcap,Jing_Corr";

        String query   = "SELECT "+columns+ " FROM "+ dbSchema +".markcap2 where Date >= '" + currentDate + "'";
        //if(!account.equalsIgnoreCase("ALL")){
        //    query += " and account = '" + account + "'";
        //}
        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null)
            return;
        try{
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            String[] columnNames = new String[columnCount];
            String[] columnTypes = new String[columnCount];

            for (int i = 1; i <= columnCount; i++) {
                columnNames[i-1] = metaData.getColumnName(i);
                columnTypes[i-1] = metaData.getColumnTypeName(i);
            }
            // Load new data
            while (resultSet.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    if (resultSet.getObject(i) == null )
                        continue;
                    if ((columnTypes[i-1]=="DOUBLE"||columnTypes[i-1]=="DECIMAL" )){
                        row[i - 1] = Integer.parseInt(String.format("%.0f", resultSet.getObject(i))); //decimalFormat.format(rs.getObject(i));
                    }
                    else if ((columnTypes[i-1]=="DATETIME" )){
                        Date tmpDate = resultSet.getDate(columnNames[i-1]);
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                        String formattedDate = dateFormat.format(tmpDate);
                        row[i - 1] = formattedDate;
                    }
                    else{
                        row[i - 1] = resultSet.getObject(i).toString();
                    }
                }
                tableModel0.addRow(row);
            }
            //数据显示格式化
            TableFormat(table0, columnCount,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    //加载最新PNL汇总数据
    private void AssetRanking(String StartDate) {
        String account = accountCmb.getSelectedItem().toString();
        System.out.println(account + " " + dbSchema);
//      String query = "SELECT DISTINCT Asset FROM "+ dbSchema +".markcap2";;
        String StartDate_str = StartDate;//"2024-09-01";//currentDate;

        String query  = "SELECT Asset, avg(Indicator)*100 as Indicator,avg(Jing_Corr) as mean_Jing, sum(dPrice) as dPrice,"+
                " sum(dOI) as dOI,sum(Volume) as sum_Volume,sum(dOI)/avg(OI)*100 as pct_dOI,"+
                " sum(dOI*Price) as CapFlow FROM "+ dbSchema +".markcap2 " +
                " where Date>='"+StartDate_str+"' GROUP BY Asset ORDER BY Indicator";

        String[] Title = {"品种","多空指标","相关性","价变","仓变(千)","交易量(百万)","仓变幅度","资金进出(千元)"};
        tableModel1.setRowCount(0);
        tableModel1.setColumnIdentifiers(Title);
        ResultSet resultSet = this.conn.Query(query);
        System.out.println(query);
        if (resultSet == null)
            return;
        try{
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            Object[] row    = new Object[columnCount];
            String[] columnTypes = new String[columnCount];
            String[] columnNames = new String[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                columnNames[i-1] = metaData.getColumnName(i);
                columnTypes[i-1] = metaData.getColumnTypeName(i);
            }
            while (resultSet.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    //row = new Object[2];
                    //row[0] = rowIndex;
                    row[i-1] = resultSet.getObject(i);
                    if ((columnTypes[i-1]=="DOUBLE"||columnTypes[i-1]=="DECIMAL" )){
                        row[i-1] = Integer.parseInt(String.format("%.0f", resultSet.getObject(i)));
                    }

                }
                tableModel1.addRow(row);
                //rowIndex++;
            }
            //数据显示格式化
            TableFormat(table1, Title.length,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    private ResultSet ExtractHistData(String Asset, String StartDate){
        //SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        String StartDate_str = StartDate; //formatter.format(StartDate);
        String query  = "SELECT sum(dPrice) as dPrice,sum(dOI) as dOI,sum(Volume) as sum_Volume,"+
                " avg(Jing_Corr) as avg_Jing_corr,avg(Lynn_Corr) as avg_Lynn_corr," +
                " sum(dOI*Price) as sum_CapFlow"+
                " FROM "+ dbSchema +".markcap2 " +
                " where Asset = '" + Asset + "' and Date>='"+StartDate_str+"'";
        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        return resultSet;
    }

    //TODO:目前场景分析只有累计期权有
    private void LoadPnlScData(String Asset){
        tableModel2.setRowCount(0);
        String columns  = "Asset,Exchange,Date,Price,OI,markcap,Jing_Corr";
        String query  = "SELECT Asset,Exchange,Date,Price,OI,dOI,Volume,Indicator*100 as Indicator,markcap,Jing_Corr," +
                " dOI*Price as CapitalFlow, Character1 as p_value1,Character2 as p_value2"+
                " FROM "+ dbSchema +".markcap2 " +
                " where Asset = '" + Asset + "' and Date>'2020-01-01'";
        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        //String date1 = "2020-12-31";//currentDate ;//.minusDays(7);
        //ResultSet resultSet = ExtractHistData(Asset,date1);
        if (resultSet == null)
            return;
        try{
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            String[] columnNames = new String[columnCount];
            String[] columnTypes = new String[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                columnNames[i-1] = metaData.getColumnName(i);
                columnTypes[i-1] = metaData.getColumnTypeName(i);
            }
            tableModel2.setColumnIdentifiers(columnNames);
            while (resultSet.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    if (resultSet.getObject(i) == null )
                        continue;
                    if ((columnTypes[i-1]=="DOUBLE"||columnTypes[i-1]=="DECIMAL" )){
                        row[i - 1] = Integer.parseInt(String.format("%.0f", resultSet.getObject(i)));
                    }
                    else if ((columnTypes[i-1]=="DATETIME" )){
                        Date tmpDate = resultSet.getDate(columnNames[i-1]);
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                        String formattedDate = dateFormat.format(tmpDate);
                        row[i - 1] = formattedDate;
                    }
                    else{
                        row[i - 1] = resultSet.getObject(i).toString();
                    }
                }
                tableModel2.addRow(row);
            }
            TableFormat(table2, columnCount,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    private void GenerateSummary(String Asset){
        tableModel4.setRowCount(0);
        //String columns  = "Asset,Exchange,Date,Price,OI,markcap2,Jing_Corr";
        //String query  = "SELECT Asset,Exchange,Date,Price,OI,dOI,Volume,markcap,Jing_Corr," +
        //        " dOI*Price as CapitalFlow, Character1 as p_value1,Character2 as p_value2"+
        //        " FROM "+ dbSchema +".markcap2 " +
        //        " where Asset = '" + Asset + "' and Date>'2020-01-01'";
        //System.out.println(query);
        //ResultSet resultSet = this.conn.Query(query);
        String[] date = new String[10];
        Vector<ResultSet> ResultAGG = new Vector<>();
        date[0] = "2024-10-07";//currentDate ;//.minusDays(7);
        date[1] = "2024-09-30";//currentDate ;//.minusDays(7);
        date[2] = "2024-09-23";//currentDate ;//.minusDays(7);
        date[3] = "2024-09-15";
        date[4] = "2024-09-01";
        date[5] = "2024-08-01";        
        date[6] = "2024-07-01";        
        date[7] = "2024-06-01"; 
        date[8] = "2024-05-01";        
        date[9] = "2024-04-01";         
              
        for (int i =0;i<=9;i++){
            ResultSet tmpResult = ExtractHistData(Asset,date[i]);
            ResultAGG.add(tmpResult);
        }
        //ResultSet resultSet = ExtractHistData(Asset,date[0]);
        for (int j = 1;j<=9;j++){
            ResultSet tmpResult = ResultAGG.get(j-1);
            if (tmpResult == null)
                return;
            try{
                ResultSetMetaData metaData = tmpResult.getMetaData();
                int columnCount = metaData.getColumnCount();
                String[] columnNames = new String[columnCount+1];
                String[] columnTypes = new String[columnCount+1];
                columnNames[0] = "StartDate";
                columnTypes[0] = "String";
                for (int i = 1; i <= columnCount; i++) {
                    columnNames[i] = metaData.getColumnName(i);
                    columnTypes[i] = metaData.getColumnTypeName(i);
                }
                tableModel4.setColumnIdentifiers(columnNames);
                while (tmpResult.next()) {
                    Object[] row = new Object[columnCount+1];
                    row[0] = date[j-1];

                    for (int i = 1; i <= columnCount; i++) {
                        if (tmpResult.getObject(i) == null )
                            continue;
                        if ((columnTypes[i]=="DOUBLE"||columnTypes[i]=="DECIMAL" )){
                            row[i] = Integer.parseInt(String.format("%.0f", tmpResult.getObject(i)));
                        }
                        else if ((columnTypes[i]=="DATETIME" )){
                            Date tmpDate = tmpResult.getDate(columnNames[i]);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                            String formattedDate = dateFormat.format(tmpDate);
                            row[i] = formattedDate;
                        }
                        else{
                            row[i] = tmpResult.getObject(i).toString();
                        }
                    }
                    tableModel4.addRow(row);
                }
                TableFormat(table4, columnCount+1,true);
            }catch(SQLException e){
                System.out.println(e.getMessage());
            }finally {
                this.conn.ReleaseStatement();
            }}
    }

    private JPopupMenu createRightClickPNLMenu() {
        //Create the popup menu
        JPopupMenu rightClickMenu = new JPopupMenu();
        //Create menu items
        JMenuItem DetailItem = new JMenuItem("历史持仓交易细节");
        JMenuItem HistItemI  = new JMenuItem("历史轨迹");
        JMenuItem HistItemII = new JMenuItem("历史持仓变化");
        //Add action listeners to menu items
        DetailItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table0.getSelectedRow();
                //int selectedRow1= table1.getSelectedRow();
                if (selectedRow >= 0){// && selectedRow1 >= 0) {
                    String asset = (String) table0.getValueAt(selectedRow, 0);
//                    String sc_label   = (String) table1.getValueAt(selectedRow1, 1);
//                    System.out.println(selectedId + "  " + sc_label);
                    showEmbeddedTable(asset);
                    GenerateSummary(asset);
                }else{
                    JOptionPane.showMessageDialog(null, "请选择场景", "提示框", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        HistItemI.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row    = table0.getSelectedRow();
                int column = table0.getSelectedColumn();
                String account = (String) table0.getValueAt(row, 0);
                String TradeID = (String) table0.getValueAt(row, 1);
                final String[] ShowItem = new String[1];
                if (column==13 ) {
                    ShowItem[0] =  "total_pnl";
                }
                else if (column==12){
                    ShowItem[0] =  "settle";
                }
                else if (column ==10){
                    ShowItem[0] =  "pv";
                }
                else if (column ==15){
                    ShowItem[0]  =  "capital";
                }
                else {
                    ShowItem[0]=  "delta";
                }

                SwingUtilities.invokeLater(() -> {
                    TimeSeriesDataLoader TDL = new TimeSeriesDataLoader();
                    TDL.plot(dbSchema,account,TradeID,ShowItem[0],conn);
                });
            }
        });

        HistItemII.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table0.getSelectedRow();
                //int selectedRow1= table1.getSelectedRow();
                if (selectedRow >= 0){// && selectedRow1 >= 0) {
                    String asset = (String) table0.getValueAt(selectedRow, 0);
//                    String sc_label   = (String) table1.getValueAt(selectedRow1, 1);
//                    System.out.println(selectedId + "  " + sc_label);
                    GenerateSummary(asset);
                }else{
                    JOptionPane.showMessageDialog(null, "请选择场景", "提示框", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        // Add menu items to the popup menu
        rightClickMenu.add(DetailItem);
        rightClickMenu.add(HistItemI);
        rightClickMenu.add(HistItemII);
        return rightClickMenu;
    }

    private JPopupMenu createRightClickSCMenu() {
        JPopupMenu rightClickMenu = new JPopupMenu();
        JMenuItem PlotItem   = new JMenuItem("历史轨迹");

        PlotItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String StartDate = dateField.getText().toString();
                int row    = table2.getSelectedRow();
                int column = table2.getSelectedColumn();
                String Asset   = (String) table2.getValueAt(row, 0);
//                String SC_Label= (String) table2.getValueAt(row, 5);
                final String[] ShowItem = new String[1];
                if (column==3 )
                    ShowItem[0] = "Price";
                else if (column==4)
                    ShowItem[0]="OI";
                else if (column==5)
                    ShowItem[0]="dOI";
                else if (column==6)
                    ShowItem[0]="Volume";
                else if (column==7)
                    ShowItem[0]="Indicator";
                else if (column==8)
                    ShowItem[0]="markcap";
                else if (column==9)
                    ShowItem[0]="Jing_Corr";
                else if (column==10)
                    ShowItem[0]="CapitalFlow";

                SwingUtilities.invokeLater(() -> {
                    panel_CapitalFlow.removeAll();
                    panel_Corr.removeAll();
                    TimeSeriesDataLoader TDL = new TimeSeriesDataLoader();
                    List<ChartPanel> chartPanels = TDL.plotmarkcap_ChartPanel(dbSchema,Asset,ShowItem[0],StartDate,conn);
                    if (chartPanels.size()>0){
                        panel_CapitalFlow.add(chartPanels.get(0));
                        panel_Corr.add(chartPanels.get(1));
                    }
                    parentFrame.setVisible(true);
                    //TDL.plotmarkcap(dbSchema,Asset,ShowItem[0],conn);
                });
            }
        });
        rightClickMenu.add(PlotItem);
        return rightClickMenu;
    }

    private JPopupMenu createRightClickSCMenuII() {
        JPopupMenu rightClickMenu = new JPopupMenu();
        JMenuItem PlotItem   = new JMenuItem("品种排行");

        PlotItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row    = table4.getSelectedRow();
                String StartDate   = (String) table4.getValueAt(row, 0);
                AssetRanking(StartDate);
            }
        });
        rightClickMenu.add(PlotItem);
        return rightClickMenu;
    }

    private JPopupMenu createRightClickSCMenuIII() {
        JPopupMenu rightClickMenu = new JPopupMenu();
        JMenuItem PlotItem   = new JMenuItem("品种排行");

        //PlotItem.addActionListener(new ActionListener() {
        //    public void actionPerformed(ActionEvent e) {
        table1.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                String StartDate = "2020-01-01"; //dateField.getText().toString();
                int row        = table1.getSelectedRow();
                String Asset   = (String) table1.getValueAt(row, 0);
                SwingUtilities.invokeLater(() -> {
                    panel_CapitalFlow.removeAll();
                    panel_Corr.removeAll();
                    TimeSeriesDataLoader TDL = new TimeSeriesDataLoader();
                    String ShowItem0 = "OI";
                    List<ChartPanel> chartPanels = TDL.plotmarkcap_ChartPanel(dbSchema,Asset,ShowItem0,StartDate,conn);
                    if (chartPanels.size()>0){
                        panel_CapitalFlow.add(chartPanels.get(0));
                        panel_Corr.add(chartPanels.get(1));
                    }
                    parentFrame.setVisible(true);
                    //TDL.plotmarkcap(dbSchema,Asset,ShowItem[0],conn);
            });

            }
        });
        rightClickMenu.add(PlotItem);
        return rightClickMenu;
    }

    private void showEmbeddedTable(String Asset) {
        LoadPnlScData(Asset);
    }

    //向JFrame中添加JScrollPane按钮
    public void MakePanel(JScrollPane pane,JPanel panel,GridBagLayout gridBagLayout,GridBagConstraints constraints) {
        gridBagLayout.setConstraints(pane,constraints);
        panel.add(pane);
    }

    //向JFrame中添加JPane按钮
    public void MakeJPanel(JPanel pane,JPanel panel,GridBagLayout gridBagLayout,GridBagConstraints constraints) {
        gridBagLayout.setConstraints(pane,constraints);
        panel.add(pane);
    }

    private void TableFormat(JTable table, int columnCount,boolean hasTitle){
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 1; i <= columnCount; i++) {
            if(hasTitle &&  i == 1){
                table.getColumnModel().getColumn(i-1).setCellRenderer(centerRenderer);
                continue;
            }
            table.getColumnModel().getColumn(i-1).setCellRenderer(rightRenderer); // Age column
        }
    }
}
