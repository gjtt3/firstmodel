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

public class LivePnlPanel extends JPanel {
    private GridBagLayout gbaglayout;
    private GridBagConstraints constraints;
    private JComboBox userCmb;
    private String dbSchema;
    private JComboBox accountCmb;
    private JButton loadButton;

    private CombineTable tableCombine;
    private DefaultTableModel tableModelCombine;

    private JTable tableProduct;
    private DefaultTableModel tableModelProduct;

    private JTable tableDetail;
    private DefaultTableModel tableModelDetail;

    private JTable tableSum;
    private DefaultTableModel tableModelSum;

    private JTable tableDefault;
    private DefaultTableModel tableModelDefault;

    private JTable tableOption;
    private DefaultTableModel tableModelOption;

    private MysqlConnection conn;
    private List<String> listAccounts;

    private JFrame parentFrame;
    private String user_role;

    public LivePnlPanel(JFrame frame,String user_role) {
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
        loadButton = new JButton("刷新损益");

        inputPanel.add(userlable);
        inputPanel.add(userCmb);
        inputPanel.add(accountlable);
        inputPanel.add(accountCmb);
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
                LoadOptionData();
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
        tableModelDefault = new DefaultTableModel();
        tableModelOption = new DefaultTableModel();

        tableCombine = new CombineTable(tableModelCombine);
        tableProduct = new JTable(tableModelProduct);
        tableDetail = new JTable(tableModelDetail);
        tableSum = new JTable(tableModelSum);
        tableDefault = new JTable(tableModelDefault);
        tableOption = new JTable(tableModelOption);

        JScrollPane scrollPanel0 = new JScrollPane(tableCombine);
        JScrollPane scrollPanel01 = new JScrollPane(tableProduct);
        JScrollPane scrollPanel1 = new JScrollPane(tableDetail);
        JScrollPane scrollPanel11 = new JScrollPane(tableSum);
        JScrollPane scrollPanel2 = new JScrollPane(tableDefault);
        JScrollPane scrollPanel21 = new JScrollPane(tableOption);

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

        constraints.gridwidth=1;
        MakePanel(scrollPanel2,this,gbaglayout,constraints);
        constraints.gridwidth=GridBagConstraints.REMAINDER;
        MakePanel(scrollPanel21,this,gbaglayout,constraints);
        constraints.gridwidth=1;
        //右键菜单
        tableCombine.setComponentPopupMenu(createRightClickMenu());

        //右键菜单
        tableDetail.setComponentPopupMenu(RightClickPlot());
    }

    public void InitData(){
        InitAccountCmb();
        LoadCombineDaliyPNLData();
        LoadProductDaliyPNLData();
        LoadPSumPNLData();
        LoadOptionData();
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
                        InitAccountCmb();
                        LoadCombineDaliyPNLData();
                        LoadProductDaliyPNLData();
                        LoadPSumPNLData();
                        LoadOptionData();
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
                        LoadOptionData();
                        break;
                    case ItemEvent.DESELECTED:
                        //System.out.println("取消选中"+event.getItem());
                        break;
                }
            }
        });

    }

    private void GetAccount(){
        listAccounts = new ArrayList<>();
        String query   = " SELECT distinct account FROM "+ dbSchema +".pnltable_live";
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
        String account = accountCmb.getSelectedItem().toString();
        String[] stringArray = {"账户", "策略",  "今日损益",  "资金占用"};
        String query = "";
        if(!account.equalsIgnoreCase("ALL")){
            query = "select account,strategy,sum(total_pnl) as pnl,sum(capital) from "+dbSchema+".pnltable_live \n "+
                    "where account = '"+ account +"' group by account,strategy order by account, pnl DESC";
        }else{
            query = "select account,strategy,sum(total_pnl) as pnl,sum(capital) from "+dbSchema+".pnltable_live \n "+
                    "group by account,strategy order by account, pnl DESC";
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
        String account = accountCmb.getSelectedItem().toString();
        String[] stringArray = { "交易账户","合约","持仓","CTP持仓"};
        String query = "";
        if(!account.equalsIgnoreCase("ALL")){
            query = "select pnl_data.*, \n" +
                    "pos.position * con.VolumeMultiple * (case pos.direction when 2 then 1 when 3 then -1 else 1 end) as 'ctp_posi'\n" +
                    "from (select tradingaccount,contract, sum(delta) as posi_current from "+dbSchema+".pnltable_live \n" +
                    "where dealtype = 'Future' and tradingaccount = '"+ account +"' group by tradingaccount,contract order by tradingaccount,contract) as pnl_data \n" +
                    "left join ctp_data.future_pos as pos  on pnl_data.contract = pos.underlying_id and pos.position <> 0 and pnl_data.tradingaccount = pos.account COLLATE utf8mb4_general_ci\n" +
                    "left join ctp_data.astria_contract as con on pnl_data.contract = con.InstrumentID\n" +
                    "union \n" +
                    "select pos.account COLLATE utf8mb4_general_ci as tradingaccount,pos.underlying_id as contract,pnl_data.posi_current as posi_current, \n" +
                    "pos.position * con.VolumeMultiple * (case pos.direction when 2 then 1 when 3 then -1 else 1 end) as 'ctp_posi' from ctp_data.future_pos as pos\n" +
                    "left join ctp_data.astria_contract as con on pos.underlying_id= con.InstrumentID\n" +
                    "left join (select tradingaccount,contract, sum(delta) as posi_current from "+dbSchema+".pnltable_live \n" +
                    "where dealtype = 'Future' and tradingaccount = '"+ account +"' group by tradingaccount,contract order by tradingaccount,contract) as pnl_data \n" +
                    "on pnl_data.contract = pos.underlying_id  and pnl_data.tradingaccount = pos.account COLLATE utf8mb4_general_ci\n" +
                    "where pos.position <> 0  and pos.account COLLATE utf8mb4_general_ci = pnl_data.tradingaccount";
        }else{
            query = "select pnl_data.*, \n" +
                    "pos.position * con.VolumeMultiple * (case pos.direction when 2 then 1 when 3 then -1 else 1 end) as 'ctp_posi'\n" +
                    "from (select tradingaccount,contract, sum(delta) as posi_current from "+dbSchema+".pnltable_live \n" +
                    "where dealtype = 'Future' group by tradingaccount,contract order by tradingaccount,contract) as pnl_data \n" +
                    "left join ctp_data.future_pos as pos  on pnl_data.contract = pos.underlying_id and pos.position <> 0 and pnl_data.tradingaccount = pos.account COLLATE utf8mb4_general_ci\n" +
                    "left join ctp_data.astria_contract as con on pnl_data.contract = con.InstrumentID\n" +
                    "union \n" +
                    "select pos.account COLLATE utf8mb4_general_ci as tradingaccount,pos.underlying_id as contract,pnl_data.posi_current as posi_current, \n" +
                    "pos.position * con.VolumeMultiple * (case pos.direction when 2 then 1 when 3 then -1 else 1 end) as 'ctp_posi' from ctp_data.future_pos as pos\n" +
                    "left join ctp_data.astria_contract as con on pos.underlying_id= con.InstrumentID\n" +
                    "left join (select tradingaccount,contract, sum(delta) as posi_current from "+dbSchema+".pnltable_live \n" +
                    "where dealtype = 'Future' group by tradingaccount,contract order by tradingaccount,contract) as pnl_data \n" +
                    "on pnl_data.contract = pos.underlying_id  and pnl_data.tradingaccount = pos.account COLLATE utf8mb4_general_ci\n" +
                    "where pos.position <> 0";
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
        String[] stringArray = {"日期", "业务账户","交易账户", "策略","品种","合约","类别" , 
                "合同编号", "当日损益",  "delta",  "昨日delta", "价格", "昨日价格","入场价","资金占用","品种评分"};

        String query = "SELECT A.trade_date,A.account,A.tradingaccount,A.strategy,A.asset,A.contract,A.dealtype,A.trade_id, \n" + //
                "A.total_pnl,A.delta, A.delta1,A.pnl_index, A.pnl_index1,A.entry_price, A.capital,B.score FROM fsp_uat2.pnltable_live as A, \n"+
                "(select t1.qsdate,t1.futurecode,t1.score from investment_research.quantitative_scoring  t1 JOIN( \n "+
                "select futurecode, max(qsdate) as max_date from investment_research.quantitative_scoring group by futurecode) t2 \n"+
                "on t1.futurecode = t2.futurecode and t1.qsdate=t2.max_date) as B \n"  +
                " where A.asset = B.futurecode and A.account = '"+ account +"' and A.strategy = '"+ strategy + "'";
        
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
        String[] stringArray = {"账户","合约","持仓"};
        String query = "";
        if(!account.equalsIgnoreCase("ALL")){
            query = "select account,contract,sum(delta) as delta from "+dbSchema+".pnltable_live \n "+
            "where account = '"+ account +"'  group by account,contract";
            
        }else{
            query = "select account,contract,sum(delta) as delta from "+dbSchema+".pnltable_live \n "+
            "group by account,contract order by account";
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

    private void LoadOptionData(){
        tableModelOption.setRowCount(0);
        String account = accountCmb.getSelectedItem().toString();
        String[] stringArray = {"账户","交易账户","合约","持仓"};
        String query = "";
        if(!account.equalsIgnoreCase("ALL")){
            query = "select current_data.* from\n" +
                    "(select raw_data.account,raw_data.tradingaccount,\n" +
                    "concat(raw_data.underlying,raw_data.contract_type,raw_data.strike) as contract,\n" +
                    "sum(raw_data.flag * raw_data.quantity) as position from \n" +
                    "(select account,tradingaccount,underlying,contract_type,strike,\n" +
                    "if(direction = 'buy',1,-1) as flag,direction,quantity from "+dbSchema+".trade_option\n" +
                    "where expiry >= curdate() and account = '"+account+"')  as raw_data\n" +
                    "group  by raw_data.account,raw_data.tradingaccount,raw_data.underlying,raw_data.contract_type,raw_data.strike)\n" +
                    "as current_data\n" +
                    "where current_data.position <> 0";
        }else{
            query = "select current_data.* from\n" +
                    "(select raw_data.account,raw_data.tradingaccount,\n" +
                    "concat(raw_data.underlying,raw_data.contract_type,raw_data.strike) as contract,\n" +
                    "sum(raw_data.flag * raw_data.quantity) as position from \n" +
                    "(select account,tradingaccount,underlying,contract_type,strike,\n" +
                    "if(direction = 'buy',1,-1) as flag,direction,quantity from "+dbSchema+".trade_option\n" +
                    "where expiry >= curdate())  as raw_data\n" +
                    "group  by raw_data.account,raw_data.tradingaccount,raw_data.underlying,raw_data.contract_type,raw_data.strike)\n" +
                    "as current_data\n" +
                    "where current_data.position <> 0";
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

            tableModelOption.setColumnIdentifiers(stringArray);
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
                tableModelOption.addRow(row);
            }
            TableFormat(tableOption, columnCount,true);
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
                String strategy = (String) tableCombine.getValueAt(row, 1);
                System.out.println(strategy);

                SwingUtilities.invokeLater(() -> {
                    TimeSeriesDataLoader TDL = new TimeSeriesDataLoader();
                    //TDL.plotProductScore(product,"score",conn); 
                    TDL.plotStrategyPNL(strategy,"pnl",conn); 
                });
            }
        });


        rightClickMenu.add(DetailItem);
        rightClickMenu.add(ExportItem);
        rightClickMenu.add(PlotItem);        
        return rightClickMenu;
    }

    //Method to create a right-click (context) menu
    private JPopupMenu RightClickPlot() {
        JPopupMenu rightClickMenu = new JPopupMenu();
        JMenuItem historyItem = new JMenuItem("历史评分");

        historyItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row    = tableDetail.getSelectedRow();
                int column = tableDetail.getSelectedColumn();
                if (row < 0 || column < 0 || row >= tableDetail.getRowCount() || column >= tableDetail.getColumnCount() )
                    return;
                String product  = (String) tableDetail.getValueAt(row, 3);
                String strategy = (String) tableDetail.getValueAt(row, 2);
                System.out.println(product);
                System.out.println(strategy);

                SwingUtilities.invokeLater(() -> {
                    TimeSeriesDataLoader TDL = new TimeSeriesDataLoader();
                    TDL.plotProductScore(product,"score",conn); 
                    //TDL.plotStrategyPNL(strategy,"pnl",conn); 
                });
            }
        });

        rightClickMenu.add(historyItem);
        return rightClickMenu;
    }

    private void showEmbeddedTable(String account,String strategy) {
        LoadDaliyPNLDetail(account,strategy);
    }
}
