package Control;

import utility.ConfigManager;
import utility.ExcelExporter;
import utility.MysqlConnection;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class ClientProxyPanel extends JPanel {
    private GridBagLayout gbaglayout;
    private GridBagConstraints constraints;
    private JComboBox userCmb;

    private String dbSchema;
    private String dbSchema_Oracle;
    private String accountname;    
    private JButton loadButton;

    private JTable tableAccountSummary;
    private DefaultTableModel modelAccountSummary;

    private JTable tableProxySummary;
    private DefaultTableModel tableModelAccHeadline;

    private JTable tableAccDailyReport;
    private DefaultTableModel tableModelAccDailyReport;

    private JTable tableProxySettlement;
    private DefaultTableModel tableModelProxySummarySettlement;

    private MysqlConnection conn;
    private JFrame parentFrame;
    private String user_role;
    private String strCurrentContract;
    private String ClientEquity_Start;
    private String NetOptionProfit;
    private String NetProxyProfit;
    private String OptionSettlement;
    private String ClientEquity_End;

    private Vector<String> vector_SettlementType;
    private JComboBox<String> comboBox_SettlementType;

    public ClientProxyPanel(JFrame frame,String user_role) {
        parentFrame = frame;
        this.user_role = user_role;
        this.dbSchema        = ConfigManager.GetConfigManager().getQtAccDB();
        this.dbSchema_Oracle = ConfigManager.GetConfigManager().getOracleDB();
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

        
        loadButton = new JButton("刷新数据");
        JLabel commentlable = new JLabel("表格支持右键展示明细和右键导出");
        
        inputPanel.add(userlable);
        inputPanel.add(userCmb);
        inputPanel.add(loadButton);
        inputPanel.add(commentlable);
        constraints.gridwidth=GridBagConstraints.REMAINDER;    //结束行
        gbaglayout.setConstraints(inputPanel,constraints);
        add(inputPanel);
        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadButton.setText("Loading....");
                loadButton.setEnabled(false);
                System.out.println("Loading....");
                ClientAccountSummary();
                //ClientProxySummary();
                if(strCurrentContract != null && !strCurrentContract.isEmpty()) {    
                    LoadQTAccDailyReportData(strCurrentContract);
                    //LoadAccountItemDetails(strCurrentContract);
                }
                loadButton.setText("刷新数据");
                loadButton.setEnabled(true);
            }
        });
        loadButton.setText("Loading....");
        loadButton.setEnabled(false);


        modelAccountSummary       = new DefaultTableModel();
        tableAccountSummary       = new JTable(modelAccountSummary);
        JScrollPane scrollPanel01 = new JScrollPane(tableAccountSummary);

        tableModelAccHeadline     = new DefaultTableModel();
        tableProxySummary         = new JTable(tableModelAccHeadline);
        JScrollPane scrollPanel02 = new JScrollPane(tableProxySummary);

        tableModelAccDailyReport  = new DefaultTableModel();
        tableAccDailyReport       = new JTable(tableModelAccDailyReport);
        JScrollPane scrollPanel03 = new JScrollPane(tableAccDailyReport);

        JSplitPane vSplitPaneTradeSettle = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        vSplitPaneTradeSettle.setDividerSize(1);
        vSplitPaneTradeSettle.setDividerLocation(20);
        vSplitPaneTradeSettle.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                vSplitPaneTradeSettle.setDividerLocation(20);
            }
        });

        JPanel tradeSettlementPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,10,1));
        JLabel tradeSettlementlable = new JLabel("可以编辑行权模式:期货代持或现金轧差，右键保存选中行");
        tradeSettlementPanel.add(tradeSettlementlable);
        tableModelProxySummarySettlement = new DefaultTableModel();
        tableProxySettlement        = new JTable(tableModelProxySummarySettlement);
        JScrollPane scrollPanel04   = new JScrollPane(tableProxySettlement);
        vSplitPaneTradeSettle.setTopComponent(tradeSettlementPanel);
        vSplitPaneTradeSettle.setBottomComponent(scrollPanel04);

        JSplitPane hSplitPane = new JSplitPane();
        hSplitPane.setDividerSize(5);
        hSplitPane.setDividerLocation(0.6);
        hSplitPane.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                hSplitPane.setDividerLocation(2.0 / 3.0);
            }
        });

        constraints.weightx=1;    //恢复默认值
        constraints.weighty=1;    //恢复默认值
        MakePanel(hSplitPane,this,gbaglayout,constraints);

        JSplitPane vSplitPane2 = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        vSplitPane2.setDividerSize(5);
        vSplitPane2.setDividerLocation(0.5);
        vSplitPane2.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                vSplitPane2.setDividerLocation(1.0 / 2.0);
            }
        });
        vSplitPane2.setTopComponent(scrollPanel01);
        vSplitPane2.setBottomComponent(scrollPanel02);

        JSplitPane vSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        vSplitPane.setDividerSize(5);
        vSplitPane.setDividerLocation(0.66);
        vSplitPane.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                vSplitPane.setDividerLocation(2.0 / 3.0);
            }
        });
        vSplitPane.setTopComponent(vSplitPane2);
        vSplitPane.setBottomComponent(scrollPanel03);
        vSplitPane.setOneTouchExpandable(true);
        vSplitPane.setContinuousLayout(true);
        hSplitPane.setLeftComponent(vSplitPane);
        hSplitPane.setRightComponent(vSplitPaneTradeSettle);

        //右键菜单
        tableAccountSummary.setComponentPopupMenu(AccountDetailsMenu());
        tableProxySummary.setComponentPopupMenu(createRightClickMenuTrade());
        tableAccDailyReport.setComponentPopupMenu(createRightClickMenuDailyReport());
        tableProxySettlement.setComponentPopupMenu(createRightClickMenuTradeSettlement());

        vector_SettlementType = new Vector<>();
        vector_SettlementType.add("期货代持");
        vector_SettlementType.add("现金轧差");

        comboBox_SettlementType = new JComboBox<String>(vector_SettlementType);
        //下拉框监听
        comboBox_SettlementType.addItemListener(new ItemListener() {

            @Override
            public void itemStateChanged(ItemEvent e) {
                if(e.getStateChange() == ItemEvent.SELECTED) {
                    System.out.println(comboBox_SettlementType.getSelectedItem());
                }
            }
        });
    }

    public void InitData(){
        ClientAccountSummary();
        ClientProxySummary();
        loadButton.setText("刷新数据");
        loadButton.setEnabled(true);
    }

    private void  InitUserCmb(){
        List<String> userList = ConfigManager.GetConfigManager().getUserList(this.user_role,false);
        for (int i = 0; i < userList.size(); i++){
            userCmb.addItem(userList.get(i));
        }
        String DFUser = userCmb.getSelectedItem().toString();// "雨哲";
        if (DFUser=="绿盟" )
           DFUser = "雨哲";
        if (DFUser=="清特")
           DFUser = "清特期权";
        
        // dbSchema = ConfigManager.GetConfigManager().dbUserMap.get(userCmb.getSelectedItem().toString());
        dbSchema = ConfigManager.GetConfigManager().dbUserMap.get(DFUser);
        
        userCmb.addItemListener(new ItemListener(){
            public void itemStateChanged(ItemEvent event) {
                switch (event.getStateChange()){
                    case ItemEvent.SELECTED:
                        System.out.println("选中" + event.getItem());
                        dbSchema = ConfigManager.GetConfigManager().dbUserMap.get(userCmb.getSelectedItem().toString());
                        break;
                    case ItemEvent.DESELECTED:
                        //System.out.println("取消选中"+event.getItem());
                        break;
                }
            }
        });
    }

    private void ClientAccountSummary(){
        String AccountName = ConfigManager.GetConfigManager().userValueMap.get(userCmb.getSelectedItem().toString());
        String AccountType = ConfigManager.GetConfigManager().roleValueMap.get(AccountName);;
        String[] stringArray  = {"净入金","场外期权结算收益","场外期权到期价值","场外存续期权估值","场外代持收益",
                                 "场内交易收益","总权益","期权保证金占用","代持头寸保证金占用","场内保证金占用","可用资金"};
         
        //1.净入金                         
        String query0=  "SELECT sum(case "+
                "when action_type ='deposit'   and account ='"+AccountName+"' then  abs(quantity) "+
                "when action_type ='withdrawl' and account ='"+AccountName+"' then -abs(quantity) "+
                "when action_type ='deposit'   and tradingaccount ='"+AccountName+"' then -abs(quantity) "+
                "when action_type ='withdrawl' and tradingaccount ='"+AccountName+"' then  abs(quantity) "+
                "end) as total  from "+ this.dbSchema_Oracle +".cashflow_management where action_type<>'Settlement' and action_time<'2026-01-01' ";;

        //2.场外期权结算收益        
        String query1   = "select sum(settle) from "+ this.dbSchema +".pnltable where strategy in "+
                "('ACC-TA','ACC-MA','ACC-L','ACC-EG','ACC-PP','ACC','SACC') and account = '"+AccountName+"' and "+
                " trade_date>'2024-12-01' and trade_date<'2026-01-01'";

        //3.场外期权到期收益        
        String query2_0 = "SELECT sum(action_value) FROM "+ this.dbSchema +".trade_accumulator where account = '"+AccountName+"'" +
                 " and trade_date<'2026-01-01'";
        String query2_1 = "SELECT sum(action_value) FROM "+ this.dbSchema +".trade_spreadaccumulator where account = '"+AccountName+"'"+ 
                 " and trade_date<'2026-01-01'";

        //4.场外代持收益
        String query3   = "select sum(B.total_pnl) from "+
                "(select instrument,sum(price*quantity)/sum(quantity) as avgprice, -sum(quantity) as position "+
                "from "+ this.dbSchema +".trade_future where strategy ='ClientProxy' and account = '"+AccountName+"' and "+
                "date>'2024-12-01' group by instrument) as A join "+
                "(select * from "+ this.dbSchema +".pnltable where strategy = 'ClientProxy' and account = '"+AccountName+"' and "+
                "trade_date>'2024-12-01'  and trade_date<'2026-01-01') as B "+
                "on A.instrument = B.contract ";           

        //5.场外期权估值
        String query4   =  "WITH ranked_trades AS (SELECT *,ROW_NUMBER() OVER (PARTITION BY trade_id ORDER BY trade_date DESC) AS rn "+
                "FROM "+ this.dbSchema +".pnltable where trade_date<'2026-01-01') SELECT sum(pv),sum(capital) FROM ranked_trades where dealtype in ('SACC','ACC') and rn = 1 "+
                "and account = '"+AccountName+"' and trade_date=(select max(trade_date) from ranked_trades)";

        //6.场外代持资金占用        
        String query5   =  "WITH ranked_trades AS (SELECT *,ROW_NUMBER() OVER (PARTITION BY trade_id ORDER BY trade_date DESC) AS rn "+
                "FROM "+ this.dbSchema +".pnltable where trade_date<'2026-01-01') SELECT sum(capital) FROM ranked_trades where strategy ='ClientProxy' and rn = 1 "+
                "and account = '"+AccountName+"' and trade_date=(select max(trade_date) from ranked_trades)";

        //7.场内期货期权收益        
        String query6   = "select sum(total_pnl) from "+ this.dbSchema +".pnltable where  "+
                " dealtype in ('Future','Vanilla') and strategy <>'ClientProxy' and account = '"+AccountName+"' and "+
                " trade_date>'2024-12-01' and trade_date<'2026-01-01'";

        //8.场内期货期权保证金占用        
        String query7   =  "WITH ranked_trades AS (SELECT *,ROW_NUMBER() OVER (PARTITION BY trade_id ORDER BY trade_date DESC) AS rn "+
                "FROM "+ this.dbSchema +".pnltable where trade_date<'2026-01-01') SELECT sum(capital) FROM ranked_trades where strategy <>'ClientProxy' and rn = 1 "+
                "and dealtype in ('Future','Vanilla') and account = '"+AccountName+"' and trade_date=(select max(trade_date) from ranked_trades)";


        Double CollateralMulti= 1.0;
        if (AccountType=="MarketMaker")
            CollateralMulti = 0.0;

        System.out.println(query0);
        System.out.println(query1);
        System.out.println(query2_0);
        System.out.println(query2_1);

        System.out.println(query3);        
        System.out.println(query4);
        System.out.println(query5);
        modelAccountSummary.setRowCount(0);
        modelAccountSummary.setColumnIdentifiers(stringArray);
        ResultSet resultSet0   = this.conn.Query(query0);
        ResultSet resultSet1   = this.conn.Query(query1);
        ResultSet resultSet2_0 = this.conn.Query(query2_0);
        ResultSet resultSet2_1 = this.conn.Query(query2_1);

        ResultSet resultSet3   = this.conn.Query(query3);        
        ResultSet resultSet4   = this.conn.Query(query4);
        ResultSet resultSet5   = this.conn.Query(query5);
        ResultSet resultSet6   = this.conn.Query(query6);
        ResultSet resultSet7   = this.conn.Query(query7);     

        if (resultSet1 == null)
            return;
        try{
            ResultSetMetaData metaData = resultSet1.getMetaData();
            int columnCount = stringArray.length;
            Object[] row = new Double[columnCount];
            resultSet0.next();
            resultSet1.next();
            resultSet2_0.next();
            resultSet2_1.next();
            resultSet3.next();
            resultSet4.next();
            resultSet5.next();
            resultSet6.next();
            resultSet7.next();
            row[0] = resultSet0.getDouble(1);
            row[1] = resultSet1.getDouble(1);
            row[2] = resultSet2_0.getDouble(1)+resultSet2_1.getDouble(1);
            row[3] = resultSet4.getDouble(1);
            row[4] = resultSet3.getDouble(1);
            row[5] = resultSet6.getDouble(1);
            row[6] = resultSet0.getDouble(1)  +resultSet1.getDouble(1)+resultSet2_0.getDouble(1)
                    +resultSet2_1.getDouble(1)+resultSet3.getDouble(1)+resultSet4.getDouble(1)
                    +resultSet6.getDouble(1);
            row[7] = resultSet4.getDouble(2)*CollateralMulti;
            row[8] = resultSet5.getDouble(1)*CollateralMulti;
            row[9] = resultSet7.getDouble(1);
            row[10]= resultSet0.getDouble(1)+resultSet1.getDouble(1)+resultSet2_0.getDouble(1)+resultSet2_1.getDouble(1)
                    +resultSet3.getDouble(1) +resultSet4.getDouble(1)+resultSet6.getDouble(1)
                    +resultSet7.getDouble(1)+(resultSet4.getDouble(2)+resultSet5.getDouble(1))*CollateralMulti;

            modelAccountSummary.addRow(row);
            TableFormat(tableAccountSummary, columnCount,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }


    private void ClientAccountSummary0(){
        String[] stringArray = {"净入金","每日结算收益","到期期权结算价值","存续期权估值","代持收益","总权益","期权保证金占用","代持头寸保证金占用","可用保证金"};
        String query0=  "SELECT sum(quantity)  from "+ this.dbSchema_Oracle +".cashflow_management \n "+
                        " where action_type in ('deposit','withdrawl') and account = 'MM1'";
        String query1 = "select -sum(settle) from "+ this.dbSchema +".pnltable where strategy in "+
                       "('ACC-TA','ACC-MA','ACC-L','ACC-EG','ACC-PP','SACC') and account = 'MM1' and trade_date>'2024-12-01' ";
        String query2   = "SELECT -sum(action_value) FROM "+ this.dbSchema +".trade_accumulator";
        String query2_1 = "SELECT -sum(action_value) FROM "+ this.dbSchema +".trade_spreadaccumulator";

        String query3 = "select -sum(B.total_pnl) "+
                      "from (select instrument,sum(price*quantity)/sum(quantity) as avgprice, -sum(quantity) as position "+
                      "from "+ this.dbSchema +".trade_future where strategy ='ClientProxy' and date>'2024-12-01' group by instrument) as A "+
                      "join (select * from "+ this.dbSchema +".pnltable where strategy = 'ClientProxy' and trade_date>'2024-12-01') as B "+
                      "on A.instrument = B.contract ";           
        String query4 =  "WITH ranked_trades AS (SELECT *,ROW_NUMBER() OVER (PARTITION BY trade_id ORDER BY trade_date DESC) AS rn "+
                         "FROM "+ this.dbSchema +".pnltable) SELECT -sum(pv),sum(capital) FROM ranked_trades where dealtype in ('SACC','ACC') and rn = 1 "+
                         "and trade_date=(select max(trade_date) from ranked_trades)";

        String query5 =  "WITH ranked_trades AS (SELECT *,ROW_NUMBER() OVER (PARTITION BY trade_id ORDER BY trade_date DESC) AS rn "+
                         "FROM "+ this.dbSchema +".pnltable) SELECT sum(capital) FROM ranked_trades where strategy ='ClientProxy' and rn = 1 "+
                         "and trade_date=(select max(trade_date) from ranked_trades)";


        String ViewDirection = "Client";
        Double DirectionMulti= 1.0;
        if (ViewDirection=="Client")
             DirectionMulti = -1.0;

        System.out.println(query0);
        System.out.println(query1);
        System.out.println(query2);
        System.out.println(query2_1);

        System.out.println(query3);        
        System.out.println(query4);
        System.out.println(query5);
        modelAccountSummary.setRowCount(0);
        modelAccountSummary.setColumnIdentifiers(stringArray);
        ResultSet resultSet0= this.conn.Query(query0);
        ResultSet resultSet1= this.conn.Query(query1);
        ResultSet resultSet2  = this.conn.Query(query2);
        ResultSet resultSet2_1= this.conn.Query(query2_1);

        ResultSet resultSet3= this.conn.Query(query3);        
        ResultSet resultSet4= this.conn.Query(query4);
        ResultSet resultSet5= this.conn.Query(query5);                
        if (resultSet1 == null)
            return;
        try{
            ResultSetMetaData metaData = resultSet1.getMetaData();
            int columnCount = stringArray.length;
            Object[] row = new Double[columnCount];
            resultSet0.next();
            resultSet1.next();
            resultSet2.next();
            resultSet2_1.next();
            resultSet3.next();
            resultSet4.next();            
            resultSet5.next();            
            row[0] = resultSet0.getDouble(1);
            row[1] = resultSet1.getDouble(1);
            row[2] = resultSet2.getDouble(1)+resultSet2_1.getDouble(1);
            row[3] = resultSet4.getDouble(1);
            row[4] = resultSet3.getDouble(1);
            row[5] = resultSet0.getDouble(1)+resultSet1.getDouble(1)+resultSet2.getDouble(1)+resultSet2_1.getDouble(1)+resultSet3.getDouble(1)+resultSet4.getDouble(1);
            row[6] = resultSet4.getDouble(2);
            row[7] = resultSet5.getDouble(1);
            row[8] = resultSet0.getDouble(1)+resultSet1.getDouble(1)+resultSet2.getDouble(1)+resultSet2_1.getDouble(1)
                    +resultSet3.getDouble(1)+resultSet4.getDouble(1)+resultSet4.getDouble(2)+resultSet5.getDouble(1);

            modelAccountSummary.addRow(row);
            TableFormat(tableAccountSummary, columnCount,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }


    private void ClientProxySummary(){
        String[] stringArray = {"期货合约","代持均价","代持量","代持收益"};

        String query= "select A.instrument, A.avgprice,A.position,-sum(B.total_pnl) "+
                      "from (select instrument,sum(price*quantity)/sum(quantity) as avgprice, -sum(quantity) as position "+
                      "from "+ this.dbSchema +".trade_future where strategy ='ClientProxy' and date>'2024-12-01' group by instrument) as A "+
                      "join (select * from "+ this.dbSchema +".pnltable where strategy = 'ClientProxy' and trade_date>'2024-12-01') as B "+
                      "on A.instrument = B.contract "+
                      "group by B.contract" ;                       
        
        System.out.println(query);
        tableModelAccHeadline.setRowCount(0);
        tableModelAccHeadline.setColumnIdentifiers(stringArray);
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
            while (resultSet.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    if (resultSet.getObject(i) == null )
                        continue;
                    if ((columnTypes[i-1]=="DOUBLE"||columnTypes[i-1]=="DECIMAL" )){
                        row[i - 1] = String.format("%.2f", resultSet.getObject(i)); //decimalFormat.format(rs.getObject(i));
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
                tableModelAccHeadline.addRow(row);
            }
            TableFormat(tableProxySummary, columnCount,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    private void LoadQTAccDailyReportData(String ContractInput){
        String[] stringArray = {"日期","交易编码","合约","代持量","属性","价格"};
        String query ="SELECT date,trade_id,instrument,quantity,case b_s when '' then '结算代持' else '代持平仓' end as label,"+
                "price FROM " +this.dbSchema +".trade_future "+
                "where account = '" + ConfigManager.GetConfigManager().getQtAccAccount() +"' and strategy ='ClientProxy' "+ 
                "and instrument= '"+ ContractInput +"' order by date asc";
        System.out.println(query);
        tableModelAccDailyReport.setRowCount(0);
        tableModelAccDailyReport.setColumnIdentifiers(stringArray);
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
            while (resultSet.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    if (resultSet.getObject(i) == null )
                        continue;
                    if ((columnTypes[i-1]=="DOUBLE"||columnTypes[i-1]=="DECIMAL" )){
                        row[i - 1] = String.format("%.2f", resultSet.getObject(i)); //decimalFormat.format(rs.getObject(i));
                    }
                    else if ((columnTypes[i-1]=="DATETIME" )){
                        Date tmpDate = resultSet.getDate(columnNames[i-1]);
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                        String formattedDate = dateFormat.format(tmpDate);
                        row[i - 1] = formattedDate;
                    }
                    else{
                        row[i - 1] = resultSet.getObject(i).toString();
                        if ((columnNames[i-1] =="b_s") &((row[i-1]=="买")||(row[i-1]=="卖"))){
                                row[i-1] = "平仓代持";}
                        else if ((columnNames[i-1] =="b_s") &(row[i-1]=="")){
                                row[i-1] = "结算代持";}
                        else {
                            row[i - 1] = resultSet.getObject(i).toString();  
                        }
                    }
                }
                tableModelAccDailyReport.addRow(row);
            }
            TableFormat(tableAccDailyReport, columnCount,true);
            tableAccDailyReport.setDefaultRenderer(Object.class, new HighlightRenderer());
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    private void LoadAccountItemDetails(int ItemIndex){//String ItemName){
        String[] stringArray = null;
        String query= "";
        String query1 ="";
        if (ItemIndex==0){
            stringArray = new String[]{"出入金时间","出金/入金","数量"};
            query =  "SELECT action_time, action_type,quantity  from "+ this.dbSchema +".cashflow_management \n "+
                           " where action_type in ('deposit','withdrawl') and account = 'MM1'";}
        else if (ItemIndex==1){
            stringArray = new String[]{"日期","交易编码","结算金额"};
            query = "select trade_date,trade_id,settle from fsp_uat2.pnltable \n"+
                            "where strategy in ('ACC-TA','ACC-MA','ACC-L','ACC-EG','ACC-PP','SACC') \n"+
                            "and account = 'MM1' and trade_date>'2024-12-01'  ";}   
        else if (ItemIndex>=2){
            stringArray = new String[]{"日期","交易编码","期权余额"};
            query = "SELECT action_time, trade_id,-action_value FROM fsp_uat2.trade_accumulator" +
                    " where action_value<>0";
            query1 = "SELECT action_time, trade_id,-action_value FROM fsp_uat2.trade_spreadaccumulator" +
                    " where action_value<>0";

                }  
        System.out.println(query);
        tableModelProxySummarySettlement.setRowCount(0);
        tableModelProxySummarySettlement.setColumnIdentifiers(stringArray);
        ResultSet resultSet = this.conn.Query(query);
        ResultSet resultSet1= this.conn.Query(query1);        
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
            while (resultSet.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    if (resultSet.getObject(i) == null )
                        continue;
                    if ((columnTypes[i-1]=="DOUBLE"||columnTypes[i-1]=="DECIMAL" )){
                        row[i - 1] = String.format("%.2f", resultSet.getObject(i)); //decimalFormat.format(rs.getObject(i));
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
                tableModelProxySummarySettlement.addRow(row);
            }
            if (ItemIndex>=2){
                while (resultSet1.next()) {
                    Object[] row = new Object[columnCount];
                    for (int i = 1; i <= columnCount; i++) {
                        if (resultSet1.getObject(i) == null )
                            continue;
                        if ((columnTypes[i-1]=="DOUBLE"||columnTypes[i-1]=="DECIMAL" )){
                            row[i - 1] = String.format("%.2f", resultSet1.getObject(i)); //decimalFormat.format(rs.getObject(i));
                        }
                        else if ((columnTypes[i-1]=="DATETIME" )){
                            Date tmpDate = resultSet1.getDate(columnNames[i-1]);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                            String formattedDate = dateFormat.format(tmpDate);
                            row[i - 1] = formattedDate;
                        }
                        else{
                            row[i - 1] = resultSet1.getObject(i).toString();
                        }
                    }
                    tableModelProxySummarySettlement.addRow(row);
                }
            }
            //tableProxySettlement.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(comboBox_SettlementType));
            TableFormat(tableProxySettlement, columnCount,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    private boolean SaveTradeSettlementType(String settlementDate,String tradeId,String settlementType){
        String stMode = "physical";
        if (settlementType.equals("现金轧差"))
            stMode = "financial";

        String query = "update "+ this.dbSchema +".tradesettlement set settlement = '"+ stMode + "',update_time = now()\n" +
                "where trade_id = '" + tradeId +"' and left(date,10) = '"+ settlementDate +"'";
        System.out.println(query);
        Boolean result = this.conn.Update(query);
        if (result)
            JOptionPane.showConfirmDialog(null, "提交成功！", "信息框", JOptionPane.DEFAULT_OPTION);
        else
            JOptionPane.showConfirmDialog(null, "提交失败", "警示框", JOptionPane.DEFAULT_OPTION);

        return result;
    }

    //向JFrame中添加JScrollPane按钮
    public void MakePanel(JComponent pane,JPanel panel,GridBagLayout gridBagLayout,GridBagConstraints constraints) {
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
    private JPopupMenu createRightClickMenuTrade() {
        JPopupMenu rightClickMenu = new JPopupMenu();
        JMenuItem detailItem  = new JMenuItem("展示明细");
        JMenuItem ExportItem  = new JMenuItem("导出");
        detailItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row    = tableProxySummary.getSelectedRow();
                int column = tableProxySummary.getSelectedColumn();
                if (row < 0 || column < 0 || row >= tableProxySummary.getRowCount() || column >= tableProxySummary.getColumnCount() )
                    return;
                strCurrentContract = (String) tableProxySummary.getValueAt(row, 0);
                System.out.println(strCurrentContract);
                LoadQTAccDailyReportData(strCurrentContract);
                //LoadAccountItemDetails(strCurrentContract);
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
                    export.exportTable(tableProxySummary, new File(stringfile));
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });
        rightClickMenu.add(detailItem);
        rightClickMenu.add(ExportItem);
        return rightClickMenu;
    }


    //Method to create a right-click (context) menu
    private JPopupMenu AccountDetailsMenu() {
        JPopupMenu rightClickMenu = new JPopupMenu();
        JMenuItem detailItem  = new JMenuItem("展示明细");
        JMenuItem ExportItem  = new JMenuItem("导出");
        detailItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row    = tableAccountSummary.getSelectedRow();
                int column = tableAccountSummary.getSelectedColumn();
                if (row < 0 || column < 0 || row >= tableAccountSummary.getRowCount() || column >= tableAccountSummary.getColumnCount() )
                    return;
                //strCurrentContract = (String) tableAccountSummary.getValueAt(row, 0);
                //System.out.println(strCurrentContract);
                //LoadQTAccDailyReportData(strCurrentContract);
                LoadAccountItemDetails(column);//strCurrentContract);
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
                    export.exportTable(tableAccountSummary, new File(stringfile));
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });
        rightClickMenu.add(detailItem);
        rightClickMenu.add(ExportItem);
        return rightClickMenu;
    }



    //Method to create a right-click (context) menu
    private JPopupMenu createRightClickMenuHeadline() {
        JPopupMenu rightClickMenu = new JPopupMenu();
        JMenuItem ExportItem  = new JMenuItem("导出");

        ExportItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                FileDialog fd = new FileDialog(parentFrame, "保存", FileDialog.SAVE);
                fd.setLocation(500, 350);
                fd.setVisible(true);
                String stringfile = fd.getDirectory()+fd.getFile()+".xls";
                try {
                    ExcelExporter export = new ExcelExporter();
                    export.exportTable(tableProxySummary, new File(stringfile));
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });

        rightClickMenu.add(ExportItem);
        return rightClickMenu;
    }

    //Method to create a right-click (context) menu
    private JPopupMenu createRightClickMenuDailyReport() {
        JPopupMenu rightClickMenu = new JPopupMenu();
        JMenuItem ExportItem  = new JMenuItem("导出");

        ExportItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                FileDialog fd = new FileDialog(parentFrame, "保存", FileDialog.SAVE);
                fd.setLocation(500, 350);
                fd.setVisible(true);
                String stringfile = fd.getDirectory()+fd.getFile()+".xls";
                try {
                    ExcelExporter export = new ExcelExporter();
                    export.exportTable(tableAccDailyReport, new File(stringfile));
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });

        rightClickMenu.add(ExportItem);
        return rightClickMenu;
    }

    private JPopupMenu createRightClickMenuTradeSettlement(){
        JPopupMenu rightClickMenu = new JPopupMenu();
        JMenuItem refreshItem  = new JMenuItem("刷新");
        JMenuItem saveItem  = new JMenuItem("保存选中行");
        refreshItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.out.println(strCurrentContract);
                //ClientProxySummary();
                LoadQTAccDailyReportData(strCurrentContract);
                //LoadAccountItemDetails(strCurrentContract);
            }
        });
        saveItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row    = tableProxySettlement.getSelectedRow();
                int column = tableProxySettlement.getSelectedColumn();
                if (row < 0 || column < 0 || row >= tableProxySettlement.getRowCount() || column >= tableProxySettlement.getColumnCount() )
                    return;
                String settlementDate = ((String) tableProxySettlement.getValueAt(row, 0)).trim();
                String tradeId = ((String) tableProxySettlement.getValueAt(row, 1)).trim();
                String settlementType = ((String) tableProxySettlement.getValueAt(row, 5)).trim();

                SimpleDateFormat ft = new SimpleDateFormat("yyyy-MM-dd");
                try{
                    Date date_update = ft.parse(settlementDate);
                    Date currentDate = new Date();
                    String current_Str = ft.format(currentDate);
                    Date cmp_date = ft.parse(current_Str);
                    if (date_update.before(cmp_date)){
                        String error_msg = "无法修改历史数据！";
                        JOptionPane.showConfirmDialog(null, error_msg, "警示框", JOptionPane.DEFAULT_OPTION);
                        return;
                    }
                }catch(ParseException pe){
                    pe.printStackTrace();
                    String error_msg = "结算日无效！";
                    JOptionPane.showConfirmDialog(null, error_msg, "警示框", JOptionPane.DEFAULT_OPTION);
                    return;
                }

                if (settlementType.equals("期货代持") || settlementType.equals("现金轧差")){
                    SaveTradeSettlementType(settlementDate,tradeId,settlementType);
                }else{
                    String error_msg = "结算模式：" + settlementType + "无效！";
                    JOptionPane.showConfirmDialog(null, error_msg, "警示框", JOptionPane.DEFAULT_OPTION);
                }
            }
        });
        rightClickMenu.add(refreshItem);
        rightClickMenu.add(saveItem);
        return rightClickMenu;
    }
    
    static class HighlightRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            // Get the default rendering component
            Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            // Highlight condition (for example, highlight Age > 30)
            if (column == 2 && (int) value > 30) {
                cell.setBackground(Color.YELLOW); // Highlight color
            } else {
                cell.setBackground(Color.WHITE); // Default color
            }

            return cell;
        }
    }


}
