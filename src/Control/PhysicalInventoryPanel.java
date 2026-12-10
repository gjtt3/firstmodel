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
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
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
    private JTextField startDateField;
    private JTextField endDateField;

    // 累计损益
    private final String[] CUMULATIVE_PNL_COLUMNS = {
        "结算日", "品种", "期货价", "基差", 
        "现货总盈亏", "库存累计盈亏", "采购合同累计盈亏", "销售合同累计盈亏",
        "加工利润累计盈亏", "套保累计盈亏","初始库存累计盈亏", "基差累计盈亏", "套保后盈亏"
    };

    // 库存存量（累积库存水平）
    private final String[] STOCK_LEVEL_COLUMNS = {
        "结算日", "品种","期货价", "基差", 
        "现货库存", "昨日库存",
        "采购", "销售", "生产","初始库存",
        "采销在途", "生产计划用量", "基差头寸", "套保头寸"
    };

    // 每日库存增量
    private final String[] DAILY_QTY_DELTA_COLUMNS = {
        "结算日", "品种","期货价", "基差", 
        "库存增量", "采购增量", "销售增量", "生产增量"
    };

    // 每日损益
    private final String[] DAILY_PNL_COLUMNS = {
        "结算日", "品种","期货价", "基差", 
        "每日库存损益", "每日采购合同损益", "每日销售合同损益", "每日加工利润",
        "每日套保损益", "每日基差损益", "每日现货损益", "每日套保后损益"
    };

    // 全部变量
    private final String[] ALL_COLUMNS = {
        "结算日", "品种","期货价", "基差", 
        "现货库存", "昨日库存",
        "采购", "销售", "生产","初始库存",
        "采销在途", "生产计划用量", "基差头寸", "套保头寸",
        "库存增量", "采购增量", "销售增量", "生产增量",
        "每日库存损益", "每日采购合同损益", "每日销售合同损益", "每日加工利润",
        "每日套保损益", "每日基差损益", "每日现货损益", "每日套保后损益",
        "现货总盈亏", "库存累计盈亏", "采购合同累计盈亏", "销售合同累计盈亏",
        "加工利润累计盈亏", "初始库存累计盈亏","套保累计盈亏", "基差累计盈亏", "套保后盈亏"
    };


    private final Map<String, Integer> COLUMN_INDEX_MAP = new HashMap<String, Integer>() {{
        put("结算日", 0);
        put("品种", 1);
        put("现货库存", 2);
        put("昨日库存", 3);
        put("库存增量", 4);
        put("采购", 5);
        put("采购增量", 6);
        put("销售", 7);
        put("销售增量", 8);
        put("生产", 9);
        put("生产增量", 10);
        put("采销在途", 11);
        put("生产计划用量", 12);
        put("基差头寸", 13);
        put("套保头寸", 14);
        put("每日库存损益", 15);
        put("每日采购合同损益", 16);
        put("每日销售合同损益", 17);
        put("每日加工利润", 18);
        put("每日套保损益", 19);
        put("每日基差损益", 20);
        put("每日现货损益", 21);
        put("每日套保后损益", 22);
        put("现货总盈亏", 23);
        put("库存累计盈亏", 24);
        put("采购合同累计盈亏", 25);
        put("销售合同累计盈亏", 26);
        put("加工利润累计盈亏", 27);
        put("初始库存累计盈亏", 28);
        put("套保累计盈亏", 29);
        put("基差累计盈亏", 30);
        put("套保后盈亏", 31);
        put("期货价", 32);
        put("基差", 33);        
        put("初始库存", 34);                
    }};

    private JComboBox<String> sectionCombo;  // 板块选择

    public PhysicalInventoryPanel(JFrame frame,String user_role) {
        parentFrame = frame;
        this.user_role = user_role;
        this.dbSchema = ConfigManager.GetConfigManager().getPhysicalDB();
    }

    public void SetConn(MysqlConnection conn) {
        this.conn = conn;
        Connection realConn = conn.getConnection();
        this.conn2 = realConn;        
    }

    public void InitUI(){
        gbaglayout = new GridBagLayout();
        constraints= new GridBagConstraints();
        setLayout(gbaglayout);
        constraints.fill=GridBagConstraints.BOTH;
        constraints.weightx=0.0;
        constraints.gridwidth = GridBagConstraints.REMAINDER;


        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,10,1));
        JLabel userlable = new JLabel("用户:");
        userCmb = new JComboBox();
        userCmb.setSize(200,20);
        // Inside InitUI(), after creating the inputPanel and before adding the loadButton:
        JLabel startDateLabel = new JLabel("开始日期:");
        startDateField = new JTextField(10);
        startDateField.setText("2026-11-01");   // default
        
        JLabel endDateLabel = new JLabel("结束日期:");
        endDateField = new JTextField(10);
        endDateField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))); // 
        
        startDateField.setText("2026-11-01");   // default
        inputPanel.add(startDateLabel);
        inputPanel.add(startDateField);
        inputPanel.add(endDateLabel);
        inputPanel.add(endDateField);

        loadButton = new JButton("刷新数据");
        JLabel commentlable = new JLabel("表格支持右键展示明细和右键导出");
        InitUserCmb();

        inputPanel.add(userlable);
        inputPanel.add(userCmb);
        inputPanel.add(loadButton);
        inputPanel.add(commentlable);
        constraints.gridwidth=GridBagConstraints.REMAINDER;
        gbaglayout.setConstraints(inputPanel,constraints);
        add(inputPanel);

        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadButton.setText("Loading....");
                loadButton.setEnabled(false);
                System.out.println("Loading....");
                LoadPhysicalTradeData();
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

        // 更新板块下拉框选项
        sectionCombo = new JComboBox<>(new String[]{
            "全部变量",
            "每日损益",
            "每日库存增量",
            "累计损益",
            "库存存量"
        });

        sectionCombo.setSelectedItem("全部板块");
        sectionCombo.addActionListener(e -> {
            if (strCurrentTradeId != null && !strCurrentTradeId.isEmpty() && tradetype != null && !tradetype.isEmpty()) {
                String section = (String) sectionCombo.getSelectedItem();
                LoadQTAccTradeSettlement(strCurrentTradeId, tradetype, section);
            }
        });
        tradeSettlementPanel.add(new JLabel("板块:"));
        tradeSettlementPanel.add(sectionCombo);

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

        constraints.weightx=1;
        constraints.weighty=1;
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

        tableAccTrade.setComponentPopupMenu(createRightClickMenuTrade());
        tableAccHeadline.setComponentPopupMenu(createRightClickMenuHeadline());

        vector_SettlementType = new Vector<>();
        vector_SettlementType.add("此日点价");
        vector_SettlementType.add("未点价");

        comboBox_SettlementType = new JComboBox<String>(vector_SettlementType);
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

    private void InitUserCmb(){
        List<String> userList = ConfigManager.GetConfigManager().getUserList(this.user_role,false);
        for (int i = 0; i < userList.size(); i++){
            userCmb.addItem(userList.get(i));
        }
        String DFUser = userCmb.getSelectedItem().toString();
        if (DFUser.equals("绿盟"))
           DFUser = "雨哲";
        if (DFUser.equals("清特"))
           DFUser = "清特";
        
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
        String [] stringArray = {"品种","总量","采购","销售","生产","初始库存"};

        String query= " SELECT a.asset as 品种,sum(c.quantity) as 总量,"+
                      " sum(CASE WHEN b.strategy like '%采购%' THEN c.quantity ELSE 0 END) as 采购,"+
                      " sum(CASE WHEN b.strategy like '%销售%' THEN c.quantity ELSE 0 END) as 销售,"+
                      " sum(CASE WHEN b.strategy like '%生产%' THEN c.quantity ELSE 0 END) as 生产,"+
                      " sum(CASE WHEN b.strategy like '%库存%' THEN c.quantity ELSE 0 END) as 初始库存"+
                      " from "+ this.dbSchema +".trade_future_physical c "+
                      " join (select distinct asset,indexname from fsp_sh.pnltable2) a "+
                      " join (select * from "+ this.dbSchema +".trade_physicalswap) b "+
                      " on c.instrument = a.indexname and c.parent_id= b.trade_id"+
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
                    if ((columnTypes[i-1].equals("DOUBLE")||columnTypes[i-1].equals("DECIMAL") )){
                        row[i - 1] = String.format("%.2f", resultSet.getObject(i));
                    }
                    else if ((columnTypes[i-1].equals("DATETIME") )){
                        Date tmpDate = resultSet.getDate(columnNames[i-1]);
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                        String formattedDate = dateFormat.format(tmpDate);
                        row[i - 1] = formattedDate;
                    }
                    else{
                        row[i - 1] = resultSet.getObject(i).toString();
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
                " from " + this.dbSchema + ".swapsettlement S \n"+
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
                    if ((columnTypes[i-1].equals("DOUBLE")||columnTypes[i-1].equals("DECIMAL") )){
                        row[i - 1] = String.format("%.2f", resultSet.getObject(i));
                    }
                    else if ((columnTypes[i-1].equals("DATETIME") )){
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

    // 2参数重载，默认全部板块
    private void LoadQTAccTradeSettlement(String tradeId, String tradetype) {
        String section = (sectionCombo != null && sectionCombo.getSelectedItem() != null) 
                         ? (String) sectionCombo.getSelectedItem() 
                         : "全部板块";
        LoadQTAccTradeSettlement(tradeId, tradetype, section);
    }

    private void LoadQTAccTradeSettlement(String tradeId, String tradetype, String section) {
        // 改为从视图读取
        // String query = "SELECT " +
        //     "a.trade_date AS 结算日, a.asset AS 品种, " +
        //     "a.现货库存, a.昨日库存, a.库存增量, " +
        //     "a.采购, a.采购增量, a.销售, a.销售增量, a.生产, a.生产增量," +
        //     "a.采销在途, a.生产计划用量, a.基差头寸, a.套保头寸, " +
        //     "a.每日库存损益, a.每日采购合同损益, a.每日销售合同损益, a.每日加工利润, " +
        //     "a.每日套保损益, a.每日基差损益, a.每日现货损益, a.每日套保后损益, " +
        //     "a.现货总盈亏, a.库存累计盈亏, a.采购合同累计盈亏, a.销售合同累计盈亏, " +
        //     "a.加工利润累计盈亏, a.初始库存累计盈亏, a.套保累计盈亏, a.基差累计盈亏, a.套保后盈亏, "+
        //     "b.future as 期货价, b.basis as 基差, a.初始库存 From (" +
        //     "select * FROM " + this.dbSchema + ".v_spot_inventory_summary " +
        //     "WHERE asset = '" + tradeId + "' " +
        //     "ORDER BY trade_date DESC ) a join "+
        //     "(select * from " + this.dbSchema + ".v_pnltable_asset_price) b "+
        //     "on a.trade_date = b.trade_date and a.asset=b.asset ";

        String startDate = (startDateField != null && !startDateField.getText().trim().isEmpty())
                        ? startDateField.getText().trim()
                        : "2026-11-01";

        String endDate = (endDateField != null && !endDateField.getText().trim().isEmpty())
                        ? endDateField.getText().trim()
                        : LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        String query = "CALL " + this.dbSchema + ".sp_spot_inventory_window('"
            + startDate + "', '" + endDate + "', '" + tradeId + "');";

        System.out.println(query);
        tableModelAccTradeSettlement.setRowCount(0);

        String[] targetColumns;
        switch (section) {
            case "每日损益":
                targetColumns = DAILY_PNL_COLUMNS;
                break;
            case "每日库存增量":
                targetColumns = DAILY_QTY_DELTA_COLUMNS;
                break;
            case "累计损益":
                targetColumns = CUMULATIVE_PNL_COLUMNS;
                break;
            case "库存存量":
                targetColumns = STOCK_LEVEL_COLUMNS;
                break;
            case "全部变量":
                targetColumns = DAILY_PNL_COLUMNS;
                break;                
            default:
                targetColumns = DAILY_PNL_COLUMNS;
                break;
        }
        
        tableModelAccTradeSettlement.setColumnIdentifiers(targetColumns);

        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null) return;

        try {
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            String[] columnTypes = new String[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                columnTypes[i - 1] = metaData.getColumnTypeName(i);
            }
            while (resultSet.next()) {
                Object[] fullRow = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    if (resultSet.getObject(i) == null) continue;
            
                    if ("DOUBLE".equals(columnTypes[i - 1]) || "DECIMAL".equals(columnTypes[i - 1])) {
                        // 千分位 + 只显示整数
                        double val = resultSet.getDouble(i);
                        fullRow[i - 1] = String.format("%,.0f", val);
                    } else if ("DATETIME".equals(columnTypes[i - 1]) || "DATE".equals(columnTypes[i - 1])) {
                        Date tmpDate = resultSet.getDate(i);
                        if (tmpDate != null) {
                            fullRow[i - 1] = new SimpleDateFormat("yyyy-MM-dd").format(tmpDate);
                        }
                    } else {
                        fullRow[i - 1] = resultSet.getObject(i).toString();
                    }
                }

                Object[] filteredRow = new Object[targetColumns.length];
                for (int j = 0; j < targetColumns.length; j++) {
                    Integer srcIdx = COLUMN_INDEX_MAP.get(targetColumns[j]);
                    if (srcIdx != null && srcIdx < fullRow.length) {
                        filteredRow[j] = fullRow[srcIdx];
                    }
                }
                tableModelAccTradeSettlement.addRow(filteredRow);
            }

            int displayColCount = targetColumns.length;
            TableFormat(tableAccTradeSettlement, displayColCount, true);
            // 鼠标右键菜单（结算日、品种仍在前两列）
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

                    // 原有：查看明细
                    JMenuItem detail = new JMenuItem("查看 " + date + " 库存明细");
                    detail.addActionListener(ev -> showPhysicalDetail(date, asset));
                    menu.add(detail);

                    // 新增：绘制选中列
                    JMenuItem plotItem = new JMenuItem("绘制选中列");
                    plotItem.addActionListener(ev -> {
                        int col = tableAccTradeSettlement.getSelectedColumn();
                        if (col < 0) {
                            JOptionPane.showMessageDialog(tableAccTradeSettlement,
                                "请先选中一列", "提示", JOptionPane.INFORMATION_MESSAGE);
                            return;
                        }
                        plotSettlementColumn(col);
                    });
                    menu.add(plotItem);

                    menu.show(e.getComponent(), e.getX(), e.getY());
                }
            });

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        } finally {
            this.conn.ReleaseStatement();
        }
    }

    private void showSettlementDetail(String date, String asset) {
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) return;
    
        String[] cols = {"结算日", "品种", "合约", "trade_id", "结算量", "未结算量", "未定价量", "累计损益"};
        String query =
            "SELECT date, asset, contract, trade_id, " +
            "settlement, non_settle_amount, unpricedamount, cumpnl " +
            "FROM " + this.dbSchema + ".swapsettlement " +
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

        String[] stockCols = {"日期", "品种", "策略", "源头合同", "当日敞口变化", "当日损益", "敞口存量", "库存价值", "敞口累计损益"};
        String stockQuery =
            "WITH daily AS (" +
            "  SELECT DATE(trade_date) AS tradedate, asset, strategy, parent_id," +
            "    SUM(CASE WHEN contract_type='basisindex' THEN quantity-quantity1 ELSE 0 END) AS daily_exposure_change," +
            "    SUM(total_pnl) AS daily_pnl," +
            "    SUM(CASE WHEN contract_type='basisindex' THEN quantity ELSE 0 END) AS exposure_stock," +
            "    SUM(pv) AS inventory_value," +
            "    SUM(SUM(total_pnl)) OVER (PARTITION BY asset, strategy, parent_id ORDER BY DATE(trade_date)) AS cumulative_pnl" +
            "  FROM " + this.dbSchema + ".pnltable2" +
            "  WHERE asset='" + asset + "' AND DATE(trade_date)<='" + date + "'" +
            "    AND contract_type IN ('basisindex','spotfutureindex') AND strategy IN ('库存')" +
            "    AND dealtype = 'Future'" +
            "  GROUP BY asset, strategy, parent_id, DATE(trade_date)" +
            ") SELECT tradedate, asset, strategy, parent_id," +
            "    daily_exposure_change, daily_pnl, exposure_stock, inventory_value, cumulative_pnl" +
            "  FROM daily WHERE tradedate='" + date + "' ORDER BY strategy DESC";

        JTable stockTable = createDetailTable(stockQuery, stockCols);
    
        // ========== 2. 采购/销售/生产表 ==========
        String[] physicalCols = {"日期", "品种", "策略", "源头合同", "当日敞口变化", "当日损益", "敞口存量", "合同价值", "敞口累计损益"};
        String physicalQuery =
            "WITH daily AS (" +
            "  SELECT DATE(trade_date) AS tradedate, asset, strategy, parent_id," +
            "    SUM(CASE WHEN contract_type='basisindex' THEN quantity-quantity1 ELSE 0 END) AS daily_exposure_change," +
            "    SUM(total_pnl) AS daily_pnl," +
            "    SUM(CASE WHEN contract_type='basisindex' THEN quantity ELSE 0 END) AS exposure_stock," +
            "    SUM(pv) AS inventory_value," +
            "    SUM(SUM(total_pnl)) OVER (PARTITION BY asset, strategy, parent_id ORDER BY DATE(trade_date)) AS cumulative_pnl" +
            "  FROM " + this.dbSchema + ".pnltable2" +
            "  WHERE asset='" + asset + "' AND DATE(trade_date)<='" + date + "'" +
            "    AND contract_type IN ('basisindex','spotfutureindex')" +
            "    AND strategy IN ('采购','销售','生产','库存')" +
            "    AND dealtype IN ('GenSwap')" +
            "  GROUP BY asset, strategy, parent_id, DATE(trade_date)" +
            ") SELECT tradedate, asset, strategy, parent_id," +
            "    daily_exposure_change, daily_pnl, exposure_stock, inventory_value, cumulative_pnl" +
            "  FROM daily WHERE tradedate='" + date + "' ORDER BY strategy DESC";

        JTable physicalTable = createDetailTable(physicalQuery, physicalCols);

        // ========== 3. 套保表 ==========
        String[] hedgeCols = {"日期", "品种", "策略", "源头合同", "当日敞口变化", "当日损益", "敞口存量", "合同价值", "敞口累计损益"};
        String hedgeQuery =
            "WITH daily AS (" +
            "  SELECT DATE(trade_date) AS tradedate, asset, strategy, parent_id," +
            "    SUM(CASE WHEN contract_type='basisindex' THEN quantity-quantity1 ELSE 0 END) AS daily_exposure_change," +
            "    SUM(total_pnl) AS daily_pnl," +
            "    SUM(CASE WHEN contract_type='basisindex' THEN quantity ELSE 0 END) AS exposure_stock," +
            "    SUM(pv) AS inventory_value," +
            "    SUM(SUM(total_pnl)) OVER (PARTITION BY asset, strategy, parent_id ORDER BY DATE(trade_date)) AS cumulative_pnl" +
            "  FROM " + this.dbSchema + ".pnltable2" +
            "  WHERE asset='" + asset + "' AND DATE(trade_date)<='" + date + "'" +
            "    AND dealtype = 'Future'" +
            "    AND contract_type IN ('futureindex','Future')" +
            "    AND strategy NOT IN ('库存','采购','销售','生产')" +
            "  GROUP BY asset, strategy, parent_id, DATE(trade_date)" +
            ") SELECT tradedate, asset, strategy, parent_id," +
            "    daily_exposure_change, daily_pnl, exposure_stock, inventory_value, cumulative_pnl" +
            "  FROM daily WHERE tradedate='" + date + "' ORDER BY strategy DESC";

        JTable hedgeTable = createDetailTable(hedgeQuery, hedgeCols);
    
        // ========== 三表垂直布局 ==========
        JSplitPane split1 = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split1.setTopComponent(createLabeledPanel("库存", stockTable));
        split1.setBottomComponent(createLabeledPanel("采购 / 销售 / 生产", physicalTable));
        split1.setDividerLocation(0.4);
        split1.setResizeWeight(0.4);
    
        JSplitPane split2 = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split2.setTopComponent(split1);
        split2.setBottomComponent(createLabeledPanel("套保", hedgeTable));
        split2.setDividerLocation(0.65);
        split2.setResizeWeight(0.65);
    
        JFrame frame = new JFrame(asset + " 明细 " + date);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.add(split2);
        frame.setSize(1100, 850);
        frame.setLocationRelativeTo(tableAccTradeSettlement);
        frame.setVisible(true);
    }
    
    private JTable createDetailTable(String query, String[] columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);

        ResultSet rs = this.conn.Query(query);
        if (rs == null) return table;

        double[] sums = new double[5];
        String[] numericCols = {"daily_exposure_change", "daily_pnl", "exposure_stock", "inventory_value", "cumulative_pnl"};

        try {
            while (rs.next()) {
                Object[] row = new Object[columns.length];
                row[0] = rs.getString("tradedate");
                row[1] = rs.getString("asset");
                row[2] = rs.getString("strategy");
                row[3] = rs.getString("parent_id");

                for (int i = 0; i < 5; i++) {
                    double d = 0;
                    Object val = rs.getObject(numericCols[i]);
                    if (val != null) {
                        try { d = Double.parseDouble(val.toString()); } catch (NumberFormatException ignored) {}
                    }
                    sums[i] += d;
                    row[4 + i] = formatNumber(d);
                }
                model.addRow(row);
            }

            if (model.getRowCount() > 0) {
                Object[] sumRow = new Object[columns.length];
                sumRow[0] = "合计";
                for (int i = 0; i < 5; i++) sumRow[4 + i] = formatNumber(sums[i]);
                model.addRow(sumRow);

                int sumRowIndex = model.getRowCount() - 1;
                table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                        if (row == sumRowIndex) {
                            setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, Color.BLACK));
                            setFont(getFont().deriveFont(Font.BOLD));
                        } else {
                            setBorder(null);
                            setFont(getFont().deriveFont(Font.PLAIN));
                        }
                        setHorizontalAlignment(column >= 4 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                        return c;
                    }
                });
            }
        } catch (SQLException ex) {
            System.out.println(ex.getMessage());
        } finally {
            this.conn.ReleaseStatement();
        }
        return table;
    }
    
    private JPanel createLabeledPanel(String title, JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(title, SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        return panel;
    }
    
    private String formatNumber(Object value) {
        if (value == null) return "";
        try {
            double d = Double.parseDouble(value.toString());
            return String.format("%,.0f", d);
        } catch (NumberFormatException e) {
            return value.toString();
        }
    }
    
    private void plotSettlementColumn(int col) {
        DefaultTableModel model = tableModelAccTradeSettlement;
        List<Double> values = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int rowCount = model.getRowCount();

        // 先收集数据（排除合计行）
        for (int r = 0; r < rowCount; r++) {
            Object val = model.getValueAt(r, col);
            if (val == null) continue;
            try {
                String s = val.toString().replace(",", "");
                values.add(Double.parseDouble(s));
                Object dateObj = model.getValueAt(r, 0);
                labels.add(dateObj == null ? String.valueOf(r) : dateObj.toString());
            } catch (NumberFormatException ignored) {}
        }

        if (values.isEmpty()) {
            JOptionPane.showMessageDialog(tableAccTradeSettlement,
                "该列没有可绘制的数值", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 反转顺序，让日期从早到晚
        Collections.reverse(values);
        Collections.reverse(labels);

        String colName = tableAccTradeSettlement.getColumnName(col);
        JFrame chartFrame = new JFrame("绘制: " + colName);
        chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        chartFrame.add(new SimpleBarChart(values, labels, colName));
        chartFrame.setSize(800, 500);
        chartFrame.setLocationRelativeTo(tableAccTradeSettlement);
        chartFrame.setVisible(true);
    }

    private static class SimpleBarChart extends JPanel {
        private final List<Double> values;
        private final List<String> labels;
        private final String title;
    
        SimpleBarChart(List<Double> values, List<String> labels, String title) {
            this.values = values;
            this.labels = labels;
            this.title = title;
            setBackground(Color.WHITE);
        }
    
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (values.isEmpty()) return;
    
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    
            int w = getWidth();
            int h = getHeight();
            int padLeft = 70;
            int padRight = 30;
            int padTop = 40;
            int padBottom = 50;
    
            double min = values.stream().min(Double::compare).orElse(0.0);
            double max = values.stream().max(Double::compare).orElse(1.0);
    
            // 确保 0 在范围内
            if (min > 0) min = 0;
            if (max < 0) max = 0;
            if (min == max) {
                max = min + 1;
                min = min - 1;
            }
    
            double range = max - min;
    
            // 计算 y=0 对应的像素位置
            int zeroY = h - padBottom - (int) ((h - padTop - padBottom) * ((0 - min) / range));
    
            // 标题
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString(title, padLeft, 25);
    
            // Y 轴
            g2.setColor(Color.GRAY);
            g2.drawLine(padLeft, padTop, padLeft, h - padBottom);
    
            // X 轴画在 y=0 的位置
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(padLeft, zeroY, w - padRight, zeroY);
            g2.setStroke(new BasicStroke(1f));
    
            // Y 轴刻度
            int yTicks = 5;
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            for (int i = 0; i <= yTicks; i++) {
                double val = min + range * i / yTicks;
                int y = h - padBottom - (int) ((h - padTop - padBottom) * (i / (double) yTicks));
    
                g2.setColor(Color.LIGHT_GRAY);
                g2.drawLine(padLeft, y, w - padRight, y);
    
                g2.setColor(Color.BLACK);
                String label = String.format("%,.0f", val);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, padLeft - fm.stringWidth(label) - 8, y + 4);
            }
    
            // 柱状图
            int n = values.size();
            int barWidth = Math.max(4, (w - padLeft - padRight) / n - 4);
            for (int i = 0; i < n; i++) {
                int x = padLeft + (w - padLeft - padRight) * i / n + 2;
                double v = values.get(i);
                int barHeight = (int) ((h - padTop - padBottom) * (Math.abs(v) / range));
                int y = (v >= 0) ? zeroY - barHeight : zeroY;
    
                // 正数蓝色，负数红色
                g2.setColor(v >= 0 ? new Color(70, 130, 180) : new Color(220, 80, 80));
                g2.fillRect(x, y, barWidth, barHeight);
                g2.setColor(Color.DARK_GRAY);
                g2.drawRect(x, y, barWidth, barHeight);
    
                // X 轴标签（画在最底部）
                g2.setColor(Color.DARK_GRAY);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
                String lab = labels.get(i);
                if (lab.length() > 10) lab = lab.substring(0, 8) + "..";
                g2.rotate(Math.toRadians(45), x + barWidth / 2, h - padBottom + 15);
                g2.drawString(lab, x + barWidth / 2, h - padBottom + 15);
                g2.rotate(Math.toRadians(-45), x + barWidth / 2, h - padBottom + 15);
            }
        }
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
            ps.setDate(6, java.sql.Date.valueOf(settlementDate));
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
            table.getColumnModel().getColumn(i-1).setCellRenderer(rightRenderer);
        }
    }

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
            Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (column == 2 && value instanceof Number && ((Number) value).intValue() > 30) {
                cell.setBackground(Color.YELLOW);
            } else {
                cell.setBackground(Color.WHITE);
            }

            return cell;
        }
    }
}