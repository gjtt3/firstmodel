package Control;
import utility.ConfigManager;
import utility.ExcelExporter;
import utility.MysqlConnection;
import org.json.JSONObject;
import java.util.Iterator;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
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
import java.util.Map;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class PhysicalInventoryPanel extends JPanel {
    private GridBagLayout gbaglayout;
    private GridBagConstraints constraints;
    private String dbSchema;
    private JButton loadButton;
    private JComboBox userCmb;

    private JTable tableAccTrade;
    private DefaultTableModel tableModelAccTrade;

    private JTable tableAccHeadline;
    private DefaultTableModel tableModelAccHeadline;

    private JTable tableAccDailyReport;
    private DefaultTableModel tableModelAccDailyReport;

    private JTable tableAccTradeSettlement;
    private DefaultTableModel tableModelAccTradeSettlement;

    private MysqlConnection conn;
    private Connection conn2;
    
    private JFrame parentFrame;
    private String user_role;
    private String strCurrentTradeId;
    private String tradetype;
    private String pricenominationflag;
    private Vector<String> vector_SettlementType;
    private JComboBox<String> comboBox_SettlementType;

    public PhysicalInventoryPanel(JFrame frame,String user_role) {
        parentFrame = frame;
        this.user_role = user_role;
        //this.dbSchema = ConfigManager.GetConfigManager().getQtAccDB();
        this.dbSchema = ConfigManager.GetConfigManager().getPhysicalDB();
    }

    public void SetConn(MysqlConnection conn) {
        this.conn = conn;
        Connection realConn = conn.getConnection();
        this.conn2 = realConn;        
    }

    public void InitUI(){
        gbaglayout = new GridBagLayout();    //创建GridBagLayout布局管理器
        constraints= new GridBagConstraints();
        setLayout(gbaglayout);    //使用GridBagLayout布局管理器
        constraints.fill=GridBagConstraints.BOTH;    //组件填充显示区域
        constraints.weightx=0.0;    //恢复默认值
        constraints.gridwidth = GridBagConstraints.REMAINDER;    //结束行

        //添加输入框、按钮
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,10,1));
        JLabel userlable = new JLabel("用户:");
        userCmb = new JComboBox();
        userCmb.setSize(200,20);

        loadButton = new JButton("刷新数据");
        JLabel commentlable = new JLabel("表格支持右键展示明细和右键导出");
        InitUserCmb();

        inputPanel.add(userlable);
        inputPanel.add(userCmb);
        inputPanel.add(loadButton);
        inputPanel.add(commentlable);
        constraints.gridwidth=GridBagConstraints.REMAINDER;    //结束行
        gbaglayout.setConstraints(inputPanel,constraints);
        add(inputPanel);
;
        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadButton.setText("Loading....");
                loadButton.setEnabled(false);
                System.out.println("Loading....");
                LoadPhysicalTradeData();
                //LoadQTAccHeadlineData();
                if(strCurrentTradeId != null && !strCurrentTradeId.isEmpty()
                    && tradetype != null && !tradetype.isEmpty()) {    
                    LoadQTAccHeadlineData(strCurrentTradeId);
                    LoadQTAccDailyReportData(strCurrentTradeId,tradetype);
                    LoadQTAccTradeSettlement(strCurrentTradeId,tradetype);
                }
                loadButton.setText("刷新数据");
                loadButton.setEnabled(true);
            }
        });
        loadButton.setText("Loading....");
        loadButton.setEnabled(false);


        tableModelAccTrade = new DefaultTableModel();
        tableAccTrade = new JTable(tableModelAccTrade);
        JScrollPane scrollPanel01 = new JScrollPane(tableAccTrade);

        tableModelAccHeadline = new DefaultTableModel();
        tableAccHeadline = new JTable(tableModelAccHeadline);
        JScrollPane scrollPanel02 = new JScrollPane(tableAccHeadline);

        tableModelAccDailyReport = new DefaultTableModel();
        tableAccDailyReport = new JTable(tableModelAccDailyReport);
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
        tableModelAccTradeSettlement = new DefaultTableModel();
        tableAccTradeSettlement = new JTable(tableModelAccTradeSettlement);
        JScrollPane scrollPanel04 = new JScrollPane(tableAccTradeSettlement);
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
        tableAccTrade.setComponentPopupMenu(createRightClickMenuTrade());
        tableAccHeadline.setComponentPopupMenu(createRightClickMenuHeadline());
        //tableAccDailyReport.setComponentPopupMenu(createRightClickMenuDailyReport());
        //tableAccTradeSettlement.setComponentPopupMenu(clickTradeSettlement());

        vector_SettlementType = new Vector<>();
        vector_SettlementType.add("此日点价");
        vector_SettlementType.add("未点价");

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
        LoadPhysicalTradeData();
        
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
           DFUser = "清特";
        
        // dbSchema = ConfigManager.GetConfigManager().dbUserMap.get(userCmb.getSelectedItem().toString());
        dbSchema = ConfigManager.GetConfigManager().dbUserMap.get(DFUser);
        
        userCmb.addItemListener(new ItemListener(){
            public void itemStateChanged(ItemEvent event) {
                if (event.getStateChange() != ItemEvent.SELECTED) return;

                dbSchema = ConfigManager.GetConfigManager()
                        .dbUserMap.get(userCmb.getSelectedItem().toString());
            }
        });
    }


    private void LoadPhysicalTradeData(){

        //String[] stringArray = {"交易ID","交易日期","交易账户","策略","指数","开始日期","结束日期","数量"};
        String [] stringArray = {"品种","总量","采购","销售","生产"};


        String query= " SELECT a.asset as 品种,sum(c.quantity) as 总量,"+
                      " sum(CASE WHEN b.strategy like '%采购%' THEN c.quantity ELSE 0 END) as 采购,"+
                      " sum(CASE WHEN b.strategy like '%销售%' THEN c.quantity ELSE 0 END) as 销售,"+
                      " sum(CASE WHEN b.strategy like '%生产%' THEN c.quantity ELSE 0 END) as 生产"+
                      " from "+ this.dbSchema +".trade_future_physical c "+
                      " join (select * from fundamental.spotindex_definition where type ='price') a "+
                      " join (select * from "+ this.dbSchema +".trade_physicalswap) b "+
                      " on c.instrument = a.note and c.parent_id= b.trade_id"+
                      " group by a.asset";

        System.out.println(query);
        tableModelAccTrade.setRowCount(0);
        tableModelAccTrade.setColumnIdentifiers(stringArray);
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
                        if (columnNames[i-1].equals("contract1")){
                            String w1 = resultSet.getObject(columnCount+1).toString();
                            row[i-1] = w1+"*"+ row[i-1];
                        }
                        else if (columnNames[i-1].equals("contract2")){
                            String w2 = resultSet.getObject(columnCount+2).toString();
                            row[i-1] = w2+"*"+ row[i-1];
                        }
                    
                    }
                }
                tableModelAccTrade.addRow(row);
            }
            TableFormat(tableAccTrade, columnCount,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    private void LoadQTAccHeadlineData(String TradeId0){
        String[] stringArray = {
            "交易ID", "用户","交易日期", "账户", "交易账户", "策略",
            "腿", "资产", "方向", "指数","价格调整",
            "开始日期", "结束日期", "数量", "生产比例","含点价"
        };

        String query = "SELECT trade_id, client_id, trade_date, account, tradingaccount, strategy, details " +
                    "FROM " + this.dbSchema + ".trade_physicalswap " +
                    "WHERE asset = '" + TradeId0 + "' " +
                    "ORDER BY trade_date DESC";

        System.out.println(query);

        tableModelAccHeadline.setRowCount(0);
        tableModelAccHeadline.setColumnIdentifiers(stringArray);

        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null) return;

        try {
            while (resultSet.next()) {
                String tradeId     = resultSet.getString("trade_id");
                String clientId    = resultSet.getString("client_id");
                String tradeDateDb = resultSet.getString("trade_date");
                String account     = resultSet.getString("account");
                String taccount    = resultSet.getString("tradingaccount");
                String strategy    = resultSet.getString("strategy");
                String detailsJson = resultSet.getString("details");

                if (detailsJson == null || detailsJson.isBlank()) {
                    continue;
                }

                try {
                    JSONObject root = new JSONObject(detailsJson);

                    // Top-level fields
                    String quantity  = root.optString("quantity", "");
                    String pricenomi = root.optString("withpricenomination", "false");
                    if (account == null || account.isBlank()) {
                        account = root.optString("account", "");
                    }
                    if (strategy == null || strategy.isBlank()) {
                        strategy = root.optString("strategy", "");
                    }

                    JSONObject legsNode = root.optJSONObject("Legs");
                    if (legsNode == null) continue;

                    // Iterate all legs (Leg1, Leg2, ...)
                    Iterator<String> keys = legsNode.keys();
                    while (keys.hasNext()) {
                        String legKey = keys.next();

                        if ("numoflegs".equals(legKey)) continue;

                        JSONObject leg = legsNode.getJSONObject(legKey);

                        String assetName = leg.optString("assetname", "");
                        String direction = leg.optString("direction", "");
                        String startDate = leg.optString("startdate", "");
                        String endDate   = leg.optString("enddate", "");
                        String tradeDate = leg.optString("tradedate", tradeDateDb);
                        String prodRatio = leg.optString("productionratio", "1");
                        String valueAdj  = leg.optString("valueadj", "0");
                        

                        // Prefer valueindex when priceindex is "fixedprice"
                        String indexName = leg.optString("priceindex", "");
                        if ("fixedprice".equalsIgnoreCase(indexName) || indexName.isBlank()) {
                            indexName = leg.optString("valueindex", "");
                        }

                        Object[] row = {
                            tradeId,
                            clientId,
                            tradeDate,
                            account,
                            taccount,
                            strategy,
                            legKey,
                            assetName,
                            direction,
                            indexName,
                            valueAdj,
                            startDate,
                            endDate,
                            quantity,
                            prodRatio,
                            pricenomi
                        };
                        tableModelAccHeadline.addRow(row);
                        tradetype = strategy;
                        pricenominationflag = pricenomi;
                    }

                } catch (Exception e) {
                    System.out.println("JSON parse error for trade " + tradeId + " → " + e.getMessage());
                }
            }

            TableFormat(tableAccHeadline, stringArray.length, true);

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        } finally {
            this.conn.ReleaseStatement();
        }
    }

    private void LoadQTAccDailyReportData(String tradeId,String tradetype){

        String query;
        String[] stringArray;

        stringArray = new String[]{"结算日","品种","当日结算量", "累计总量","未结算量","未定价量","累计损益"};
        query = " SELECT date,\n"+
                " 品种,\n"+
                " 当日结算量,\n"+
                " SUM(当日结算量) OVER (ORDER BY date) AS 累计总量,\n"+
                " 未结算量,\n"+
                " 未定价量,\n"+
                " 累计损益\n"+
                " FROM (\n"+
                " select date,asset as 品种,\n"+
                " sum(settlement) as 当日结算量,\n"+
                " sum(non_settle_amount) as 未结算量,\n"+
                " sum(unpricedamount) as 未定价量,\n"+
                " sum(cum_settlement) as 总结算量,\n"+
                " sum(cumpnl) as 累计损益\n"+
                " from fsp_uat4.swapsettlement S \n"+
                " where asset ='"+tradeId+"' \n"+
                " group by date,asset) d\n"+
                " order by date desc";
        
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
                    }
                }
                tableModelAccDailyReport.addRow(row);
            }
            TableFormat(tableAccDailyReport, columnCount,true);
            tableAccDailyReport.setDefaultRenderer(Object.class, new HighlightRenderer());

            tableAccDailyReport.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) { maybeShowPopup(e); }
                @Override
                public void mouseReleased(MouseEvent e) { maybeShowPopup(e); }
            
                private void maybeShowPopup(MouseEvent e) {
                    if (!e.isPopupTrigger()) return;
                    int row = tableAccDailyReport.rowAtPoint(e.getPoint());
                    if (row < 0) return;
                    tableAccDailyReport.setRowSelectionInterval(row, row);
            
                    int modelRow = tableAccDailyReport.convertRowIndexToModel(row);
                    String date  = String.valueOf(tableModelAccDailyReport.getValueAt(modelRow, 0));
                    String asset = String.valueOf(tableModelAccDailyReport.getValueAt(modelRow, 1));
            
                    JPopupMenu menu = new JPopupMenu();
                    JMenuItem detail = new JMenuItem("查看 " + date + " 明细");
                    detail.addActionListener(ev -> showSettlementDetail(date, asset));
                    menu.add(detail);
                    menu.show(e.getComponent(), e.getX(), e.getY());
                }
            });
    


        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    private void LoadQTAccTradeSettlement(String tradeId,String tradetype){
        String query;
        String[] stringArray;

        //stringArray = new String[]{"结算日","品种","类别","现货价格","结算价格","结算吨数","未定价数量","入库数量","点价与否","点价数量"};

        stringArray = new String[]{"结算日","品种","总库存","套保头寸","合同头寸",
                                  "采购","销售","生产","合同损益","总损益","采销合同","库存损益","点价盈亏","套保盈亏"};
        query = "SELECT d.trade_date, \n"+
                " d.asset,\n"+
                " d.采购 + d.销售 + d.生产+a.合同头寸 AS 现货库存,\n"+
                " a.套保头寸,\n"+
                " a.合同头寸,\n"+
                " d.采购,\n"+
                " d.销售,\n"+
                " d.生产,\n"+
                " a.合同损益,\n"+
                " SUM(d.合同浮盈亏 + d.库存损益 + d.点价损益) OVER (ORDER BY d.trade_date) AS 现货总盈亏,\n"+
                " SUM(d.合同浮盈亏) OVER (ORDER BY d.trade_date) AS 合同累计盈亏,\n"+
                " SUM(d.库存损益) OVER (ORDER BY d.trade_date) AS 库存累计盈亏,\n"+
                " SUM(d.点价损益) OVER (ORDER BY d.trade_date) AS 点价累计盈亏,\n"+
                " SUM(a.套保损益) OVER (ORDER BY a.trade_date) AS 套保累计盈亏 \n"+                
                " FROM (\n"+
                    " SELECT \n"+ 
                        " c.trade_date, \n"+
                        " c.asset, \n"+
                        " SUM(CASE WHEN b.strategy LIKE '%采购%' THEN c.quantity / 2 ELSE 0 END) AS 采购, \n"+
                        " SUM(CASE WHEN b.strategy LIKE '%销售%' THEN c.quantity / 2 ELSE 0 END) AS 销售, \n"+
                        " SUM(CASE WHEN b.strategy LIKE '%生产%' THEN c.quantity / 2 ELSE 0 END) AS 生产, \n"+
                        " SUM(CASE WHEN c.dealtype = 'GenSwap' THEN c.total_pnl ELSE 0 END) AS 合同浮盈亏, \n"+
                        " SUM(CASE WHEN c.dealtype = 'Future' AND c.strategy = '库存' THEN c.total_pnl ELSE 0 END) AS 库存损益, \n"+
                        " SUM(CASE WHEN c.dealtype = 'Future' AND c.strategy = '点价' THEN c.total_pnl ELSE 0 END) AS 点价损益 \n"+
                    " FROM fsp_uat4.pnltable2 c \n"+
                    " JOIN fsp_uat4.trade_physicalswap b  \n"+
                    " ON c.parent_id = b.trade_id \n"+
                    " GROUP BY c.asset, c.trade_date ) d \n"+
                " LEFT JOIN ( \n"+
                "     SELECT trade_date, \n"+
                "         asset, \n"+
                "         SUM(CASE WHEN dealtype = 'Future' AND contract_type = 'futureindex' THEN delta ELSE 0 END) AS 套保头寸,\n"+
                "         SUM(CASE WHEN dealtype = 'Future' AND contract_type = 'futureindex' THEN total_pnl ELSE 0 END) AS 套保损益,\n"+   
                "         SUM(CASE WHEN dealtype = 'GenSwap' AND contract_type = 'basisindex' THEN delta ELSE 0 END) AS 合同头寸,\n"+  
                "         SUM(CASE WHEN dealtype = 'GenSwap' THEN total_pnl ELSE 0 END) AS 合同损益\n"+               
                "     FROM fsp_uat4.pnltable2 \n"+
                "     GROUP BY asset, trade_date) a  \n"+
                " ON d.asset = a.asset AND d.trade_date = a.trade_date \n"+
                " where a.asset = '"+tradeId+"'  \n"+
                " ORDER BY d.trade_date DESC; ";
         
        System.out.println(query);
        tableModelAccTradeSettlement.setRowCount(0);
        tableModelAccTradeSettlement.setColumnIdentifiers(stringArray);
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
                tableModelAccTradeSettlement.addRow(row);
            }
            if (!tradetype.equals("生产")){
                tableAccTradeSettlement.getColumnModel().getColumn(columnCount-2).setCellEditor(new DefaultCellEditor(comboBox_SettlementType));
                tableAccTradeSettlement.getColumnModel().getColumn(columnCount-1).setCellEditor(new DefaultCellEditor(new JTextField()));
            }
            
            TableFormat(tableAccTradeSettlement, columnCount,true);
            tableAccTradeSettlement.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) { maybeShowPopup(e); }
                @Override
                public void mouseReleased(MouseEvent e) { maybeShowPopup(e); }
            
                private void maybeShowPopup(MouseEvent e) {
                    if (!e.isPopupTrigger()) return;
                    int row = tableAccTradeSettlement.rowAtPoint(e.getPoint());
                    if (row < 0) return;
                    tableAccTradeSettlement.setRowSelectionInterval(row, row);
            
                    int modelRow = tableAccTradeSettlement.convertRowIndexToModel(row);
                    String date = String.valueOf(tableModelAccTradeSettlement.getValueAt(modelRow, 0));
                    String asset = String.valueOf(tableModelAccTradeSettlement.getValueAt(modelRow, 1));
            
                    JPopupMenu menu = new JPopupMenu();
                    JMenuItem detail = new JMenuItem("查看 " + date + " 库存明细");
                    detail.addActionListener(ev -> showPhysicalDetail(date, asset));
                    menu.add(detail);
                    menu.show(e.getComponent(), e.getX(), e.getY());
                }
            });

        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }


    private void showSettlementDetail(String date, String asset) {
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) return;
    
        String[] cols = {"结算日", "品种", "合约", "trade_id", "结算量", "未结算量", "未定价量", "累计损益"};
        String query =
            "SELECT date, asset, contract, trade_id, " +
            "settlement, non_settle_amount, unpricedamount, cumpnl " +
            "FROM fsp_uat4.swapsettlement " +
            "WHERE asset = '" + asset + "' AND date = '" + date + "' " +
            "ORDER BY contract, trade_id";
    
        DefaultTableModel detailModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable detailTable = new JTable(detailModel);
        detailTable.setAutoCreateRowSorter(true);
    
        ResultSet rs = this.conn.Query(query);
        if (rs == null) return;
        try {
            while (rs.next()) {
                detailModel.addRow(new Object[]{
                    rs.getString("date"),
                    rs.getString("asset"),
                    rs.getString("contract"),
                    rs.getString("trade_id"),
                    rs.getObject("settlement"),
                    rs.getObject("non_settle_amount"),
                    rs.getObject("unpricedamount"),
                    rs.getObject("cumpnl")
                });
            }
        } catch (SQLException ex) {
            System.out.println(ex.getMessage());
            return;
        } finally {
            this.conn.ReleaseStatement();
        }
    
        JFrame frame = new JFrame(asset + " 结算明细 " + date);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.add(new JScrollPane(detailTable));
        frame.setSize(900, 480);
        frame.setLocationRelativeTo(tableAccDailyReport);
        frame.setVisible(true);
    }

    private void showPhysicalDetail(String date, String asset) {
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) return;
    
        String[] cols = {"日期", "品种", "parent_id", "数量", "损益"};
        String query = " SELECT DATE(trade_date) as tradedate, asset, parent_id,\n"+
                " sum(case when contract_type like '%futureindex' then quantity else 0 end) as quantity,\n"+
                " sum(total_pnl) as total_pnl\n"+
                " FROM fsp_uat4.pnltable2 \n"+
                " WHERE asset = '"+asset+"' AND DATE(trade_date) = '"+date+"' \n"+
                " GROUP BY asset, parent_id,DATE(trade_date) ";
    
        DefaultTableModel detailModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable detailTable = new JTable(detailModel);
        detailTable.setAutoCreateRowSorter(true);
    
        ResultSet rs = this.conn.Query(query);
        if (rs == null) return;
        try {
            while (rs.next()) {
                detailModel.addRow(new Object[]{
                    rs.getString("tradedate"),
                    rs.getString("asset"),
                    rs.getString("parent_id"),
                    rs.getObject("quantity"),
                    rs.getObject("total_pnl")
                });
            }
        } catch (SQLException ex) {
            System.out.println(ex.getMessage());
            return;
        } finally {
            this.conn.ReleaseStatement();
        }
    
        JFrame frame = new JFrame(asset + " 库存明细 " + date);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.add(new JScrollPane(detailTable));
        frame.setSize(860, 460);
        frame.setLocationRelativeTo(tableAccTradeSettlement);
        frame.setVisible(true);
    }

    private boolean SaveTradeSettlementType(String settlementDate,String tradeId,
        String settlementType,String nominate_qty,String nominate_price,String client_id,
        String account,String tradingaccount,String priceindex){
        String stMode = "physical";
        if (settlementType.equals("此日点价"))
            stMode = "nominated";
        String Strategy = "点价";
        String prelim_Trade_ID = tradeId+"-"+settlementDate;

        String query = "update "+ this.dbSchema +".swapsettlement set action_type = '"+ stMode + "',update_time = now(),\n" +
                "nomination_qty="+nominate_qty+" where trade_id = '" + tradeId +"' and left(date,10) = '"+ settlementDate +"'";
        System.out.println(query);
        Boolean result = this.conn.Update(query);
        query = "select count(trade_id) as numobs from "+this.dbSchema+".swapsettlement where trade_id like '"+prelim_Trade_ID+"%'";
        ResultSet resultSet = this.conn.Query(query);
        String numObs;


        query = "INSERT IGNORE INTO " + this.dbSchema + ".trade_future_physical"
        + " (`client_id`,`account`,`tradingaccount`,`trade_id`,`parent_id`,"
        + " `date`,`strategy`,`instrument`,`indexname`,"
        + " `price`,`quantity`,`fee`)"
        + " VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";

        try (PreparedStatement ps = conn2.prepareStatement(query)) {
            ps.setString(1, client_id);
            ps.setString(2, account);
            ps.setString(3, tradingaccount);
            ps.setString(4, prelim_Trade_ID);
            ps.setString(5, tradeId);

            // date: use a real SQL date, not a raw string
            ps.setDate(6, java.sql.Date.valueOf(settlementDate)); // settlementDate must be "yyyy-MM-dd"

            ps.setString(7, Strategy);
            ps.setString(8, priceindex);
            ps.setString(9, priceindex);

            ps.setBigDecimal(10, new java.math.BigDecimal(nominate_price));
            ps.setBigDecimal(11, new java.math.BigDecimal(nominate_qty));
            ps.setBigDecimal(12, java.math.BigDecimal.ZERO);

            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("SQL: " + query);
            System.err.println("date=" + settlementDate
                    + " price=" + nominate_price
                    + " qty=" + nominate_qty);
        }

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
                int row    = tableAccTrade.getSelectedRow();
                int column = tableAccTrade.getSelectedColumn();
                if (row < 0 || column < 0 || row >= tableAccTrade.getRowCount() || column >= tableAccTrade.getColumnCount() )
                    return;
                strCurrentTradeId = (String) tableAccTrade.getValueAt(row, 0);
                //tradetype = (String) tableAccTrade.getValueAt(row,5);// 3);
                //pricenominationflag = (String) tableAccTrade.getValueAt(row,15);// 3);
                System.out.println(strCurrentTradeId);
                LoadQTAccHeadlineData(strCurrentTradeId);
                LoadQTAccDailyReportData(strCurrentTradeId,tradetype);
                LoadQTAccTradeSettlement(strCurrentTradeId,tradetype);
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
                    export.exportTable(tableAccTrade, new File(stringfile));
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
                    export.exportTable(tableAccHeadline, new File(stringfile));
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

    private JPopupMenu clickTradeSettlement(){
        JPopupMenu rightClickMenu = new JPopupMenu();
        JMenuItem refreshItem  = new JMenuItem("刷新");
        JMenuItem saveItem  = new JMenuItem("保存选中行");
        refreshItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.out.println(strCurrentTradeId);
                LoadQTAccHeadlineData(strCurrentTradeId);
                LoadQTAccDailyReportData(strCurrentTradeId,tradetype);
                LoadQTAccTradeSettlement(strCurrentTradeId,tradetype);
            }
        });
        saveItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row    = tableAccTradeSettlement.getSelectedRow();
                int column = tableAccTradeSettlement.getSelectedColumn();
                if (row < 0 || column < 0 || row >= tableAccTradeSettlement.getRowCount() || column >= tableAccTradeSettlement.getColumnCount() )
                    return;
                String settlementDate = ((String) tableAccTradeSettlement.getValueAt(row, 0)).trim();
                String tradeId = ((String) tableModelAccHeadline.getValueAt(0, 0)).trim();
                String clientId= ((String) tableModelAccHeadline.getValueAt(0, 1)).trim();
                
                String account = ((String) tableModelAccHeadline.getValueAt(0, 3)).trim();
                String taccount= ((String) tableModelAccHeadline.getValueAt(0, 4)).trim();
                String priceindex     = ((String) tableModelAccHeadline.getValueAt(0, 9)).trim();
                String settlementPrice= ((String) tableAccTradeSettlement.getValueAt(row, 2)).trim();
                String settlementType = ((String) tableAccTradeSettlement.getValueAt(row, 5)).trim();
                String nominate_qty   = ((String) tableAccTradeSettlement.getValueAt(row, 6)).trim();

                SimpleDateFormat ft = new SimpleDateFormat("yyyy-MM-dd");
                try{
                    Date date_update = ft.parse(settlementDate);
                    Date currentDate = new Date();
                    String current_Str = ft.format(currentDate);
                    Date cmp_date = ft.parse(current_Str);
                    //if (date_update.before(cmp_date)){
                    //    String error_msg = "无法修改历史数据！";
                    //    JOptionPane.showConfirmDialog(null, error_msg, "警示框", JOptionPane.DEFAULT_OPTION);
                    //    return;
                    //}
                }catch(ParseException pe){
                    pe.printStackTrace();
                    String error_msg = "结算日无效！";
                    JOptionPane.showConfirmDialog(null, error_msg, "警示框", JOptionPane.DEFAULT_OPTION);
                    return;
                }

                if (settlementType.equals("未点价") || settlementType.equals("此日点价")){
                    SaveTradeSettlementType(settlementDate,tradeId,settlementType,nominate_qty,settlementPrice,
                      clientId,account,taccount,priceindex);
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
