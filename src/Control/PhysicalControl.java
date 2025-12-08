package Control;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Vector;

import utility.MysqlConnection;
import java.awt.*;
import java.sql.Connection;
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
import java.util.Map;
import java.util.ResourceBundle.Control;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.spi.CalendarDataProvider;
import java.util.stream.Collectors;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import utility.ConfigManager;
import utility.ExcelExporter;
import utility.MysqlConnection;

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

    private JPanel midleftPanel;
    private JPanel panelB;
    private JPanel rightPanel;
    private Map<String, JComboBox<String>> comboMap = new HashMap<>();
    private Map<String, JComboBox<String>> comboMap1= new HashMap<>();
    private Map<String, JComboBox<String>> comboMap2= new HashMap<>();

    private Connection conn;
    private JButton submitButton;
    public record SpotIndex(String asset, String name,String longname) {};
    private List<SpotIndex> spotIndexData;
    private Map<String, SpotIndex> spotIndexMap = new HashMap<>();
    private Set<LocalDate> HOLIDAYS;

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



    public void PhysicalControl_Init() {

        setLayout(new BorderLayout());
        HOLIDAYS = loadHolidaysFromDB();

        // ====================== 1. Top toolbar (full width) ======================
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        loadButton = new JButton("刷新数据");
        topBar.add(loadButton);
        topBar.add(new JLabel("表格支持右键展示明细和右键导出"));
        add(topBar, BorderLayout.NORTH);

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
        leftVerticalSplit.setResizeWeight(0.5);           // top panel gets 60% of left space

        JPanel upperleftPanel = new JPanel(new BorderLayout());
        upperleftPanel.setBorder(BorderFactory.createTitledBorder("新增/编辑 现货业务"));

        JPanel formWrapper = new JPanel();
        formWrapper.setLayout(new BoxLayout(formWrapper, BoxLayout.Y_AXIS));
        formWrapper.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        upperleftPanel.add(new JScrollPane(formWrapper), BorderLayout.CENTER);
        leftVerticalSplit.setTopComponent(upperleftPanel);

        // Panel B – 左边中间的左面板 (your big ControlCenter table)
        JSplitPane leftBottomSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        leftBottomSplit.setDividerSize(8);
        leftBottomSplit.setResizeWeight(0.5);           // top panel gets 60% of left space
        midleftPanel = new JPanel(new BorderLayout());
        midleftPanel.setBorder(BorderFactory.createTitledBorder("编辑现货价格"));

        midleftPanel.add(new JScrollPane(), BorderLayout.CENTER);
        leftBottomSplit.setTopComponent(midleftPanel);

        // Panel C – 下面的左面板 (you can put anything here: filters, small table, log, etc.)
        panelB = new JPanel(new BorderLayout());
        panelB.setBorder(BorderFactory.createTitledBorder("这里设置现货交易期限"));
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

        JPanel formWrapper2 = new JPanel();
        formWrapper2.setLayout(new BoxLayout(formWrapper2, BoxLayout.Y_AXIS));
        formWrapper2.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        rightPanel.add(new JScrollPane(CalendarTable), BorderLayout.CENTER);
        mainHorizontalSplit.setRightComponent(rightPanel);

        // ====================== 3. Add everything ======================
        add(mainHorizontalSplit, BorderLayout.CENTER);
        buildOriginalUI(formWrapper);  
        setPrice(midleftPanel,"已入库/已定价");
        setStartEndDate(panelB);
        //setCalendar();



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

    private void buildOriginalUI(JPanel panel){
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        String[] AssetList = CollectAssetList();
        List<QuoteItem> quoteList = new ArrayList<>();
        quoteList.add(new QuoteItem("业务账户", new String[]{"雨哲现货","清特现货","南胶现货"}, "选择现货业务账户"));
        quoteList.add(new QuoteItem("策略名称", new String[]{"采购","销售","库存","生产"}, "选择现货策略名称"));
        quoteList.add(new QuoteItem("商品名称", AssetList, "选择交易商品"));
        quoteList.add(new QuoteItem("挂钩期货", new String[]{"TA601","EG2601"}, "选择挂钩期货合约"));
        quoteList.add(new QuoteItem("商品指数", new String[]{"index1","index2"}, "选择挂钩现货指数"));
        quoteList.add(new QuoteItem("物流环节", new String[]{"采购","销售","库存","生产"}, "选择业务类别"));
        quoteList.add(new QuoteItem("计价方式", new String[]{"固定价","合约价","指数定价","基差点价"}, "确定定价方式"));
        quoteList.add(new QuoteItem("交易数量", new String[]{"1000"}, "交易数量"));
        quoteList.add(new QuoteItem("已入库", new String[]{"是","否"}, "现货是否已经入库"));
        quoteList.add(new QuoteItem("已定价", new String[]{"是","否"}, "是否已定价"));
        quoteList.add(new QuoteItem("交货频率", new String[]{"单次","多日"}, "交货次数"));
        quoteList.add(new QuoteItem("业务编号", new String[]{"acc_quote_123"}, "业务编号"));

        int ColumnAdj = 0;
        int RowAdj = 0;
        for (int i = 0; i < 12; i++) {
            String itemName = quoteList.get(i).getTitle();
            String hintText = quoteList.get(i).getHint();
            Object[] inputinfo = quoteList.get(i).getParameters();

            JLabel hint = new JLabel(hintText);
            JComboBox<String> inputBox = new JComboBox<>(toStringArray(inputinfo));
            inputBox.putClientProperty("name", itemName);
            inputBox.setEditable(true);

            if (i < 6) {
                ColumnAdj = 0;
                RowAdj = 0;
            } else {
                ColumnAdj = 3;
                RowAdj = 6;
            }

            gbc.gridx = 0 + ColumnAdj; gbc.gridy = i - RowAdj;
            panel.add(new JLabel(itemName + ":"), gbc);

            gbc.gridx = 1 + ColumnAdj;
            panel.add(inputBox, gbc);

            gbc.gridx = 2 + ColumnAdj;
            gbc.anchor = GridBagConstraints.WEST;
            hint.setFont(new Font("Microsoft YaHei", Font.ITALIC, 11));
            hint.setForeground(Color.GRAY);
            panel.add(hint, gbc);

            comboMap.put(itemName, inputBox);
        }
        gbc.gridx = 0; gbc.gridy = 13;
        gbc.gridwidth = 6;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(30, 0, 10, 0);
        submitButton = new JButton("提交业务");
        submitButton.setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
        submitButton.addActionListener(e -> submitForm());
        panel.add(submitButton, gbc);        
        enableAutoQuoteIdUpdate();
        enableAutoIndexUpdate();
        autoGenerateQuoteId();
        enableAutoTermUpdate();
        enableAutoCalendarUpdate();        
    }


    private void submitForm() {
        record Field(String key, String unit) {}
        
        Field[] fields = {
            new Field("做市账户", null),
            new Field("目标参数", null),
            new Field("定价类别",null),
            new Field("期权类别",null),
            new Field("行权价计算",null),
            new Field("合约一", null),
            new Field("合约二",  null),
            new Field("权重一",null),
            new Field("权重二",null),
            new Field("观察天数"," 天"),
            new Field("行权价虚实度",null),
            new Field("赔付倍数","×"),
            new Field("波动率买卖价差",null),
            new Field("相关性买卖价差",null),
            new Field("报价精度",null),
            new Field("报价编号", null)
        };

        // 用迴圈一次取出所有值
        String[] values       = new String[fields.length];
        StringBuilder display = new StringBuilder("══════ 报价申请提交成功！═════\n");

        for (int i = 0; i < fields.length; i++) {
            String value = (String) comboMap.get(fields[i].key()).getSelectedItem();
            values[i]    = value != null ? value : "";
            String displayValue   = value;
            if (fields[i].unit() != null) {
                displayValue += fields[i].unit();
            }
            display.append(String.format("%s: %s\n", fields[i].key(), displayValue));
        }
        display.append("敲出模式: auto\n");

        // 必填檢查
        if (values[0].isBlank() || values[15].isBlank()) {
            showError("请填写做市账号和报价编码！");
            return;
        }

        // 寫入資料庫
        String sql = """
            INSERT INTO market_maker.setup_spreadaccumulator
            (account,target,premium_type,deal_type,strike_mode,
            contract1,contract2,w1,w2,obs_days,moneyness,
            leverage,bid_ask_vol12,bid_ask_corr,quote_gran,quote_id,ko_mode)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
            """;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                pstmt.setString(i + 1, values[i]);
            }
            pstmt.setString(17, "auto");  // ko_mode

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

    private void enableAutoIndexUpdate() {
        String[] watchKeys = {"商品名称"};

        for (String key : watchKeys) {
            JComboBox<String> combo = comboMap.get(key);
            if (combo != null) {
                combo.addActionListener(e -> autoUpdateIndexList());
            }
        }
    }

    private void autoUpdateIndexList() {
        String assetname = getComboValue("商品名称");
        String sql = "SELECT distinct note FROM market_maker.spotindex_definition where asset ='"+assetname+"'";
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
        updateComboBoxItems("商品指数",indexname);
    }

    public void updateComboBoxItems(String title, String[] newItems) {
        JComboBox<String> combo = comboMap.get(title);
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

        String quoteId = String.format("PHY_%s_%s_%s_%s_%s",
                 c1, c2, dealtype, moneyness, lev);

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
            "计价方式", "已入库", "已定价", "交货频率", "物流环节"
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
                    // 任意键抬起就触发（最灵敏）
                    setCalendar();
                }
            });

            // 再加一个保险：按 Enter 也一定触发（用户习惯）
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
        String p1 = getComboValue("计价方式");
        String p2 = getComboValue("已入库");
        String p3 = getComboValue("已定价");
        String p4 = getComboValue("交货频率");
        String p5 = getComboValue("物流环节");
        String DealMode1="";
        if ((p2=="是")&&(p3=="是")){
            DealMode1="已入库/已定价";
        }
        else if ((p2=="是")&&(p3=="否")){
            DealMode1="已入库/未定价";
        }
        else if ((p2=="否")&&(p3=="是")){
            DealMode1="未入库/已定价";
        }
        else if ((p2=="否")&&(p3=="否")){
            DealMode1="未入库/未定价";
        }
        setPrice(midleftPanel,DealMode1);
        //setStartEndDate(panelB);
        setCalendar();
    }

    private void setPrice(JPanel panel,String DealMode){
        panel.removeAll();;
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(2, 2, 2, 2);

        String[] AssetList        = CollectAssetList();
        List<QuoteItem> quoteList = new ArrayList<>();
        if ((DealMode=="已入库/未定价")||(DealMode=="未入库/未定价")){
            quoteList.add(new QuoteItem("挂钩期货", new String[]{"TA601","EG2601"}, "选择挂钩期货合约"));
            quoteList.add(new QuoteItem("商品指数", new String[]{"index1","index2"}, "选择挂钩现货指数"));}
        else if((DealMode=="已入库/已定价")||(DealMode=="未入库/已定价")){
            quoteList.add(new QuoteItem("固定价格", new String[]{"0.00"}, "输入固定价格"));}
        else{
            quoteList.add(new QuoteItem("固定价格", new String[]{"0.00"}, "输入固定价格"));}
        
        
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
        panel.revalidate();   // Re-calculate layout with new components
        panel.repaint();      // Redraw the panel
    }

    private void setStartEndDate(JPanel panel){
        panelB.removeAll();;
        panelB.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(2, 2, 2, 2);
        String[] AssetList  = CollectAssetList();
        List<QuoteItem> quoteList = new ArrayList<>();

        LocalDate today     = LocalDate.now();
        LocalDate nextWeek  = today.plusWeeks(1);

        quoteList.add(new QuoteItem("交货起始", new Object[]{today}, "选择交货起始日"));
        quoteList.add(new QuoteItem("交货结束", new Object[]{nextWeek}, "选择交货结束日"));
        quoteList.add(new QuoteItem("日历日/交易日", new String[]{"日历日","交易日"}, "选择交货时间是否仅覆盖交易日"));
        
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

    private void setCalendar(){
        Vector<String> columnNames = new Vector<>();
        columnNames.add("日期");
        columnNames.add("数量");
        columnNames.add("价格模式");
        columnNames.add("价格");
        String p4 = getComboValue("交货频率");
        
        Vector<Vector<Object>> data = new Vector<>();
        LocalDate start;
        LocalDate enddate;
        if (p4=="单次"){
            start   = getComboValue2("交货起始");
            enddate = getComboValue2("交货结束");}
        else {
            start   = getComboValue2("交货起始");
            enddate = getComboValue2("交货结束");}

        Set<LocalDate> datevec       = spanBusinessDays(start, enddate);
        List<LocalDate> CalendarDates= new ArrayList<>(datevec); // keeps insertion order in HashSet? No → use LinkedHashSet if order matters
        DateTimeFormatter formatter  = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        double basePrice = 100.0;
        CalendarModel.setRowCount(0);
        CalendarModel.setColumnIdentifiers(new String[]{"日期", "数量", "价格模式", "价格"});        
        String p1 = getComboValue("计价方式");
        Double DQuantity  = Double.parseDouble(getComboValue("交易数量"));
        for (int i = 0; i < datevec.size(); i++) {
            LocalDate date = CalendarDates.get(i);
            basePrice += Math.random() * 4 - 2;  // ±2 random move
            Vector<Object> row = new Vector<>();
            row.add(date.format(formatter));     // or just date if you don't mind default toString()
            row.add(String.format("%.2f", DQuantity)); // Quantity
            row.add(p1);           
            row.add(String.format("%.2f", basePrice)); // Price

            CalendarModel.addRow(row);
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