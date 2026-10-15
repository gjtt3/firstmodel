package Control;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Vector;

import utility.MysqlConnection;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ResourceBundle.Control;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.spi.CalendarDataProvider;
import java.util.stream.Collectors;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.TreeUI;

import utility.ConfigManager;
import utility.ExcelExporter;
import utility.MysqlConnection;

import org.json.JSONObject;

import java.awt.event.*;

public class PhysicalControl extends JPanel {
    private GridBagLayout gbaglayout;
    private GridBagConstraints constraints;
    private JTable ControlCenter;
    private DefaultTableModel ControlCenterModel;
    private JButton loadButton;
    private JTable InputTable;
    private DefaultTableModel InputTableModel; 
    private DefaultTableModel CalendarModel; 
    private JTable CalendarTable;
    private JComboBox userCmb;
    private String user_role;
    private String dbSchema;
    private String dbSchema_Oracle;    
    private JPanel midleftPanel;
    private JPanel panelB;
    private JPanel rightPanel;
    private Map<String, JComboBox<String>> comboMap = new HashMap<>();
    private Map<String, JComboBox<String>> comboMap1= new HashMap<>();
    private Map<String, JComboBox<String>> comboMap2= new HashMap<>();

    private Connection conn;
    private JFrame parentFrame;    
    private JButton submitButton;
    public record SpotIndex(String asset, String name,String longname) {};
    private List<SpotIndex> spotIndexData;
    private Map<String, SpotIndex> spotIndexMap = new HashMap<>();
    private Set<LocalDate> HOLIDAYS;


    public PhysicalControl(JFrame frame,String user_role) {
        parentFrame = frame;
        this.user_role = user_role;
        this.dbSchema = ConfigManager.GetConfigManager().getPhysicalDB();
        this.dbSchema_Oracle = ConfigManager.GetConfigManager().getOracleDB();
    }

    public void SetConn(MysqlConnection conn) {
        Connection realConn = conn.getConnection();
        this.conn = realConn;
    }

    public class QuoteItem {
        private String title;           
        private Object[] parameters;    
        private String hint;

        public QuoteItem(String title, Object[] parameters,String hint) {
            this.title = title;
            this.parameters = parameters;
            this.hint = hint;
            
        }
        public String getTitle() { return title; }
        public Object[] getParameters() { return parameters; }
        public String getHint() { return hint; }        

        @Override
        public String toString() {
            return title + " → " + Arrays.toString(parameters);
        }
    }    

    private String[] toStringArray(Object[] objects) {
        return Arrays.stream(objects)
                    .map(obj -> obj == null ? "" : obj.toString())
                    .toArray(String[]::new);
}

    public void MakePanel(JComponent pane,JPanel panel,GridBagLayout gridBagLayout,GridBagConstraints constraints) {
        gridBagLayout.setConstraints(pane,constraints);
        panel.add(pane);
    }

    public void InitData(){

        loadButton.setText("刷新数据");
        loadButton.setEnabled(true);
    }

    public void PhysicalControl_Init() {
        HOLIDAYS = loadHolidaysFromDB();

        // ====================== 1. Top toolbar (full width) ======================
        //JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        //loadButton = new JButton("刷新输入");
        //topBar.add(loadButton);
        //topBar.add(new JLabel("现货业务管理界面"));
        //add(topBar, BorderLayout.NORTH);
        
        //添加输入框、按钮
        gbaglayout =new GridBagLayout(); 
        constraints=new GridBagConstraints();
        setLayout(gbaglayout);    //使用GridBagLayout布局管理器
        constraints.fill=GridBagConstraints.BOTH;    //组件填充显示区域
        constraints.weightx=0.0;    //恢复默认值
        constraints.gridwidth = GridBagConstraints.REMAINDER;    //结束行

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

        JPanel formWrapper = new JPanel();
        formWrapper.setLayout(new BoxLayout(formWrapper, BoxLayout.Y_AXIS));
        formWrapper.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadButton.setText("Loading....");
                loadButton.setEnabled(false);
                //System.out.println("Loading....");
                setPrice(midleftPanel);//,"已入库/已定价");
                setStartEndDate(panelB);    
                InitUserCmb(); 
                //buildOriginalUI(formWrapper);
                loadButton.setText("刷新数据");
                loadButton.setEnabled(true);
            }
        });
        loadButton.setText("Loading....");
        loadButton.setEnabled(false);

        // ====================== 2. Main horizontal split (left =  panels, right = 1) ======================
        JSplitPane mainHorizontalSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainHorizontalSplit.setDividerSize(10);
        mainHorizontalSplit.setResizeWeight(0.65);        // left 65%, right 35%
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weightx = 1.0;

        // ────────────────────── LEFT SIDE: two panels stacked vertically ──────────────────────
        JSplitPane leftVerticalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        leftVerticalSplit.setDividerSize(8);
        leftVerticalSplit.setResizeWeight(0.4);           // top panel gets 60% of left space

        constraints.weightx=1;    //恢复默认值
        constraints.weighty=1;    //恢复默认值

        JPanel upperleftPanel = new JPanel(new BorderLayout());
        upperleftPanel.setBorder(BorderFactory.createTitledBorder("新增/编辑 现货业务"));


        upperleftPanel.add(new JScrollPane(formWrapper), BorderLayout.CENTER);
        leftVerticalSplit.setTopComponent(upperleftPanel);

        // Panel B – 左边中间的左面板 (your big ControlCenter table)
        JSplitPane leftBottomSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        leftBottomSplit.setDividerSize(8);
        leftBottomSplit.setResizeWeight(0.6);           // top panel gets 60% of left space
        midleftPanel = new JPanel(new BorderLayout());
        midleftPanel.setBorder(BorderFactory.createTitledBorder("编辑现货价格"));

        midleftPanel.add(new JScrollPane(), BorderLayout.CENTER);
        leftBottomSplit.setTopComponent(midleftPanel);

        // Panel C – 下面的左面板 (you can put anything here: filters, small table, log, etc.)
        panelB = new JPanel(new BorderLayout());
        panelB.setBorder(BorderFactory.createTitledBorder("编辑现货交易期限"));
        // Example content:
        panelB.add(new JScrollPane(), BorderLayout.CENTER);
        leftBottomSplit.setBottomComponent(panelB);
        leftVerticalSplit.setBottomComponent(leftBottomSplit);
        mainHorizontalSplit.setLeftComponent(leftVerticalSplit);   // ← 两个垂直堆叠的面板

        // ────────────────────── RIGHT SIDE: one single panel (your input form) ──────────────────────
        CalendarModel = new DefaultTableModel();
        CalendarTable = new JTable(CalendarModel); 
        rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("现货交割-结算日历"));

        rightPanel.add(new JScrollPane(CalendarTable), BorderLayout.CENTER);
        mainHorizontalSplit.setRightComponent(rightPanel);

        JPanel formWrapper2 = new JPanel();
        formWrapper2.setLayout(new BoxLayout(formWrapper2, BoxLayout.Y_AXIS));
        formWrapper2.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));


        // ====================== 3. Add everything ======================
        //add(mainHorizontalSplit, BorderLayout.CENTER);
        MakePanel(mainHorizontalSplit,this,gbaglayout,constraints);
        buildOriginalUI(formWrapper);  
        setPrice(midleftPanel);//,"已入库/已定价");
        setStartEndDate(panelB);
        //setCalendar();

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

                // 只刷新「业务账户」这一格的下拉列表
                String[] accountList1 = CollectAccountList("True");
                updateComboBoxItems("业务账户", accountList1, comboMap);
            }
        });
    }

    public String[] CollectAssetList() {
        String sql = "SELECT distinct asset FROM market_maker.spotindex_definition";
        System.out.println(sql);
        List<String> assets = new ArrayList<>();
        try(Statement stmt = this.conn.createStatement();
            ResultSet resultSet = stmt.executeQuery(sql)){
                while (resultSet.next()) {
                    String asset = resultSet.getString(1);  // column index 1 = "asset"
                    if (asset != null) {
                        assets.add(asset.trim());  // optional: trim whitespace
                    }
                }
    
                // Convert List → String[]
                return assets.toArray(new String[0]);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
        return assets.toArray(new String[0]);
    }

    public String[] CollectAccountList(String ExclFlag) {
        String sql;
        if (ExclFlag=="True"){
            sql = "SELECT distinct AccountName FROM market_maker.account_management where Address='"+this.dbSchema+"'";
        }else{
            sql = "SELECT distinct AccountName FROM market_maker.account_management";
        }
        System.out.println(sql);
        List<String> accounts = new ArrayList<>();
        try(Statement stmt = this.conn.createStatement();
            ResultSet resultSet = stmt.executeQuery(sql)){
                while (resultSet.next()) {
                    String account = resultSet.getString(1);  // column index 1 = "asset"
                    if (account != null) {
                        accounts.add(account.trim());  // optional: trim whitespace
                    }
                }
    
                // Convert List → String[]
                return accounts.toArray(new String[0]);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
        return accounts.toArray(new String[0]);
    }

    private void buildOriginalUI(JPanel panel){
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        String[] AssetList = CollectAssetList();
        String[] AccountList1 = CollectAccountList("True");
        String[] AccountList2 = CollectAccountList("False");
        
        List<QuoteItem> quoteList = new ArrayList<>();
        quoteList.add(new QuoteItem("业务账户", AccountList1, "选择现货业务账户"));
        quoteList.add(new QuoteItem("交易对手", AccountList2, "选择现货业务对手方"));
        quoteList.add(new QuoteItem("策略名称", new String[]{"采购","销售","库存","生产"}, "选择现货策略名称"));
        quoteList.add(new QuoteItem("商品名称", AssetList, "选择交易商品"));
        quoteList.add(new QuoteItem("挂钩期货", new String[]{"TA601","EG2601"}, "选择挂钩期货合约"));
        quoteList.add(new QuoteItem("商品指数", new String[]{"index1","index2"}, "选择挂钩现货指数"));
        quoteList.add(new QuoteItem("合同价格调整", new Double[]{0.0,1.0}, "输入价格调整幅度"));
        quoteList.add(new QuoteItem("物流费用", new Double[]{0.0,1.0}, "物流费用"));
        quoteList.add(new QuoteItem("物流环节", new String[]{"采购","销售","库存","生产"}, "选择业务类别"));
        quoteList.add(new QuoteItem("已入库", new String[]{"是","否"}, "现货是否已经入库"));
        quoteList.add(new QuoteItem("已定价", new String[]{"是","否"}, "是否已定价"));
    
      //quoteList.add(new QuoteItem("计价方式", new String[]{"固定价","合约价","指数定价","基差点价"}, "确定定价方式"));
        quoteList.add(new QuoteItem("交易数量", new String[]{"1000"}, "交易数量"));
        quoteList.add(new QuoteItem("交货频率", new String[]{"单次","多日"}, "交货次数"));
        quoteList.add(new QuoteItem("业务编号", new String[]{"acc_quote_123"}, "业务编号"));
        
        comboMap.clear(); // Optional: clear old mappings if needed
        int ColumnAdj = 0;
        int RowAdj = 0;
        for (int i = 0; i < 14; i++) {
            String itemName = quoteList.get(i).getTitle();
            String hintText = quoteList.get(i).getHint();
            Object[] inputinfo = quoteList.get(i).getParameters();

            JLabel hint = new JLabel(hintText);
            JComboBox<String> inputBox = new JComboBox<>(toStringArray(inputinfo));
            inputBox.putClientProperty("name", itemName);
            inputBox.setEditable(true);

            if (i < 7) 
                {ColumnAdj = 0;RowAdj = 0;} 
            else
                {ColumnAdj = 3;RowAdj = 7;}

            gbc.gridx = 0 + ColumnAdj; gbc.gridy = i - RowAdj;
            panel.add(new JLabel(itemName + ":"), gbc);

            gbc.gridx = 1 + ColumnAdj;
            panel.add(inputBox, gbc);

            gbc.gridx  = 2 + ColumnAdj;
            gbc.anchor = GridBagConstraints.WEST;
            hint.setFont(new Font("Microsoft YaHei", Font.ITALIC, 11));
            hint.setForeground(Color.GRAY);
            panel.add(hint, gbc);
            comboMap.put(itemName, inputBox);
        }
        gbc.gridx = 0; gbc.gridy = 14;
        gbc.gridwidth = 6;
        gbc.anchor    = GridBagConstraints.CENTER;
        gbc.insets    = new Insets(30, 0, 10, 0);
        submitButton  = new JButton("交易记录提交");
        submitButton.setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
        submitButton.addActionListener(e -> submitTrade());
        panel.add(submitButton, gbc);   

        autoUpdateIndexList();
        autoGenerateQuoteId();

        enableAutoQuoteIdUpdate();
        enableAutoIndexUpdate();
        enableSecondIndexUpdate();        
        enableAutoTermUpdate();
        enabledisablecells();
        enablePricingUpdate();
        enablePricingUpdate();
        enableAutoCalendarUpdate();  
    }

    private void submitTrade(){
        submitForm();
        submitCalendar();
    }
    private void submitForm() {
        record Field(String key, String unit) {}
        
        Field[] fields = {
            new Field("业务账户", null),
            new Field("交易对手", null),
            new Field("业务编号",null),
            new Field("策略名称",null),
            new Field("商品名称",null),
            new Field("商品指数", null),
            new Field("交易数量",null),
        };

        Field[] fields2= {
            new Field("交易日",null),
            new Field("交货起始", null),
            new Field("交货结束", null),
        };

        JSONObject json = new JSONObject();
        
        json.put("account", getComboValue("业务账户"));
        json.put("counterparty", getComboValue("交易对手"));
        json.put("strategy", getComboValue("策略名称"));
        json.put("asset", getComboValue("商品名称"));
        json.put("procedure", getComboValue("物流环节"));
        json.put("stockcheckedin", getComboValue("已入库"));
        json.put("pricefixed", getComboValue("已定价"));
        json.put("quantity", getComboValue("交易数量"));
        json.put("frequency", getComboValue("交货频率"));
        String Direction = (getComboValue("物流环节")=="销售")?"sell":"buy";
        // Nested object example
        JSONObject Legs = new JSONObject();
        JSONObject Leg1 = new JSONObject();
        if (getComboValue("物流环节")=="生产"){
            JSONObject Leg2 = new JSONObject();
            Leg1.put("assetname", getComboValue("商品名称"));
          //Leg1.put("priceindex", getComboValue("挂钩期货"));
          //Leg1.put("priceindextype","futureindex");
            Leg1.put("priceindex", "fixedprice");
            Leg1.put("priceindextype","fixedprice");
            Leg1.put("fixedprice",  0.0);//getComboValue1("固定价格"));

            Leg1.put("valueindex", getComboValue("商品指数"));
            Leg1.put("valueindextype","spotindex");
            Leg1.put("valueadj",Double.parseDouble(getComboValue("合同价格调整"))
                                        +Double.parseDouble(getComboValue("物流费用")));
            Leg1.put("direction","buy");
            Leg1.put("tradedate", getComboValue2("交易日").toString());
            Leg1.put("startdate", getComboValue2("交货起始").toString());
            Leg1.put("enddate", getComboValue2("交货结束").toString());
            Leg1.put("calendar",getComboValue1("日历日/交易日").toString());
            Leg1.put("productionratio",1.0);
            

            Leg2.put("assetname", getComboValue1("产品"));
            Leg2.put("valueindex", getComboValue1("商品指数二"));
            Leg2.put("valueindextype","spotindex");
          //Leg2.put("priceindex", getComboValue1("挂钩期货二"));
          //Leg2.put("priceindextype","futureindex");

            Leg2.put("valueadj", getComboValue1("商品二价格调整"));
            Leg2.put("priceindex", "fixedprice");
            Leg2.put("priceindextype","fixedprice");
            Leg2.put("fixedprice",  0.0);//getComboValue1("固定价格"));
            


            Leg2.put("direction","sell");
            Leg2.put("tradedate", getComboValue2("交易日").toString());
            Leg2.put("startdate", getComboValue2("交货起始").toString());
            Leg2.put("enddate", getComboValue2("交货结束").toString());
            Leg2.put("calendar",getComboValue1("日历日/交易日").toString());
            Leg2.put("productionratio",getComboValue1("产品/原料用量比"));

            Legs.put("Leg1", Leg1);
            Legs.put("Leg2", Leg2);
            Legs.put("numoflegs",2);
        }
        else{
            Leg1.put("assetname", getComboValue("商品名称"));
            Leg1.put("valueindex", getComboValue("商品指数"));
            Leg1.put("valueindextype","spotindex");
            Leg1.put("valueadj",Double.parseDouble(getComboValue("合同价格调整"))
                                        +Double.parseDouble(getComboValue("物流费用")));
            Leg1.put("direction",Direction);
            Leg1.put("tradedate", getComboValue2("交易日").toString());
            
            Leg1.put("startdate", getComboValue2("交货起始").toString());
            Leg1.put("enddate", getComboValue2("交货结束").toString());
            Leg1.put("calendar",getComboValue1("日历日/交易日").toString());

            if (getComboValue("已定价")=="否"){
                if (getComboValue1("计价方式")=="期货合约价"){
                    Leg1.put("priceindex", getComboValue("挂钩期货"));
                    Leg1.put("priceindextype","futureindex");
                    json.put("withpricenomination","false");}
                else if(getComboValue1("计价方式")=="现货合约价") {
                    Leg1.put("priceindex", getComboValue("商品指数"));
                    Leg1.put("priceindextype","spotindex");
                    json.put("withpricenomination","false");}                    
                else if(getComboValue1("计价方式")=="期货指数点价") {
                    Leg1.put("priceindex", getComboValue("挂钩期货"));
                    Leg1.put("priceindextype","futureindex");
                    json.put("withpricenomination","true");}
                else if(getComboValue1("计价方式")=="现货指数点价") {
                    Leg1.put("priceindex", getComboValue("商品指数"));
                    Leg1.put("priceindextype","spotindex");
                    json.put("withpricenomination","true");}
                }
            else{
                Leg1.put("priceindex", "fixedprice");
                Leg1.put("priceindextype","fixedprice");
                Leg1.put("fixedprice",  getComboValue1("固定价格"));
            }
            if (getComboValue("交货频率")=="单次"){
                Leg1.put("enddate", getComboValue2("交货起始").toString());}
            else{
                Leg1.put("enddate", getComboValue2("交货结束").toString());}

            Legs.put("Leg1", Leg1);
            Legs.put("numoflegs",1);
        }
        json.put("Legs", Legs);

        String jsonText = json.toString(4);   // Pretty print (4 spaces)


        String[] values       = new String[fields.length+fields2.length];
        StringBuilder display = new StringBuilder("══════ 报价申请提交成功！═════\n");

        String SwapType;
        String BusinessType = getComboValue("物流环节");
        SwapType = "physical_swap";

        for (int i = 0; i < (fields.length+fields2.length); i++) {
            String value;
            if (i<fields.length){
                value = (String) comboMap.get(fields[i].key()).getSelectedItem();}
            else{
                value = (String) comboMap2.get(fields2[i-fields.length].key()).getSelectedItem();}

            values[i]    = value != null ? value : "";
            String displayValue   = value;
            String keyname;
            if (i<fields.length){
                keyname = fields[i].key();}
            else{
                keyname = fields2[i-fields.length].key();}
            display.append(String.format("%s: %s\n", keyname, displayValue));
        }
        display.append(String.format("%s: %s\n", "互换类别", SwapType));

        if (values[0].isBlank() || values[1].isBlank()) {
            showError("请填写交易主体编码！");
            return;}

        String sql = """
            INSERT INTO %s.trade_physicalswap
            (account,tradingaccount,trade_id,strategy,
            asset,swapindex,quantity,trade_date,start_date,end_date,type,details,client_id)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)
            """.formatted(this.dbSchema);
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                pstmt.setString(i + 1, values[i]);
            }
            pstmt.setString(values.length + 1, SwapType);
            pstmt.setString(values.length + 2, jsonText);
            pstmt.setString(values.length + 3, "XM"); // Assuming you have a combo box for client ID
            int rows = pstmt.executeUpdate();
            
            display.append("═══════════════════════════════════\n")
                .append("交易要素已成功写入（").append(rows).append(" 笔）");

            JOptionPane.showMessageDialog(this, display.toString(), "提交成功", 
                                        JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            showError("数据库错误：\n" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void enabledisablecells(){
        String[] watchKeys = {"物流环节"};

        for (String key : watchKeys) {
            JComboBox<String> combo = comboMap.get(key);
            if (combo != null) {
                combo.addActionListener(e -> autoUpdateOtherCells());
            }
        }
    }

    
    private void autoUpdateOtherCells() {
        String[] watchKeys1 = {
            "已入库", "已定价", "交货频率" //,"计价方式"
        };

        for (String key : watchKeys1) {
            comboMap.get(key).setEnabled(true);}

        String logistric = getComboValue("物流环节");
        if (logistric == "库存"){
          //comboMap.get("计价方式").setSelectedItem("指数价格");
            comboMap.get("已入库").setSelectedItem("是");
            comboMap.get("已定价").setSelectedItem("是");
            comboMap.get("交货频率").setSelectedItem("单次");
          //comboMap.get("计价方式").setEnabled(false);
            comboMap.get("交货频率").setEnabled(false);
            comboMap.get("已入库").setEnabled(false);
            comboMap.get("已定价").setEnabled(false);
        }
        else if ((logistric == "采购")||(logistric == "销售")){
            comboMap.get("已入库").setSelectedItem("否");
            comboMap.get("已入库").setEnabled(false);
            enableAutoCalendarUpdate();        

        }
        else if ((logistric == "生产")){
            //comboMap.get("计价方式").setSelectedItem("指数价格");
            comboMap.get("交货频率").setSelectedItem("多日");
            comboMap.get("已入库").setSelectedItem("否");
            comboMap.get("已定价").setSelectedItem("否");
            comboMap1.get("计价方式").setEnabled(false);
            comboMap.get("交货频率").setEnabled(false);
            comboMap.get("已入库").setEnabled(false);
            comboMap.get("已定价").setEnabled(false);
            enableAutoCalendarUpdate();        
        }
        else{}
        //autoUpdateIndexList();

    }

    private void enableAutoIndexUpdate() {
        String[] watchKeys = {"商品名称"};
        
        for (String key : watchKeys) {
            JComboBox<String> combo = comboMap.get(key);
            
            if (combo != null) {
                combo.addActionListener(e -> autoUpdateIndexList());
            }
        }
    }

    private void enableSecondIndexUpdate() {
        String[] watchKeys = {"产品"};
        
        for (String key : watchKeys) {
            JComboBox<String> combo = comboMap1.get(key);
            
            if (combo != null) {
                combo.addActionListener(e -> autoUpdateIndexList());
            }
        }
    }


    private void autoUpdateIndexList() {
        String assetname = getComboValue("商品名称");
        String sql = "SELECT distinct note FROM market_maker.spotindex_definition " + 
                     " where type = 'price' and asset ='"+assetname+"'";
        System.out.println(sql);
        List<String> assets = new ArrayList<>();
        String[] indexname;
        try(Statement stmt = this.conn.createStatement();
            ResultSet resultSet = stmt.executeQuery(sql)){
                while (resultSet.next()) {
                    String asset = resultSet.getString(1);  // column index 1 = "asset"
                    if (asset != null) {
                        assets.add(asset.trim());  // optional: trim whitespace
                    }
                }
                indexname = assets.toArray(new String[0]);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
        indexname = assets.toArray(new String[0]);

        String sql2 = "SELECT distinct(code) FROM ctp_data.futures_price where product = '"+assetname+"' and date="+
                      " (select max(date) from ctp_data.futures_price where product = '"+assetname+"')";

        System.out.println(2);
        List<String> assets2 = new ArrayList<>();
        String[] futurename;
        try(Statement stmt = this.conn.createStatement();
            ResultSet resultSet = stmt.executeQuery(sql2)){
                while (resultSet.next()) {
                    String asset = resultSet.getString(1);  // column index 1 = "asset"
                    if (asset != null) {
                        assets2.add(asset.trim());  // optional: trim whitespace
                    }
                }
                futurename = assets2.toArray(new String[0]);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
        futurename = assets2.toArray(new String[0]);  

        updateComboBoxItems("商品指数",indexname,comboMap);
        updateComboBoxItems("挂钩期货",futurename,comboMap);       
        

        
        String Procedure = getComboValue("物流环节");
        if (Procedure=="生产"){
            String productname = getComboValue1("产品");
            sql = "SELECT distinct note FROM market_maker.spotindex_definition " + 
                        " where type = 'price' and asset ='"+productname+"'";
            System.out.println(sql);
            assets = new ArrayList<>();
            String[] indexname2;
            try(Statement stmt = this.conn.createStatement();
                ResultSet resultSet = stmt.executeQuery(sql)){
                    while (resultSet.next()) {
                        String asset = resultSet.getString(1);  // column index 1 = "asset"
                        if (asset != null) {
                            assets.add(asset.trim());  // optional: trim whitespace
                        }
                    }
                    indexname2 = assets.toArray(new String[0]);
            }catch(SQLException e){
                System.out.println(e.getMessage());
            }
            indexname2 = assets.toArray(new String[0]);

            sql2 = "SELECT distinct(code) FROM ctp_data.futures_price where product = '"+productname+"' and date="+
                   " (select max(date) from ctp_data.futures_price where product = '"+productname+"')";

            System.out.println(2);
            assets2 = new ArrayList<>();
            String[] futurename2;
            try(Statement stmt = this.conn.createStatement();
                ResultSet resultSet = stmt.executeQuery(sql2)){
                    while (resultSet.next()) {
                        String asset = resultSet.getString(1);  // column index 1 = "asset"
                        if (asset != null) {
                            assets2.add(asset.trim());  // optional: trim whitespace
                        }
                    }
                    futurename2 = assets2.toArray(new String[0]);
            }catch(SQLException e){
                System.out.println(e.getMessage());
            }
            futurename2 = assets2.toArray(new String[0]);  
            updateComboBoxItems("商品指数二",indexname2,comboMap1);
            updateComboBoxItems("挂钩期货二",futurename2,comboMap1);        

        }

    }

    public void updateComboBoxItems(String title, String[] newItems,Map<String, JComboBox<String>> ComboMap) {
        JComboBox<String> combo = ComboMap.get(title);
        if (combo == null) return;
    
        SwingUtilities.invokeLater(() -> {
            combo.removeAllItems();
            for (String item : newItems) {
                combo.addItem(item);
            }
            if (newItems.length > 0) {
                combo.setSelectedIndex(0);
            }
        });
    }

    private void enableAutoQuoteIdUpdate() {
        String[] watchKeys1 = {
            "业务账户", "策略名称", "商品名称", "挂钩期货", "交易数量", "物流环节"
        };

        for (String key : watchKeys1) {
            JComboBox<String> combo = comboMap.get(key);
            if (combo != null) {
                combo.addActionListener(e -> autoGenerateQuoteId());
            }
        }
    }

    private void autoGenerateQuoteId() {
        String c1       = getComboValue("业务账户");
        String c2       = getComboValue("策略名称");
        String dealtype = getComboValue("商品名称");
        String moneyness= getComboValue("挂钩期货");
        String lev      = getComboValue("物流环节");

        String quoteId = String.format("%s_%s_%s",
                 c1, c2, dealtype);

        JComboBox<String> quoteBox = comboMap.get("业务编号");
        quoteBox.setSelectedItem(quoteId);

        if (quoteBox.isEditable()) {
            JTextField editor = (JTextField) quoteBox.getEditor().getEditorComponent();
            editor.setText(quoteId);
            editor.selectAll(); 
        }
    }

    private void enableAutoTermUpdate() {
        String[] watchKeys = {
            "已入库", "已定价", "交货频率", "物流环节"
        };
        for (String key : watchKeys) {
            JComboBox<String> combo = comboMap.get(key);
            if (combo == null) continue; 
            combo.addActionListener(e -> autoGenerateContract());
        }
    }

    private void enableAutoCalendarUpdate() {
        String[] watchKeys = {
            "交货起始", "交货结束","日历日/交易日"
        };
        for (String key : watchKeys) {
            JComboBox<String> combo = comboMap2.get(key);
            if (combo == null) continue; 

            JTextField editor = (JTextField) combo.getEditor().getEditorComponent();

            editor.addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    setCalendar();
                }
            });

            editor.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        setCalendar();
                    }
                }
            });            
        }
    }

    private void enablePricingUpdate() {
        String p2 = getComboValue("已定价");
        String[] watchKeys = {"计价方式", "商品指数"};//, "挂钩期货", "商品指数"};
        if (p2=="是"){
            watchKeys[0] = "固定价格";
            watchKeys[1] = "计价方式";
        };
  
        for (String key : watchKeys) {
            JComboBox<String> combo = comboMap1.get(key);
            if (combo == null) continue; 
            JTextField editor = (JTextField) combo.getEditor().getEditorComponent();
            editor.addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    setCalendar();
                }
            });

            editor.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        setCalendar();
                    }
                }
            });       
        }
    }



    private void autoGenerateContract() {
        //String p1 = getComboValue("计价方式");
        setPrice(midleftPanel);
        updateStartEndDate();
        setCalendar();
    }

    private void setPrice(JPanel panel){//,String DealMode){
        String p2 = getComboValue("已入库");
        String p3 = getComboValue("已定价");
        String p4 = getComboValue("交货频率");
        String p5 = getComboValue("物流环节");

        panel.removeAll();;
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(2, 2, 2, 2);
        List<QuoteItem> quoteList = new ArrayList<>();
        String logistric = getComboValue("物流环节");
        
        if (p5=="生产"){
            String[] AssetList  = CollectAssetList();
            quoteList.add(new QuoteItem("产品", AssetList, "选择生产产品"));
            //quoteList.add(new QuoteItem("挂钩期货一", new String[]{"TA601","EG2601"}, "选择原料挂钩期货合约"));
            //quoteList.add(new QuoteItem("商品指数一", new String[]{"index1","index2"}, "选择原料挂钩现货指数"));
            quoteList.add(new QuoteItem("挂钩期货二", new String[]{"TA601","EG2601"}, "选择产品挂钩期货合约"));            
            quoteList.add(new QuoteItem("商品指数二", new String[]{"index1","index2"}, "选择产品挂钩现货指数"));
            quoteList.add(new QuoteItem("商品二价格调整", new Double[]{0.0,10.0}, "输入商品二价格调整幅度"));
            quoteList.add(new QuoteItem("产品/原料用量比", new String[]{"5","10"}, "选择产品/原料数量比"));
            quoteList.add(new QuoteItem("计价方式", new String[]{"浮动价"}, "确定定价方式"));
            quoteList.add(new QuoteItem("日历日/交易日", new String[]{"日历日","交易日"}, "选择交货时间是否仅覆盖交易日"));}

        else if(p3=="是"){
            quoteList.add(new QuoteItem("固定价格", new String[]{"0.00"}, "输入固定价格"));
            quoteList.add(new QuoteItem("计价方式", new String[]{"固定价"}, "确定定价方式"));
            quoteList.add(new QuoteItem("日历日/交易日", new String[]{"日历日","交易日"}, "选择交货时间是否仅覆盖交易日"));}

        else{
            quoteList.add(new QuoteItem("计价方式", new String[]{"期货合约价","现货合约价","期货指数点价","现货指数点价","累沽","累购"}, "确定定价方式"));
            //quoteList.add(new QuoteItem("挂钩期货", new String[]{"TA601","EG2601"}, "选择挂钩期货合约"));
            //quoteList.add(new QuoteItem("商品指数", new String[]{"index1","index2"}, "选择挂钩现货指数"));
            quoteList.add(new QuoteItem("日历日/交易日", new String[]{"日历日","交易日"}, "选择交货时间是否仅覆盖交易日"));}
        
        
        int ColumnAdj = 0;
        int RowAdj = 0;
        int ArraySize = quoteList.size();
        comboMap1.clear(); // Optional: clear old mappings if needed

        for (int i = 0; i < ArraySize; i++) {
            String itemName = quoteList.get(i).getTitle();
            String hintText = quoteList.get(i).getHint();
            Object[] inputinfo = quoteList.get(i).getParameters();

            JLabel hint = new JLabel(hintText);
            JComboBox<String> inputBox = new JComboBox<>(toStringArray(inputinfo));
            inputBox.putClientProperty("name", itemName);
            inputBox.setEditable(true);
            ColumnAdj = 0;
            RowAdj = 0;

            gbc.gridx = 0 + ColumnAdj; gbc.gridy = i - RowAdj;
            panel.add(new JLabel(itemName + ":"), gbc);

            gbc.gridx = 1 + ColumnAdj;
            panel.add(inputBox, gbc);

            gbc.gridx  = 2 + ColumnAdj;
            gbc.anchor = GridBagConstraints.WEST;
            hint.setFont(new Font("Microsoft YaHei", Font.ITALIC, 11));
            hint.setForeground(Color.GRAY);
            panel.add(hint, gbc);
            comboMap1.put(itemName, inputBox);
        }
        //comboMap1.get("计价方式").setEnabled(false);
        panel.revalidate();   // Re-calculate layout with new components
        panel.repaint();      // Redraw the panel
        autoUpdateIndexList();
    }

    private void setStartEndDate(JPanel panel){
        panelB.removeAll();;
        panelB.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(2, 2, 2, 2);
        List<QuoteItem> quoteList = new ArrayList<>();

        LocalDate today     = LocalDate.now();
        LocalDate nextWeek  = today.plusWeeks(1);

        quoteList.add(new QuoteItem("交易日",   new Object[]{today}, "选择交易日"));
        quoteList.add(new QuoteItem("交货起始", new Object[]{today}, "选择交货起始日"));
        quoteList.add(new QuoteItem("交货结束", new Object[]{nextWeek}, "选择交货结束日"));

        int ColumnAdj = 0;
        int RowAdj = 0;
        int ArraySize = quoteList.size();
        comboMap2.clear(); // Optional: clear old mappings if needed

        for (int i = 0; i < ArraySize; i++) {
            String itemName = quoteList.get(i).getTitle();
            String hintText = quoteList.get(i).getHint();
            Object[] inputinfo = quoteList.get(i).getParameters();

            JLabel hint = new JLabel(hintText);
            JComboBox<String> inputBox = new JComboBox<>(toStringArray(inputinfo));
            inputBox.putClientProperty("name", itemName);
            inputBox.setEditable(true);
            ColumnAdj = 0;
            RowAdj = 0;

            gbc.gridx = 0 + ColumnAdj; gbc.gridy = i - RowAdj;
            panel.add(new JLabel(itemName + ":"), gbc);

            gbc.gridx = 1 + ColumnAdj;
            panel.add(inputBox, gbc);

            gbc.gridx  = 2 + ColumnAdj;
            gbc.anchor = GridBagConstraints.WEST;
            hint.setFont(new Font("Microsoft YaHei", Font.ITALIC, 11));
            hint.setForeground(Color.GRAY);
            panel.add(hint, gbc);
            comboMap2.put(itemName, inputBox);
        }
        panel.revalidate();   // Re-calculate layout with new components
        panel.repaint();      // Redraw the panel

    }
    
    private void updateStartEndDate(){
        String p4 = getComboValue("交货频率");
        if (p4=="单次"){
            comboMap2.get("交货结束").setEnabled(false);
        }
        else{
            comboMap2.get("交货结束").setEnabled(true);
        }
    }   

    private void setCalendar(){
        String p2 = getComboValue1("计价方式");
        String p4 = getComboValue("交货频率");
        String[] columnNames;
        //if (p2=="累沽" || p2=="累购"){
        columnNames = new String[]{"日期", "收盘价","行权价","数量", "行权模式", "操作"};
        //}
        //else{
        //    columnNames = new String[]{"日期", "收盘价","行权价","数量", "行权模式", "操作"};  
        //}
        Vector<Vector<Object>> data = new Vector<>();
        LocalDate start;
        LocalDate enddate;
        LocalDate today = LocalDate.now();

        start   = today;
        LocalDate DealStart     = getComboValue2("交货起始");
        if (p4=="单次"){enddate = getComboValue2("交货起始");}
        else {enddate = getComboValue2("交货结束");}

        Set<LocalDate> datevec       = spanBusinessDays(start, enddate);
        List<LocalDate> CalendarDates= new ArrayList<>(datevec); // keeps insertion order in HashSet? No → use LinkedHashSet if order matters
        DateTimeFormatter formatter  = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        double basePrice = 100.0;
        CalendarModel.setRowCount(0);
        CalendarModel.setColumnIdentifiers(columnNames);        
        String p1 = getComboValue1("计价方式");
        Double DQuantity  = Double.parseDouble(getComboValue("交易数量"));
        for (int i = 0; i < datevec.size(); i++) {
            LocalDate date = CalendarDates.get(i);
            basePrice = 0; 
            Vector<Object> row = new Vector<>();
            Double quanttmp = 0.0;
            if (date.compareTo(DealStart) >= 0){
                quanttmp = DQuantity;
            }
            else{
                quanttmp = 0.0;
            }
            row.add(date.format(formatter));     // or just date if you don't mind default toString()
            row.add(String.format("%.2f", 0.0));
            row.add(String.format("%.2f", 0.0));
            row.add(String.format("%.2f", quanttmp)); // Quantity
            row.add(p1);           
            row.add("交割"); // Price

            CalendarModel.addRow(row);
        }

    }

    private void submitCalendar() {
        String query = "INSERT INTO "+ this.dbSchema+".physicalschedule " +
                 " (`trade_id`,`date`,`market_index`,`strike`,`exc_volume`,`settlement`,`action`)" +
                 " VALUES (?,?,?,?,?,?,?)";

        String tradeId = getComboValue("业务编号");         
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            for (int row = 0; row < CalendarModel.getRowCount(); row++) {
                pstmt.setString(1, tradeId);
                for (int col = 0; col < CalendarModel.getColumnCount(); col++) {
                    Object value = CalendarModel.getValueAt(row, col);
                    if (value instanceof String) {
                        pstmt.setString(col+2, (String) value);
                    } else if (value instanceof Double || value instanceof Float) {
                        pstmt.setDouble(col+2, ((Number) value).doubleValue());
                    } else if (value instanceof java.util.Date || value instanceof java.sql.Date) {
                        pstmt.setDate(col+2, new java.sql.Date(((java.util.Date) value).getTime()));
                    }                
                }
                pstmt.addBatch();
                pstmt.executeBatch();
            }
            int[] results = pstmt.executeBatch();
            System.out.println("成功插入 " + results.length + " 行");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "錯誤", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "成功", JOptionPane.INFORMATION_MESSAGE);
    }

    private String getComboValue(String key) {
        var item = comboMap.get(key).getSelectedItem();
        return item != null ? item.toString() : "";
    }
    private String getComboValue1(String key) {
        var item = comboMap1.get(key).getSelectedItem();
        return item != null ? item.toString() : "";
    }    
    private LocalDate getComboValue2(String key) {
        Object item = comboMap2.get(key).getSelectedItem();
            if (item == null) return null;

            String text = item.toString().trim();
            if (text.isEmpty()) return null;

            try {
                return LocalDate.parse(text); // ISO format: 2025-12-25
            } catch (Exception e) {
                try {
                    return LocalDate.parse(text, DateTimeFormatter.ofPattern("yyyy年MM月dd日"));
                } catch (Exception ex) {
                    return null; // not a valid date
                }
            }
        }    

    private Set<LocalDate> loadHolidaysFromDB() {
        Set<LocalDate> holidays = new HashSet<>();
        String sql = "SELECT HolidayDate FROM fsp_uat.holidays WHERE HolidayDate >= ? AND HolidayDate <= ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Optional: load only next 3 years to keep set small
            LocalDate start = LocalDate.now().minusYears(1);
            LocalDate end   = LocalDate.now().plusYears(3);

            pstmt.setDate(1, java.sql.Date.valueOf(start));
            pstmt.setDate(2, java.sql.Date.valueOf(end));

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                holidays.add(rs.getDate("HolidayDate").toLocalDate());
            }
        } catch (SQLException e) {
            // In real project: log error but don't crash startup
            System.err.println("Failed to load holidays: " + e.getMessage());
            e.printStackTrace();
        }
        return Set.copyOf(holidays); // immutable & thread-safe
    }

    public Set<LocalDate> addBusinessDays(LocalDate start, int businessDays) {
            return addBusinessDays(start, businessDays, HOLIDAYS);
    }
    
    public Set<LocalDate> addBusinessDays(LocalDate start, int businessDays, Set<LocalDate> extraHolidays){
        if (businessDays <= 0) return Set.of(start);
        Set<LocalDate> datevec     = new HashSet<>();
        Set<LocalDate> allHolidays = new HashSet<>(HOLIDAYS);
        LocalDate date = start;
        int added      = 0;
        datevec.add(date);

        if (extraHolidays != null) allHolidays.addAll(extraHolidays); 
        while (added < businessDays) {
            date = date.plusDays(1);
            DayOfWeek dow = date.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY
                && dow != DayOfWeek.SUNDAY
                && !allHolidays.contains(date)){
                added++;
                datevec.add(date);}
        }
        return datevec;
    }    

    public Set<LocalDate> spanBusinessDays(LocalDate start, LocalDate enddate) {
        LocalDate date = start;
        Set<LocalDate> datevec     = new TreeSet<>();
        Set<LocalDate> allHolidays = new HashSet<>(HOLIDAYS);
        int added = 0;
        datevec.add(date);

        while (date.isBefore(enddate)) {
            date = date.plusDays(1);
            DayOfWeek dow = date.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY 
                && dow != DayOfWeek.SUNDAY
                && !allHolidays.contains(date)) {
                added++;datevec.add(date);}
        }
        return datevec;
    }    
}