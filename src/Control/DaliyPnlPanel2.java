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

public class DaliyPnlPanel2 extends JPanel {
    private GridBagLayout gbaglayout;
    private GridBagConstraints constraints;
    private JComboBox userCmb;
    private String dbSchema;
    private JComboBox accountCmb;
    private JTextField dateField;
    private JTextField dateField2;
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

    public DaliyPnlPanel2(JFrame frame,String user_role) {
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
        JLabel datelable2 = new JLabel("累积起始日期:");
        dateField2 = new JTextField(18);
        
        
        loadButton = new JButton("刷新损益");

        inputPanel.add(userlable);
        inputPanel.add(userCmb);
        inputPanel.add(accountlable);
        inputPanel.add(accountCmb);
        inputPanel.add(datelable);
        inputPanel.add(dateField);
        inputPanel.add(datelable2);
        inputPanel.add(dateField2);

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
        dateField2.setText("2025-12-31");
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
                        dateField.setText(currentData);
                        dateField2.setText("2025-12-31");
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
                        GetMaxDate();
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
        String query   = "SELECT MAX(trade_date) as max_date FROM "+ dbSchema +".pnltable2";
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
        String query   = " SELECT distinct account FROM "+ dbSchema +".pnltable2";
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
    private void LoadCombineDaliyPNLData() {
        String date = dateField.getText().toString();
        String date2 = dateField2.getText().toString();

        System.out.println(date);

        String[] stringArray = {"账户", "策略", "当日损益", "累积损益", "实现损益"};

        // Updated Query
        String query = 
            "SELECT A.account, A.strategy, A.currpnl, " +
            "       A.cumpnl AS activecumpnl, " +
            "       (B.cumpnl - COALESCE(C.cumpnl, 0)) AS expiredcumpnl " +
            "FROM ( " +
            "    SELECT account, strategy, SUM(total_pnl) AS currpnl, SUM(cumpnl) AS cumpnl " +
            "    FROM " + dbSchema + ".pnltable2 " +
            "    WHERE LEFT(trade_date, 10) = '" + date + "' " +
            "    GROUP BY account, strategy " +
            ") A " +
            "LEFT JOIN ( " +
            "    SELECT account, strategy, SUM(cumpnl) AS cumpnl " +
            "    FROM " + dbSchema + ".pnltable2 " +
            "    WHERE LEFT(trade_date, 10) < '" + date + "' " +
            "      AND LEFT(trade_date, 10) >= '" + date2 + "' " +
            "      AND reportstatus = 'expired' " +
            "    GROUP BY account, strategy " +
            ") B ON A.account = B.account AND A.strategy = B.strategy " +
            "LEFT JOIN ( " +
            "    SELECT account, strategy, SUM(cumpnl) AS cumpnl " +
            "    FROM " + dbSchema + ".pnltable2 " +
            "    WHERE LEFT(trade_date, 10) = '" + date2 + "' " +
            "    GROUP BY account, strategy " +
            ") C ON B.account = C.account AND B.strategy = C.strategy " +

            "UNION ALL " +

            "SELECT " +
            "    B.account, " +
            "    B.strategy, " +
            "    NULL AS currpnl, " +
            "    NULL AS activecumpnl, " +
            "    (B.cumpnl - COALESCE(C.cumpnl, 0)) AS expired_pnl_diff " +
            "FROM ( " +
            "    SELECT account, strategy, SUM(cumpnl) AS cumpnl " +
            "    FROM " + dbSchema + ".pnltable2 " +
            "    WHERE LEFT(trade_date, 10) < '" + date + "' " +
            "      AND LEFT(trade_date, 10) >= '" + date2 + "' " +
            "      AND reportstatus = 'expired' " +
            "    GROUP BY account, strategy " +
            ") B " +
            "LEFT JOIN ( " +
            "    SELECT account, strategy, SUM(cumpnl) AS cumpnl " +
            "    FROM " + dbSchema + ".pnltable2 " +
            "    WHERE LEFT(trade_date, 10) = '" + date2 + "' " +
            "    GROUP BY account, strategy " +
            ") C ON B.account = C.account AND B.strategy = C.strategy " +
            "LEFT JOIN ( " +
            "    SELECT account, strategy " +
            "    FROM " + dbSchema + ".pnltable2 " +
            "    WHERE LEFT(trade_date, 10) = '" + date + "' " +
            "    GROUP BY account, strategy " +
            ") A ON A.account = B.account AND A.strategy = B.strategy " +
            "WHERE A.account IS NULL;";

        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null) return;

        try {
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            String[] columnTypes = new String[columnCount];

            for (int i = 1; i <= columnCount; i++) {
                columnTypes[i - 1] = metaData.getColumnTypeName(i);
            }

            List<String[]> activeData = new ArrayList<>();
            List<String[]> expiredData = new ArrayList<>();

            double[] activeSums = new double[columnCount];
            double[] expiredSums = new double[columnCount];
            double[] grandSums   = new double[columnCount];

            while (resultSet.next()) {
                String[] dataRow = new String[columnCount];
                boolean isExpiredPart = false;

                // Detect expired part (currpnl is NULL)
                Object currPnlObj = resultSet.getObject(3);
                if (currPnlObj == null) {
                    isExpiredPart = true;
                }

                for (int i = 1; i <= columnCount; i++) {
                    Object obj = resultSet.getObject(i);
                    if (obj == null) {
                        dataRow[i - 1] = "";
                        continue;
                    }

                    if (columnTypes[i - 1].equals("DOUBLE") || columnTypes[i - 1].equals("DECIMAL")) {
                        double value = resultSet.getDouble(i);
                        dataRow[i - 1] = String.format("%,.0f", value);

                        grandSums[i - 1] += value;
                        if (isExpiredPart) {
                            expiredSums[i - 1] += value;
                        } else {
                            activeSums[i - 1] += value;
                        }
                    } else if (columnTypes[i - 1].equals("DATETIME")) {
                        Date tmpDate = resultSet.getDate(i);
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                        dataRow[i - 1] = dateFormat.format(tmpDate);
                    } else {
                        dataRow[i - 1] = obj.toString();
                    }
                }

                if (isExpiredPart) {
                    expiredData.add(dataRow);
                } else {
                    activeData.add(dataRow);
                }
            }

            // ==================== BUILD FINAL DATA ====================
            List<String[]> finalDataList = new ArrayList<>();

            // 1. Active Strategies Data
            finalDataList.addAll(activeData);

            // 2. 活跃策略汇总 (right below active strategies)
            if (!activeData.isEmpty()) {
                String[] activeTotalRow = new String[columnCount];
                activeTotalRow[0] = "活跃策略汇总";
                activeTotalRow[1] = "";
                for (int i = 2; i < columnCount; i++) {
                    if (columnTypes[i].equals("DOUBLE") || columnTypes[i].equals("DECIMAL")) {
                        activeTotalRow[i] = String.format("%,.0f", activeSums[i]);
                    } else {
                        activeTotalRow[i] = "";
                    }
                }
                finalDataList.add(activeTotalRow);
            }

            // 3. Expired Strategies Data
            finalDataList.addAll(expiredData);

            // 4. 过期策略汇总
            if (!expiredData.isEmpty() || expiredSums[4] != 0) {
                String[] expiredTotalRow = new String[columnCount];
                expiredTotalRow[0] = "过期策略汇总";
                expiredTotalRow[1] = "";
                expiredTotalRow[2] = "";
                expiredTotalRow[3] = "";
                expiredTotalRow[4] = String.format("%,.0f", expiredSums[4]);
                finalDataList.add(expiredTotalRow);
            }

            // 5. Grand Total
            if (!finalDataList.isEmpty()) {
                String[] grandTotalRow = new String[columnCount];
                grandTotalRow[0] = "总计";
                grandTotalRow[1] = "";
                for (int i = 2; i < columnCount; i++) {
                    if (columnTypes[i].equals("DOUBLE") || columnTypes[i].equals("DECIMAL")) {
                        grandTotalRow[i] = String.format("%,.0f", grandSums[i]);
                    } else {
                        grandTotalRow[i] = "";
                    }
                }
                finalDataList.add(grandTotalRow);
            }

            String[][] finalData = finalDataList.toArray(new String[0][]);
            tableModelCombine.setDataVector(finalData, stringArray);

            CombineData combineData = new CombineData(finalData, 0, 1, 2, 3);
            tableCombine.setCombineData(combineData);
            tableCombine.setCellSelectionEnabled(true);

            TableFormat(tableCombine, columnCount, true);

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        } finally {
            this.conn.ReleaseStatement();
        }
    }
    
    private void LoadProductDaliyPNLData(){
        tableModelProduct.setRowCount(0);
        String date = dateField.getText().toString();
        String account = accountCmb.getSelectedItem().toString();
        System.out.println(date);
        String[] stringArray = { "交易账户","合约","持仓"};
        String query = "";
        if(!account.equalsIgnoreCase("ALL")){
            query = "select tradingaccount,contract, sum(delta) from "+dbSchema+".pnltable2 \n "+
                    "where dealtype = 'Future' and left(trade_date,10)='"+ date +"'"+
                    " and account = '"+ account +"'group by tradingaccount,"+
                    "contract order by tradingaccount,contract";
        }else{
            query = "select tradingaccount,contract, sum(delta) from "+dbSchema+".pnltable2 \n "+
                    "where dealtype = 'Future' and left(trade_date,10)='"+ date +"'"+
                    "group by tradingaccount,"+
                    "contract order by tradingaccount,contract";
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

    private void LoadDaliyPNLDetail(String account,String strategy){
        tableModelDetail.setRowCount(0);
        String date = dateField.getText().toString();

        String[] stringArray = {"日期", "业务账户", "交易账户", "策略","合约","类别" , "当日损益", 
        "累计损益",  "delta",  "昨日delta", "价格", "昨日价格","单价","入场价","数量","资金占用"};

        //String query = "SELECT A.trade_date,A.account,A.tradingaccount,A.strategy,A.asset,A.contract,A.trade_id, \n" + //
        //        "A.total_pnl,A.delta, A.delta1,A.pnl_index, A.pnl_index1,A.entry_price, A.capital FROM "+dbSchema+".pnltable2 as A \n"+
        //        " where A.account = '"+ account +"' and A.strategy = '"+ strategy + "'"+
        //        " and left(A.trade_date,10)='"+ date +"' " ;
        
        String query = "SELECT trade_date,account,tradingaccount,dealtype,strategy,contract, \n" + //
                " sum(total_pnl) as currpnl, sum(cumpnl) as cumpnl, sum(delta) as delta, sum(delta1) as delta1, \n" + //
                " avg(pnl_index), avg(pnl_index1), avg(price) as price,\n" + //
                " (sum(quantity*price)-sum(cumpnl))/sum(quantity) as entry_price,\n" + //
                " sum(quantity) as quantity, sum(capital) as capital \n" + //
                " FROM "+dbSchema+".pnltable2 \n" + //
                " where account = '"+ account + "' and strategy = '"+ strategy + "' and left(trade_date,10)='"+ date +"' \n" + //
                " group by trade_date,account,tradingaccount,strategy,dealtype,contract";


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
                        row[i - 1] = String.format("%,.2f", resultSet.getObject(i)); //decimalFormat.format(rs.getObject(i));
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
        String account = accountCmb.getSelectedItem().toString();
        String date = dateField.getText().toString();

        String[] stringArray = {"账户","合约","持仓"};
        String query = "";
        if(!account.equalsIgnoreCase("ALL")){
            query = "select account,contract,sum(delta) as delta from "+dbSchema+".pnltable2 \n "+
            "where left(trade_date,10)='"+ date +"'  and account = '"+ account +"' group by account,contract";
            
        }else{
            query = "select account,contract,sum(delta) as delta from "+dbSchema+".pnltable2 \n "+
            "where left(trade_date,10)='"+ date +"' group by account,contract";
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
        JMenuItem PlotItem = new JMenuItem("历史收益轨迹");


        DetailItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row    = tableCombine.getSelectedRow();
                int column = tableCombine.getSelectedColumn();
                if (row < 0 || column < 0 || row >= tableCombine.getRowCount() || column >= tableCombine.getColumnCount() )
                    return;
                //String datetime = (String) tableCombine.getValueAt(row, 0);
                String account  = (String) tableCombine.getValueAt(row, 0);
                String strategy = (String) tableCombine.getValueAt(row, 1);
                //String contract = (String) tableCombine.getValueAt(row, 3);
                System.out.println(account + " "  + strategy  );

                showEmbeddedTable(account,strategy);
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

        PlotItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row    = tableCombine.getSelectedRow();
                int column = tableCombine.getSelectedColumn();
                if (row < 0 || column < 0 || row >= tableCombine.getRowCount() || column >= tableCombine.getColumnCount() )
                    return;
                String account  = (String) tableCombine.getValueAt(row, 0);
                String strategy = (String) tableCombine.getValueAt(row, 1);
                System.out.println(strategy);

                SwingUtilities.invokeLater(() -> {
                    TimeSeriesDataLoader TDL = new TimeSeriesDataLoader();
                    //TDL.plotProductScore(product,"score",conn); 
                    TDL.plotStrategyPNL2(strategy,"cumulative",dbSchema,conn); 
                });
            }
        });

        rightClickMenu.add(DetailItem);
        rightClickMenu.add(ExportItem);
        rightClickMenu.add(PlotItem);        

        return rightClickMenu;
    }

    private void showEmbeddedTable(String account,String strategy) {
        LoadDaliyPNLDetail(account,strategy);
    }
}
