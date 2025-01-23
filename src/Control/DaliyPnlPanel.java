package Control;

import CombineTest.CombineColumnRender;
import CombineTest.CombineData;
import CombineTest.CombineTable;
import utility.ConfigManager;
import utility.ExcelExporter;
import utility.MysqlConnection;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.File;
import java.io.IOException;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class DaliyPnlPanel extends JPanel {
    private GridBagLayout gbaglayout;
    private GridBagConstraints constraints;
    private JComboBox userCmb;
    private String dbSchema;
    private JComboBox accountCmb;
    private JTextField dateField;
    private JButton loadButton;

    private CombineTable tableCombine;
    private DefaultTableModel tableModelCombine;

    private JTable tableProduct;
    private DefaultTableModel tableModelProduct;

    private JTable tableDetail;
    private DefaultTableModel tableModelDetail;

    private JTable tableSum;
    private DefaultTableModel tableModelSum;

    private String currentData;
    private MysqlConnection conn;
    private List<String> listAccounts;

    private JFrame parentFrame;
    private String user_role;

    public DaliyPnlPanel(JFrame frame,String user_role) {
        parentFrame = frame;
        this.user_role = user_role;
    }

    public void SetConn(MysqlConnection conn) {
        this.conn = conn;
    }

    public void InitUI(){
        gbaglayout=new GridBagLayout();    //创建GridBagLayout布局管理器
        constraints=new GridBagConstraints();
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

        JLabel datelable = new JLabel("日期:");
        dateField = new JTextField(18);
        loadButton = new JButton("刷新损益");

        inputPanel.add(userlable);
        inputPanel.add(userCmb);
        inputPanel.add(accountlable);
        inputPanel.add(accountCmb);
        inputPanel.add(datelable);
        inputPanel.add(dateField);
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
                LoadCombineDaliyPNLData();
                LoadProductDaliyPNLData();
                LoadPSumPNLData();
                loadButton.setText("刷新损益");
                loadButton.setEnabled(true);
            }
        });
        loadButton.setText("Loading....");
        loadButton.setEnabled(false);

        tableModelCombine = new DefaultTableModel();
        tableModelProduct = new DefaultTableModel();
        tableModelDetail = new DefaultTableModel();
        tableModelSum = new DefaultTableModel();

        tableCombine = new CombineTable(tableModelCombine);
        tableProduct = new JTable(tableModelProduct);
        tableDetail = new JTable(tableModelDetail);
        tableSum = new JTable(tableModelSum);

        JScrollPane scrollPanel0 = new JScrollPane(tableCombine);
        JScrollPane scrollPanel01 = new JScrollPane(tableProduct);
        JScrollPane scrollPanel1 = new JScrollPane(tableDetail);
        JScrollPane scrollPanel11 = new JScrollPane(tableSum);

        constraints.weightx=0.7;    // 指定组件的分配区域
        constraints.weighty=1;
        constraints.gridwidth=2;
        MakePanel(scrollPanel0,this,gbaglayout,constraints);
        constraints.gridwidth=GridBagConstraints.REMAINDER;    //结束行
        constraints.weightx=0.3;
        MakePanel(scrollPanel01,this,gbaglayout,constraints);

        constraints.gridwidth=1;
        MakePanel(scrollPanel1,this,gbaglayout,constraints);
        constraints.gridwidth=GridBagConstraints.REMAINDER;
        MakePanel(scrollPanel11,this,gbaglayout,constraints);
        constraints.gridwidth=1;
        //右键菜单
        tableCombine.setComponentPopupMenu(createRightClickMenu());
    }

    public void InitData(){
        GetMaxDate();
        InitAccountCmb();
        dateField.setText(currentData);
        LoadCombineDaliyPNLData();
        LoadProductDaliyPNLData();
        LoadPSumPNLData();
        loadButton.setText("刷新损益");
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
                        LoadCombineDaliyPNLData();
                        LoadProductDaliyPNLData();
                        LoadPSumPNLData();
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
        if(this.user_role.equals(ConfigManager.GetConfigManager().getLMFinanceRole()))
        {
            accountCmb.addItem(ConfigManager.GetConfigManager().getLMFinanceAccount());
        }else{
            GetAccount();
            accountCmb.addItem("ALL");
            for (int i = 0; i < listAccounts.size();i++){
                accountCmb.addItem(listAccounts.get(i));
            }
        }
        accountCmb.addItemListener(new ItemListener(){
            public void itemStateChanged(ItemEvent event) {
                switch (event.getStateChange()){
                    case ItemEvent.SELECTED:
                        System.out.println("选中" + event.getItem());
                        LoadCombineDaliyPNLData();
                        LoadProductDaliyPNLData();
                        LoadPSumPNLData();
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
        ResultSet resultSet = this.conn.Query(query);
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
    private void LoadCombineDaliyPNLData(){
        String date = dateField.getText().toString();
        String account = accountCmb.getSelectedItem().toString();
        System.out.println(date);
        String[] stringArray = {"日期", "账户", "策略", "合约", "当日损益",  "delta",  "昨日delta", "价格", "昨日价格","入场价","资金占用","累计损益"};
        String query = "";
        if(!account.equalsIgnoreCase("ALL")){
            query = "select * from ((select trade_date,account,strategy,contract,sum(total_pnl) as total_pnl,\n" +
                    "cast(sum(delta) as DECIMAL(18,2)) as delta,cast(sum(delta1) as DECIMAL(18,2)) as delta1,\n" +
                    "cast(avg(pnl_index) as DECIMAL(18,2)) as pnl_index,cast(avg(pnl_index1) as DECIMAL(18,2)) as pnl_index1,\n" +
                    "cast(avg(entry_price) as DECIMAL(18,2)) as entry_price,sum(capital) as capital,\n" +
                    "if(strategy <> if(isnull(LAG(strategy) over(order by trade_date,account,strategy,contract)),'',LAG(strategy) over(order by trade_date,account,strategy,contract)),\n" +
                    "cast((select sum(total_pnl) from "+ dbSchema +".pnltable as sub\n" +
                    "where left(trade_date,10) <= '"+ date +"' \n" +
                    "and sub.account = main.account and sub.strategy = main.strategy \n" +
                    "group by account,strategy) as DECIMAL(18,2)),'')  as sum_pnl\n" +
                    "from "+ dbSchema +".pnltable as main \n" +
                    "where left(trade_date,10) = '"+ date +"' and account = '"+ account +"' \n" +
                    "group by trade_date,account,strategy,contract)\n" +
                    "union \n" +
                    "(select '' as trade_date,'总计' as account,'' as strategy,'' as contract,sum(total_pnl) as total_pnl,\n" +
                    "'' as delta,'' as delta1,'' as pnl_index,'' as pnl_index1,'' as entry_price,sum(capital) as capital ,\n" +
                    "cast((select sum(total_pnl) from "+ dbSchema +".pnltable as sub\n" +
                    "where left(trade_date,10) <= '"+ date +"' \n" +
                    "and sub.account = main.account group by account) as DECIMAL(18,2))  as sum_pnl\n" +
                    "from "+ dbSchema +".pnltable as main \n" +
                    "where left(trade_date,10) = '"+ date +"' and account = '"+ account +"'\n" +
                    "group by trade_date)) as subquery\n" +
                    "order by trade_date,account,strategy,contract;";
        }else{
            query   = "select * from ((select trade_date,account,strategy,contract,sum(total_pnl) as total_pnl,\n" +
                    "cast(sum(delta) as DECIMAL(18,2)) as delta,cast(sum(delta1) as DECIMAL(18,2)) as delta1,\n" +
                    "cast(avg(pnl_index) as DECIMAL(18,2)) as pnl_index,cast(avg(pnl_index1) as DECIMAL(18,2)) as pnl_index1,\n" +
                    "cast(avg(entry_price) as DECIMAL(18,2)) as entry_price,sum(capital) as capital,\n" +
                    "if(strategy <> if(isnull(LAG(strategy) over(order by trade_date,account,strategy,contract)),'',LAG(strategy) over(order by trade_date,account,strategy,contract)),\n" +
                    "cast((select sum(total_pnl) from "+ dbSchema +".pnltable as sub\n" +
                    "where left(trade_date,10) <= '"+ date + "' \n" +
                    "and sub.account = main.account and sub.strategy = main.strategy \n" +
                    "group by account,strategy) as DECIMAL(18,2)) ,'')  as sum_pnl\n" +
                    "from "+ dbSchema +".pnltable as main where left(trade_date,10) = '"+ date + "' group by trade_date,account,strategy,contract) \n" +
                    "union\n" +
                    "(select '' as trade_date,'总计' as account,'' as strategy,'' as contract,sum(total_pnl) as total_pnl,\n" +
                    "'' as delta,'' as delta1,'' as pnl_index,'' as pnl_index1,'' as entry_price,sum(capital) as capital,\n" +
                    "'' as sum_pnl\n" +
                    "from "+ dbSchema +".pnltable where left(trade_date,10) = '"+ date + "' \n" +
                    "group by trade_date)) as subquery\n" +
                    "order by trade_date,account,strategy,contract";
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
            List<String[]> data = new ArrayList<String[]>();
            int rowIndex = 0;
            while (resultSet.next()) {
                rowIndex++;
                String[] dataRow = new String[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    if (resultSet.getObject(i) == null )
                        continue;
                    if ((columnTypes[i-1]=="DOUBLE"||columnTypes[i-1]=="DECIMAL" )){
                        dataRow[i - 1] = String.format("%,.0f", resultSet.getObject(i)); //decimalFormat.format(rs.getObject(i));
                    }
                    else if ((columnTypes[i-1]=="DATETIME" )){
                        Date tmpDate = resultSet.getDate(columnNames[i-1]);
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                        String formattedDate = dateFormat.format(tmpDate);
                        dataRow[i - 1] = formattedDate;
                    }
                    else{
                        dataRow[i - 1] = resultSet.getObject(i).toString();
                    }
                }
                data.add(dataRow);
            }
            CombineData combineData = new CombineData(data.toArray(new String[rowIndex][]), 0, 1, 2, 3);
            tableModelCombine.setDataVector(data.toArray(new String[rowIndex][]), stringArray);
            tableCombine.setCombineData(combineData);
            tableCombine.setCellSelectionEnabled(true);
            //数据显示格式化
            TableFormat(tableCombine, columnCount,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    private void LoadProductDaliyPNLData(){
        tableModelProduct.setRowCount(0);
        String date = dateField.getText().toString();
        String account = accountCmb.getSelectedItem().toString();
        System.out.println(date);
        String[] stringArray = {"日期", "品种", "持仓", "资金占用", "今日收益"};
        String query = "";
        if(!account.equalsIgnoreCase("ALL")){
            query   ="select * from ((select trade_date,UPPER(asset) as asset,\n" +
                    "cast(sum(delta) as DECIMAL(18,2)) as delta,sum(capital) as capital ,sum(total_pnl) as total_pnl \n" +
                    "from "+ dbSchema +".pnltable where left(trade_date,10) = '"+ date +"' and account = '"+ account +"' group by trade_date,asset) \n" +
                    "union \n" +
                    "(select '' as trade_date,'总计' as asset,'' as delta,sum(capital) as capital ,sum(total_pnl) as total_pnl\n" +
                    "from "+ dbSchema +".pnltable where left(trade_date,10) = '"+ date +"' and account = '"+ account +"' \n" +
                    "group by trade_date)) as subquery \n" +
                    "order by trade_date,asset";
        }else{
            query   = "select * from ((select trade_date,UPPER(asset) as asset,\n" +
                    "cast(sum(delta) as DECIMAL(18,2)) as delta,sum(capital) as capital ,sum(total_pnl) as total_pnl \n" +
                    "from "+ dbSchema +".pnltable where left(trade_date,10) = '"+ date +"' group by trade_date,asset) \n" +
                    "union\n" +
                    "(select '' as trade_date,'总计' as asset,'' as delta,sum(capital) as capital ,sum(total_pnl) as total_pnl\n" +
                    "from "+ dbSchema +".pnltable where left(trade_date,10) = '"+ date +"' \n" +
                    "group by trade_date)) as subquery \n" +
                    "order by trade_date,asset";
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

            tableModelProduct.setColumnIdentifiers(stringArray);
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
                tableModelProduct.addRow(row);
            }
            TableFormat(tableProduct, columnCount,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    private void LoadDaliyPNLDetail(String datetime,String account,String strategy,String contract){
        tableModelDetail.setRowCount(0);
        String[] stringArray = {"日期", "账户", "策略", "合约", "合同编号", "当日损益",  "delta",  "昨日delta", "价格", "昨日价格","入场价","资金占用"};
        String query  = "select trade_date,account,strategy,contract,trade_id, \n" +
                "total_pnl,delta, delta1,pnl_index, pnl_index1,entry_price, capital  \n" +
                "from "+ dbSchema +".pnltable where \n" +
                "trade_date= '"+ datetime +"' and account = '"+ account +"'\n" +
                " and strategy = '"+ strategy +"' and contract = '" + contract + "'";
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
            tableModelDetail.setColumnIdentifiers(stringArray);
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
                tableModelDetail.addRow(row);
            }
            TableFormat(tableDetail, columnCount,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    private void LoadPSumPNLData(){
        tableModelSum.setRowCount(0);
        String date = dateField.getText().toString();
        String account = accountCmb.getSelectedItem().toString();
        System.out.println(date);
        String[] stringArray = {"日期", "账户", "损益"};
        String query = "";
        if(!account.equalsIgnoreCase("ALL")){
            query   = "select trade_date,account,sum_pnl from ((select '汇总' as trade_date,'' as account,cast(sum(total_pnl) as DECIMAL(18,2)) as sum_pnl from "+ dbSchema +".pnltable \n" +
                    "where left(trade_date,10) <= '"+ date +"' and account = '"+ account +"'   )\n" +
                    "union\n" +
                    "(select left(trade_date,10) as trade_date,account,cast(sum(total_pnl) as DECIMAL(18,2)) as sum_pnl  from "+ dbSchema +".pnltable \n" +
                    "where left(trade_date,10) <= '"+ date +"' and account = '"+ account +"'   \n" +
                    "group by trade_date,account)) as sum\n" +
                    "order by trade_date desc";
        }else{
            query   = "select trade_date,account,sum_pnl from ((select '汇总' as trade_date,'' as account,cast(sum(total_pnl) as DECIMAL(18,2)) as sum_pnl \n" +
                    "from "+ dbSchema +".pnltable \n" +
                    "where left(trade_date,10) <= '"+ date +"')\n" +
                    "union\n" +
                    "(select left(trade_date,10) as trade_date,account,cast(sum(total_pnl) as DECIMAL(18,2)) as sum_pnl  from "+ dbSchema +".pnltable \n" +
                    "where left(trade_date,10) <= '"+ date +"'  \n" +
                    "group by trade_date,account)) as sum\n" +
                    "order by trade_date desc";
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

            tableModelSum.setColumnIdentifiers(stringArray);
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
                tableModelSum.addRow(row);
            }
            TableFormat(tableSum, columnCount,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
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

    //Method to create a right-click (context) menu
    private JPopupMenu createRightClickMenu() {
        JPopupMenu rightClickMenu = new JPopupMenu();
        JMenuItem DetailItem = new JMenuItem("交易细节");
        JMenuItem ExportItem  = new JMenuItem("导出");

        DetailItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row    = tableCombine.getSelectedRow();
                int column = tableCombine.getSelectedColumn();
                if (row < 0 || column < 3 || row >= tableCombine.getRowCount() || column >= tableCombine.getColumnCount() )
                    return;
                String datetime = (String) tableCombine.getValueAt(row, 0);
                String account = (String) tableCombine.getValueAt(row, 1);
                String strategy = (String) tableCombine.getValueAt(row, 2);
                String contract = (String) tableCombine.getValueAt(row, 3);
                System.out.println(datetime + " "  + account + " "  + strategy + " " + contract );
                showEmbeddedTable(datetime,account,strategy,contract);
            }
        });

        ExportItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                FileDialog fd = new FileDialog(parentFrame, "保存", FileDialog.SAVE);
                fd.setLocation(500, 350);
                fd.setVisible(true);
                String stringfile = fd.getDirectory()+fd.getFile()+".xls";
                try {
                    ExcelExporter export = new ExcelExporter();
                    export.exportTable(tableCombine, new File(stringfile));
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });

        rightClickMenu.add(DetailItem);
        rightClickMenu.add(ExportItem);
        return rightClickMenu;
    }

    private void showEmbeddedTable(String datetime,String account,String strategy,String contract) {
        LoadDaliyPNLDetail(datetime,account,strategy,contract);
    }
}
