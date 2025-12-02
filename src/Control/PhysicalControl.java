package Control;
import javax.swing.*;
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
import java.util.HashMap;  
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PhysicalControl extends JPanel {
    private Map<String, JComboBox<String>> comboMap = new HashMap<>();
    private Connection conn;
    private JButton submitButton;
    public record SpotIndex(String asset, String name,String longname) {};
    private List<SpotIndex> spotIndexData;
    private Map<String, SpotIndex> spotIndexMap = new HashMap<>();

    public void SetConn(MysqlConnection conn) {
        Connection realConn = conn.getConnection();
        this.conn = realConn;
    }

    public class QuoteItem {
        private String title;           
        private String[] parameters;    
        private String hint;

        public QuoteItem(String title, String[] parameters,String hint) {
            this.title = title;
            this.parameters = parameters;
            this.hint = hint;
        }
        public String getTitle() { return title; }
        public String[] getParameters() { return parameters; }
        public String getHint() { return hint; }        

        @Override
        public String toString() {
            return title + " → " + Arrays.toString(parameters);
        }
    }    

    public void PhysicalControl_Init() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setSize(500,1100);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        String[] AssetList = CollectAssetList();
        List<QuoteItem> quoteList = new ArrayList<>();
        quoteList.add(new QuoteItem("业务账户", new String[]{"雨哲现货","清特现货"},"选择现货业务账户"));
        quoteList.add(new QuoteItem("策略名称", new String[]{"现货采购","现货销售"},"选择现货策略名称"));
        quoteList.add(new QuoteItem("商品名称", AssetList,                        "选择交易商品"));
        quoteList.add(new QuoteItem("挂钩期货", new String[]{"TA601","EG2601"},    "选择挂钩期货合约"));
        quoteList.add(new QuoteItem("商品指数", new String[]{"index1","index2"},   "选择挂钩现货指数"));
        quoteList.add(new QuoteItem("交易类别", new String[]{"采购","销售","库存","生产"},        "选择业务类别"));
        quoteList.add(new QuoteItem("计价方式", new String[]{"固定价","合约价","指数定价","基差点价"},  "确定定价方式"));
        quoteList.add(new QuoteItem("交易数量", new String[]{"1000"},              "交易数量"));
        quoteList.add(new QuoteItem("是否入库", new String[]{"是","否"},           "现货是否已经入库"));
        quoteList.add(new QuoteItem("观察天数", new String[]{"20","40","60"},      "期权观察天数(交易日)"));
        quoteList.add(new QuoteItem("行权价虚实度",   new String[]{"0.015","0.005","0.01","0.015","0.02","0.025"},"行权价虚实度(绝对值)"));
        quoteList.add(new QuoteItem("赔付倍数", new String[]{"2","1","1.5","2"},   "行权时数量倍数"));
        quoteList.add(new QuoteItem("波动率买卖价差", new String[]{"0.05","0.08","0.10","0.15"},"波动率买卖价差(同时适用腿一/二"));
        quoteList.add(new QuoteItem("相关性买卖价差", new String[]{"0.05","0.08","0.10","0.15"},"相关性买卖价差"));
        quoteList.add(new QuoteItem("报价精度", new String[]{"5","10","20","50"},  "报价精度"));
        quoteList.add(new QuoteItem("报价编号", new String[]{"acc_quote_123"},     "报价编号"));
        int ColumnAdj =0;
        int RowAdj    = 0;
        for (int i =0;i<16;i++){
            String itemName    = quoteList.get(i).getTitle();
            String hintText    = quoteList.get(i).getHint();
            String[] inputinfo = quoteList.get(i).getParameters();
            JLabel hint        = new JLabel(hintText);
            JComboBox<String> inputBox = new JComboBox<>(inputinfo);
            inputBox.putClientProperty("name",itemName);
            inputBox.setEditable(true);
            
            if (i<8) {
                ColumnAdj = 0;
                RowAdj    = 0;
            } else {
                ColumnAdj = 3;
                RowAdj    = 8;
            };
            gbc.gridx = 0+ColumnAdj; gbc.gridy = i-RowAdj; mainPanel.add(new JLabel(itemName+":"), gbc);
            gbc.gridx = 1+ColumnAdj; mainPanel.add(inputBox, gbc);
            gbc.gridx = 2+ColumnAdj; gbc.anchor = GridBagConstraints.WEST;
            hint.setFont(new Font("Microsoft YaHei", Font.ITALIC, 11));
            hint.setForeground(Color.GRAY);
            mainPanel.add(hint, gbc);   
            comboMap.put(itemName, inputBox);}

        enableAutoQuoteIdUpdate();
        enableAutoIndexUpdate();
        autoGenerateQuoteId();

        gbc.gridx  = 6; gbc.gridy = 16;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        submitButton = new JButton("Submit");
        submitButton.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(submitButton, gbc);

        submitButton.addActionListener(e -> submitForm());

        add(mainPanel);
        setVisible(true);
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
    
                // Convert List → String[]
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
        String[] watchKeys = {
            "业务账户", "策略名称", "商品名称", "挂钩期货", "交易类别"
        };

        for (String key : watchKeys) {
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
        String lev      = getComboValue("交易类别");

        String quoteId = String.format("PHY_%s_%s_%s_%s_%s",
                 c1, c2, dealtype, moneyness, lev);

        JComboBox<String> quoteBox = comboMap.get("报价编号");
        quoteBox.setSelectedItem(quoteId);

        if (quoteBox.isEditable()) {
            JTextField editor = (JTextField) quoteBox.getEditor().getEditorComponent();
            editor.setText(quoteId);
            editor.selectAll(); 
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
}