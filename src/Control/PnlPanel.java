package Control;

import utility.ConfigManager;
import utility.MysqlConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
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

public class PnlPanel extends JPanel {
    private JButton loadButton;
    private JComboBox userCmb;
    private String dbSchema;
    private JComboBox accountCmb;
    private JTextField stField;
    private JTextField etField;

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

    private String currentData;
    private MysqlConnection conn;
    private List<String> listAccounts;
    private JFrame parentFrame;
    private String user_role;

    public PnlPanel(JFrame frame,String user_role) {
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
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,10,1));
        JLabel userlable = new JLabel("用户:");
        userCmb = new JComboBox();
        userCmb.setSize(200,20);
        InitUserCmb();

        JLabel accountlable = new JLabel("账户:");
        accountCmb = new JComboBox();
        accountCmb.setSize(200,20);
        accountCmb.addItem("ALL");

        JLabel stlable = new JLabel("Start:");
        stField = new JTextField(18);
        JLabel etlable = new JLabel("End:");
        etField = new JTextField(18);
        loadButton = new JButton("刷新风险报告");
        inputPanel.add(userlable);
        inputPanel.add(userCmb);
        inputPanel.add(accountlable);
        inputPanel.add(accountCmb);
//        inputPanel.add(stlable);
//        inputPanel.add(stField);
//        inputPanel.add(etlable);
//        inputPanel.add(etField);
        inputPanel.add(loadButton);
        constraints.gridwidth=GridBagConstraints.REMAINDER;    //结束行
        gbaglayout.setConstraints(inputPanel,constraints);
        add(inputPanel);
        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadButton.setText("Loading....");
                loadButton.setEnabled(false);
                System.out.println("Loading....");
                LoadPNLData();
                LoadPNLSummaryData();
                loadButton.setText("刷新风险报告");
                loadButton.setEnabled(true);
            }
        });
        loadButton.setText("Loading....");
        loadButton.setEnabled(false);

        //添加JTable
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
        JScrollPane scrollPanel0 = new JScrollPane(table0);
        JScrollPane scrollPanel1 = new JScrollPane(table1);
        JScrollPane scrollPanel2 = new JScrollPane(table2);
        JScrollPane scrollPanel3 = new JScrollPane(table3);
        JScrollPane scrollPanel4 = new JScrollPane(table4);
        JScrollPane scrollPanel5 = new JScrollPane(table5);

        constraints.weightx=0.8;    // 指定组件的分配区域
        constraints.weighty=1;
        constraints.gridwidth=1;
        MakePanel(scrollPanel0,this,gbaglayout,constraints);    //调用方法，添加按钮组件
        constraints.gridwidth=GridBagConstraints.REMAINDER;    //结束行
        constraints.weightx=0.4;
        MakePanel(scrollPanel1,this,gbaglayout,constraints);

        constraints.gridwidth=1;    //重新设置gridwidth的值
        MakePanel(scrollPanel2,this,gbaglayout,constraints);
        constraints.gridwidth=GridBagConstraints.REMAINDER;
        MakePanel(scrollPanel3,this,gbaglayout,constraints);

        constraints.gridwidth=1;
        MakePanel(scrollPanel4,this,gbaglayout,constraints);
        constraints.gridwidth=GridBagConstraints.REMAINDER;
        MakePanel(scrollPanel5,this,gbaglayout,constraints);
        constraints.gridwidth=1;

        //右键菜单
        table0.setComponentPopupMenu(createRightClickMenu());
    }

    public void InitData(){
        GetMaxDate();
        InitAccountCmb();
        stField.setText(currentData);
        etField.setText(currentData);
        LoadPNLData();
        LoadPNLSummaryData();
        loadButton.setText("刷新风险报告");
        loadButton.setEnabled(true);
    }

    private void  InitUserCmb(){
        List<String> userList = ConfigManager.GetConfigManager().getUserList(this.user_role,false);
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
                        LoadPNLData();
                        LoadPNLSummaryData();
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
                        LoadPNLData();
                        LoadPNLSummaryData();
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
        String query   = "SELECT MAX(trade_date) as max_date FROM "+ dbSchema +".pnltable";
        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null)
            return;

        try{
            java.sql.Date maxDate = null;
            if (resultSet.next()) {
                maxDate = resultSet.getDate("max_date");}
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
            currentData = formatter.format(maxDate);
            System.out.println(currentData);
        }catch(SQLException | NullPointerException e){
            System.out.println(e.getMessage());
        }
        finally {
            this.conn.ReleaseStatement();
        }
    }

    private void GetAccount(){
        listAccounts = new ArrayList<>();
        String query   = " SELECT distinct account FROM "+ dbSchema +".pnltable";
        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null)
            return;

        try{
            while (resultSet.next()) {
                listAccounts.add(resultSet.getString("account"));
            }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    //加载最新PNL数据
    private void LoadPNLData(){
        String account = accountCmb.getSelectedItem().toString();
        System.out.println(account + " " + dbSchema);
        String[] stringArray = {"账户", "合同编号", "日期", "类型", "策略", "合约", "价格", "昨日价格",
                "delta", "昨日delta", "现值", "昨日估值", "结算",
                "今日估值损益", "风险值VaR", "资金占用"};

        String columns  = "account,trade_id,trade_date, dealtype, strategy, contract, pnl_index,pnl_index1,delta,"
                +"delta1,pv,pv1,settle,total_pnl,var,capital  ";
        tableModel0.setRowCount(0);
        tableModel0.setColumnIdentifiers(stringArray);

        String query   = "SELECT "+columns+ " FROM " + dbSchema + ".pnltable where trade_date >= '" + currentData + "'";
        if(!account.equalsIgnoreCase("ALL")){
            query += " and account = '" + account + "'";
        }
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
                        row[i - 1] = String.format("%,.0f", resultSet.getObject(i)); //decimalFormat.format(rs.getObject(i));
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
    private void LoadPNLSummaryData() {
        String account = accountCmb.getSelectedItem().toString();
        System.out.println(account + " " + dbSchema);
        String query = "SELECT 'ALL' as account, sum(settle) as settle, sum(total_pnl) as pnl, sum(pv) as pv, " +
                "sum(var) as var,sum(capital) as capital " +
                " FROM " + dbSchema + ".pnltable where trade_date >= '" + currentData + "'";
        if(!account.equalsIgnoreCase("ALL")){
            query = "SELECT account, sum(settle) as settle, sum(total_pnl) as pnl, sum(pv) as pv, \n" +
                    "sum(var) as var,sum(capital) as capital \n" +
                    "FROM " + dbSchema + ".pnltable where trade_date >=  '" + currentData + "' and account = '" + account + "'";
        }
        String[] ColumnTitle = {"账户","本日现金收益", "本日盯市损益","存量期权估值","风险值VaR","资金占用"};
        String[] Title = {"项目","数值"};
        tableModel1.setRowCount(0);
        tableModel1.setColumnIdentifiers(Title);
        ResultSet resultSet = this.conn.Query(query);
        System.out.println(query);
        if (resultSet == null)
            return;
        try{
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            while (resultSet.next()) {
                Object[] row;
                for (int i = 1; i <= columnCount; i++) {
                    row = new Object[2];
                    row[0] = ColumnTitle[i-1];
                    row[1] = resultSet.getObject(i);
                    tableModel1.addRow(row);
                }
            }
            //数据显示格式化
            TableFormat(table1, Title.length,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    //加载TradeSettlement数据
    private void LoadTradeSettlement(String TradeID){
        tableModel2.setRowCount(0);
        String columns  = "date,strike,exc_volume,"
                + "non_exc_volume,unit_premium,daily_premium";
        String query  = "SELECT DISTINCT "+columns + " FROM tradesettlement where trade_id = '" + TradeID + "'";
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
            tableModel2.setColumnIdentifiers(columnNames);
            while (resultSet.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    if (resultSet.getObject(i) == null )
                        continue;
                    if ((columnTypes[i-1]=="DOUBLE"||columnTypes[i-1]=="DECIMAL" )){
                        row[i - 1] = String.format("%,.0f", resultSet.getObject(i)); //decimalFormat.format(rs.getObject(i));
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

    //加载TradeAccumlator数据
    private void LoadTradeAccumlator(String TradeID){
        String[] Title = {"Name","Value"};
        tableModel3.setRowCount(0);
        tableModel3.setColumnIdentifiers(Title);
        String columns = "trade_id,account,premium_type,"
                + "premium,trade_date,contract,"
                + "start_date,end_date,obs_days,deal_type,strike,"
                + "init_price,quantity,leverage";
        String query  = "SELECT DISTINCT "+columns+ " FROM trade_accumulator where trade_id = '"+TradeID+"'";
        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null)
            return;
        try{
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            String[] columnNames= new String[columnCount];
            String[] columnTypes= new String[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                columnNames[i-1]= metaData.getColumnName(i);
                columnTypes[i-1]= metaData.getColumnTypeName(i);
            }
            while (resultSet.next()) {
                Object[] row;
                for (int i = 1; i <= columnCount; i++) {
                    row = new Object[2];
                    row[0] = columnNames[i-1];
                    if (columnTypes[i-1]=="DOUBLE" && resultSet.getObject(i)!=null){
                        row[1] = String.format("%.0f", resultSet.getObject(i)); //decimalFormat.format(rs.getObject(i));
                    }
                    else{
                        row[1] = resultSet.getObject(i);
                    }
                    tableModel3.addRow(row);
                }
            }
            TableFormat(table3, Title.length,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    //加载TradeFuture数据
    private void LoadTradeFuture(String TradeID){
        String[] Title = {"Date","Instrument","Quantity","均价"};
        tableModel4.setRowCount(0);
        tableModel4.setColumnIdentifiers(Title);
        String query  = "SELECT DISTINCT account,date,strategy,instrument,"
                +   "price,quantity FROM trade_future where trade_id like '%"+TradeID+"%'";
        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null)
            return;
        try{
            ResultSetMetaData metaData= resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            String[] columnNames = new String[columnCount];
            String[] columnTypes = new String[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                columnNames[i-1]= metaData.getColumnName(i);
                columnTypes[i-1]= metaData.getColumnTypeName(i);
            }
            double sum1 = 0;
            double sum2 = 0;
            Date EndDate = null;
            String Instrument = null;
            while (resultSet.next()) {
                sum1 += resultSet.getDouble("price")*resultSet.getDouble("quantity");
                sum2 += resultSet.getDouble("quantity");
                EndDate    = resultSet.getDate("date");
                Instrument = resultSet.getString("instrument");
            }
            double wav = sum1/sum2;
            tableModel4.addRow(new Object[]{EndDate,Instrument,sum2, wav});
            TableFormat(table4, Title.length,true);
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    //加载OptionDelta
    private void LoadOptionDelta(String TradeID){
        tableModel5.setRowCount(0);
        String columns = "contract";
        String query = "SELECT " + columns+ ",sum(delta) as option_delta FROM pnltable where trade_date>='" + currentData + "' group by "+columns ;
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
                columnNames[i-1]= metaData.getColumnName(i);
                columnTypes[i-1]= metaData.getColumnTypeName(i);
            }
            tableModel5.setColumnIdentifiers(columnNames);
            while (resultSet.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    if (resultSet.getObject(i) == null )
                        continue;
                    if ((columnTypes[i-1]=="DOUBLE"||columnTypes[i-1]=="DECIMAL" )){
                        row[i - 1] = String.format("%,.0f", resultSet.getObject(i)); //decimalFormat.format(rs.getObject(i));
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
                tableModel5.addRow(row);
            }
            TableFormat(table5, columnCount,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    //Method to create a right-click (context) menu
    private JPopupMenu createRightClickMenu() {
        JPopupMenu rightClickMenu = new JPopupMenu();
        JMenuItem DetailItem = new JMenuItem("交易细节");
        JMenuItem PlotItem   = new JMenuItem("历史轨迹");
        JMenuItem pasteItem  = new JMenuItem("Paste");

        DetailItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row    = table0.getSelectedRow();
                int column = table0.getSelectedColumn();
                if (row < 0 || column < 0 || row >= table0.getRowCount() || column >= table0.getColumnCount() )
                    return;
                String tradeId = (String) table0.getValueAt(row, 1);
                System.out.println(tradeId);
                showEmbeddedTable(tradeId);
            }
        });

        PlotItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row    = table0.getSelectedRow();
                int column = table0.getSelectedColumn();
                if (row < 0 || column < 0 || row >= table0.getRowCount() || column >= table0.getColumnCount() )
                    return;
                String account = (String) table0.getValueAt(row, 0);
                String tradeID = (String) table0.getValueAt(row, 1);
                final String[] ShowItem = new String[1];
                if (column==13 ) {// Check if the clicked column is the "ID" column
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
                else {ShowItem[0]=  "delta";
                }

                SwingUtilities.invokeLater(() -> {
                    TimeSeriesDataLoader TDL = new TimeSeriesDataLoader();
                    TDL.plot(dbSchema,account,tradeID,ShowItem[0],conn);});
            }
        });

        pasteItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(null, "开发中...", "提示框", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        rightClickMenu.add(DetailItem);
        rightClickMenu.add(PlotItem);
        rightClickMenu.add(pasteItem);
        return rightClickMenu;
    }

    private void showEmbeddedTable(String TradeID) {
        LoadTradeSettlement(TradeID);
        LoadTradeAccumlator(TradeID);
        LoadTradeFuture(TradeID);
        LoadOptionDelta(TradeID);
    }

    //向JFrame中添加JScrollPane按钮
    public void MakePanel(JScrollPane pane,JPanel panel,GridBagLayout gridBagLayout,GridBagConstraints constraints) {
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
