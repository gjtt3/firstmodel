package Control;

import CombineTest.CombineData;
import CombineTest.CombineTable;
import utility.ConfigManager;
import utility.ExcelExporter;
import utility.MysqlConnection;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BookPanel extends JPanel {
    private GridBagLayout gbaglayout;
    private GridBagConstraints constraints;
    private JComboBox userCmb;
    private String dbSchema;
    private JTextField startdateField;
    private JTextField dateField;
    private JButton loadButton;

    private JTable tableFutureTrade;
    private DefaultTableModel tableModelProduct;

    private JComboBox bookUserCmb;
    private JComboBox bookAccountCmb;
    private JRadioButton bookAccountRadio;
    private JTextField bookAccountField;
    private JTextField bookDateField;
    private JTextField bookInstrumentField;
    private JTextField bookMultiField;
    private JTextField bookPriceField;
    private JComboBox bookDirectionCmb;
    private JTextField bookLotsField;
    private JTextField bookFeesField;
    private JTextField bookPaidField;
    private JComboBox bookStrategyCmb;
    private JRadioButton bookStrategyRadio;
    private JTextField bookStrategyField;
    private JTextField bookRemarkField;
    private JComboBox bookParentTradeCmb;
    private String strFullTrade;
    private JTextField bookTradeIDField;
    private JButton butBookCommit;
    private String dbBookSchema;

    private String strCurrentDate;
    private String strStartDate;
    private List<String> listAccounts;
    private List<String> listParentTradeID;
    private MysqlConnection conn;
    private JFrame parentFrame;
    private String user_role;

    public BookPanel(JFrame frame,String user_role) {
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

        JLabel startDatelable = new JLabel("开始日期:");
        startdateField = new JTextField(18);
        JLabel datelable = new JLabel("结束日期:");
        dateField = new JTextField(18);
        loadButton = new JButton("刷新期货数据");
        inputPanel.add(userlable);
        inputPanel.add(userCmb);
        inputPanel.add(startDatelable);
        inputPanel.add(startdateField);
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
                LoadFutureTradingData();
                loadButton.setText("刷新期货数据");
                loadButton.setEnabled(true);
            }
        });
        loadButton.setText("Loading....");
        loadButton.setEnabled(false);

        tableModelProduct = new DefaultTableModel();
        tableFutureTrade = new JTable(tableModelProduct);

        JScrollPane scrollPanel01 = new JScrollPane(tableFutureTrade);
        constraints.weighty=1;
        constraints.gridwidth=GridBagConstraints.REMAINDER;    //结束行
        constraints.weightx=0.6;
        MakePanel(scrollPanel01,this,gbaglayout,constraints);

        JPanel bookPanel = new JPanel(new GridLayout(1,1,10,10));
        //JPanel bookPanel = new JPanel();
        constraints.gridwidth=1;
        MakeJPanel(bookPanel,this,gbaglayout,constraints);
        constraints.weightx=0.4;
        InitBookPanel(bookPanel);
        //右键菜单
        tableFutureTrade.setComponentPopupMenu(createRightClickMenu());
    }

    public void InitData(){
        GetCurrentDate();
        InitbookAccountCmb();
        InitParentTradeCmb();
        dateField.setText(strCurrentDate);
        bookDateField.setText(strCurrentDate);
        startdateField.setText(strStartDate);
        LoadFutureTradingData();
        loadButton.setText("刷新期货数据");
        loadButton.setEnabled(true);
    }

    private void  InitUserCmb(){
        List<String> userBookList = ConfigManager.GetConfigManager().getBookUserList(this.user_role);
        for (int i = 0; i < userBookList.size(); i++){
            userCmb.addItem(userBookList.get(i));
        }
        dbSchema = ConfigManager.GetConfigManager().bookingUserMap.get(userCmb.getSelectedItem().toString());
        userCmb.addItemListener(new ItemListener(){
            public void itemStateChanged(ItemEvent event) {
                switch (event.getStateChange()){
                    case ItemEvent.SELECTED:
                        System.out.println("选中" + event.getItem());
                        dbSchema = ConfigManager.GetConfigManager().bookingUserMap.get(userCmb.getSelectedItem().toString());
                        GetCurrentDate();
                        LoadFutureTradingData();
                        break;
                    case ItemEvent.DESELECTED:
                        //System.out.println("取消选中"+event.getItem());
                        break;
                }
            }
        });
    }

    private void InitbookUserCmb(){
        List<String> userBookList = ConfigManager.GetConfigManager().getBookUserList(this.user_role);
        for (int i = 0; i < userBookList.size(); i++){
            bookUserCmb.addItem(userBookList.get(i));
        }
        dbBookSchema = ConfigManager.GetConfigManager().bookingUserMap.get(bookUserCmb.getSelectedItem().toString());
        bookUserCmb.addItemListener(new ItemListener(){
            public void itemStateChanged(ItemEvent event) {
                switch (event.getStateChange()){
                    case ItemEvent.SELECTED:
                        System.out.println("选中" + event.getItem());
                        dbBookSchema = ConfigManager.GetConfigManager().bookingUserMap.get(bookUserCmb.getSelectedItem().toString());
                        InitbookAccountCmb();
                        InitParentTradeCmb();
                        GenrateTradeID(true);
                        break;
                    case ItemEvent.DESELECTED:
                        //System.out.println("取消选中"+event.getItem());
                        break;
                }
            }
        });
    }

    private void  InitbookAccountCmb(){
        bookAccountCmb.removeAllItems();
        GetAccount();
        for (int i = 0; i < listAccounts.size();i++){
            bookAccountCmb.addItem(listAccounts.get(i));
        }

        bookAccountCmb.addItemListener(new ItemListener(){
            public void itemStateChanged(ItemEvent event) {
                switch (event.getStateChange()){
                    case ItemEvent.SELECTED:
                        System.out.println("选中" + event.getItem());
                        GenrateTradeID(true);
                        break;
                    case ItemEvent.DESELECTED:
                        //System.out.println("取消选中"+event.getItem());
                        break;
                }
            }
        });
    }

    private void InitboolDirectionCmd(){
        for (int i = 0; i < ConfigManager.GetConfigManager().bookingDirectionList.size(); i++){
            bookDirectionCmb.addItem(ConfigManager.GetConfigManager().bookingDirectionList.get(i));
        }
    }

    private void InitParentTradeCmb(){
        bookParentTradeCmb.removeAllItems();
        GetParentTradeID();
        bookParentTradeCmb.addItem("");
        for (int i = 0; i < listParentTradeID.size();i++){
            bookParentTradeCmb.addItem(listParentTradeID.get(i));
        }

        bookParentTradeCmb.addItemListener(new ItemListener(){
            public void itemStateChanged(ItemEvent event) {
                switch (event.getStateChange()){
                    case ItemEvent.SELECTED:
                        System.out.println("选中" + event.getItem());
                        GenrateTradeID(true);
                        break;
                    case ItemEvent.DESELECTED:
                        //System.out.println("取消选中"+event.getItem());
                        break;
                }
            }
        });
    }

    private void InitStrategyCmb(){
        for (int i = 0; i < ConfigManager.GetConfigManager().bookingStrategyList.size(); i++){
            bookStrategyCmb.addItem(ConfigManager.GetConfigManager().bookingStrategyList.get(i));
        }

        bookStrategyCmb.addItemListener(new ItemListener(){
            public void itemStateChanged(ItemEvent event) {
                switch (event.getStateChange()){
                    case ItemEvent.SELECTED:
                        System.out.println("选中" + event.getItem());
                        GenrateTradeID(true);
                        break;
                    case ItemEvent.DESELECTED:
                        //System.out.println("取消选中"+event.getItem());
                        break;
                }
            }
        });
    }

    private void InitBookPanel(JPanel bookPanel){
        Panel panelContent = new Panel();
        panelContent.setBackground(Color.lightGray);
        //Panel panelEmpty1 = new Panel();
        bookPanel.add(panelContent,BorderLayout.EAST);
        //bookPanel.add(panelEmpty1,BorderLayout.CENTER);

        GridBagLayout gbl=new GridBagLayout();
        GridBagConstraints gbc=new GridBagConstraints();
        panelContent.setLayout(gbl);
        gbc.fill=GridBagConstraints.BOTH;
        gbc.insets = new Insets(2,2,2,2);
        JLabel book_userlable = new JLabel("用户:");
        Add_Component(panelContent,gbl,book_userlable,gbc,0,0,1,1,0,0);

        bookUserCmb = new JComboBox();
        bookUserCmb.setSize(100,20);
        InitbookUserCmb();
        Add_Component(panelContent,gbl,bookUserCmb,gbc,1,0,1,1,0,0);

        JLabel book_accountLabel=new JLabel("账户：");
        Add_Component(panelContent,gbl,book_accountLabel,gbc,0,1,1,1,0,0);

        bookAccountCmb = new JComboBox();
        Add_Component(panelContent,gbl,bookAccountCmb,gbc,1,1,1,1,0,0);

        bookAccountRadio = new JRadioButton("新建账户",false);
        bookAccountField = new JTextField(18);
        bookAccountRadio.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    bookAccountCmb.setEnabled(false);
                    bookAccountField.setEnabled(true);
                }else{
                    bookAccountCmb.setEnabled(true);
                    bookAccountField.setEnabled(false);
                }
                GenrateTradeID(true);
            }
        });
        Add_Component(panelContent,gbl,bookAccountRadio,gbc,2,1,1,1,0,0);

        bookAccountField = new JTextField(18);
        bookAccountField.getDocument().addDocumentListener(new DocumentListener(){
            public void changedUpdate(DocumentEvent e){
                System.out.println("Attribute Changed" + bookAccountField.getText());
                GenrateTradeID(true);
            }

            public void insertUpdate(DocumentEvent e){
                System.out.println("Text Inserted:" + bookAccountField.getText());
                GenrateTradeID(true);
            }

            public void removeUpdate(DocumentEvent e){
                System.out.println("Text removed:" + bookAccountField.getText());
                GenrateTradeID(true);
            }
        });
        bookAccountField.setEnabled(false);
        Add_Component(panelContent,gbl,bookAccountField,gbc,3,1,1,1,0,0);

        JLabel book_dateLabel=new JLabel("交易日期：");
        Add_Component(panelContent,gbl,book_dateLabel,gbc,4,1,1,1,0,0);

        bookDateField = new JTextField(18);
        bookDateField.getDocument().addDocumentListener(new DocumentListener(){
            public void changedUpdate(DocumentEvent e){
                System.out.println("Attribute Changed" + bookDateField.getText());
                GenrateTradeID(true);
            }

            public void insertUpdate(DocumentEvent e){
                System.out.println("Text Inserted:" + bookDateField.getText());
                GenrateTradeID(false);
            }

            public void removeUpdate(DocumentEvent e){
                System.out.println("Text removed:" + bookDateField.getText());
                GenrateTradeID(true);
            }
        });
        Add_Component(panelContent,gbl,bookDateField,gbc,5,1,1,1,0,0);

        JLabel book_instrumentLabel=new JLabel("标的：");
        Add_Component(panelContent,gbl,book_instrumentLabel,gbc,0,2,1,1,0,0);

        bookInstrumentField = new JTextField(18);
        Add_Component(panelContent,gbl,bookInstrumentField,gbc,1,2,1,1,0,0);

        JLabel book_multiLabel=new JLabel("合约乘数：");
        Add_Component(panelContent,gbl,book_multiLabel,gbc,4,2,1,1,0,0);

        bookMultiField = new JTextField(18);
        Add_Component(panelContent,gbl,bookMultiField,gbc,5,2,1,1,0,0);

        JLabel book_priceLabel=new JLabel("入场价：");
        Add_Component(panelContent,gbl,book_priceLabel,gbc,0,3,1,1,0,0);

        bookPriceField = new JTextField(18);
        Add_Component(panelContent,gbl,bookPriceField,gbc,1,3,1,1,0,0);

        JLabel book_directionLabel=new JLabel("交易方向：");
        Add_Component(panelContent,gbl,book_directionLabel,gbc,4,3,1,1,0,0);

        bookDirectionCmb = new JComboBox();
        InitboolDirectionCmd();
        Add_Component(panelContent,gbl,bookDirectionCmb,gbc,5,3,1,1,0,0);

        JLabel book_lotsLabel=new JLabel("手数(绝对值)：");
        Add_Component(panelContent,gbl,book_lotsLabel,gbc,0,4,1,1,0,0);

        bookLotsField = new JTextField("0.00",18);
        Add_Component(panelContent,gbl,bookLotsField,gbc,1,4,1,1,0,0);

        JLabel book_feesLabel=new JLabel("手续费：");
        Add_Component(panelContent,gbl,book_feesLabel,gbc,4,4,1,1,0,0);

        bookFeesField = new JTextField("0.00",18);
        Add_Component(panelContent,gbl,bookFeesField,gbc,5,4,1,1,0,0);

        JLabel book_strategyLabel=new JLabel("策略：");
        Add_Component(panelContent,gbl,book_strategyLabel,gbc,0,5,1,1,0,0);

        bookStrategyCmb = new JComboBox();
        InitStrategyCmb();
        Add_Component(panelContent,gbl,bookStrategyCmb,gbc,1,5,1,1,0,0);

        bookStrategyRadio = new JRadioButton("新建策略",false);
        bookStrategyField = new JTextField(18);
        bookStrategyRadio.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    bookStrategyCmb.setEnabled(false);
                    bookStrategyField.setEnabled(true);
                }else{
                    bookStrategyCmb.setEnabled(true);
                    bookStrategyField.setEnabled(false);
                }
                GenrateTradeID(true);
            }
        });
        Add_Component(panelContent,gbl,bookStrategyRadio,gbc,2,5,1,1,0,0);

        bookStrategyField.setEnabled(false);
        Add_Component(panelContent,gbl,bookStrategyField,gbc,3,5,1,1,0,0);

        JLabel book_paidLabel=new JLabel("赔付收支：");
        Add_Component(panelContent,gbl,book_paidLabel,gbc,4,5,1,1,0,0);

        bookPaidField = new JTextField("0.00",18);
        Add_Component(panelContent,gbl,bookPaidField,gbc,5,5,1,1,0,0);

        JLabel book_remarkLabel=new JLabel("平仓备注：");
        Add_Component(panelContent,gbl,book_remarkLabel,gbc,0,6,1,1,0,0);

        bookRemarkField = new JTextField("",18);
        Add_Component(panelContent,gbl,bookRemarkField,gbc,1,6,1,3,0,0);

        JLabel book_parentTradeLabel=new JLabel("关联交易编号：");
        Add_Component(panelContent,gbl,book_parentTradeLabel,gbc,0,8,1,1,0,0);

        bookParentTradeCmb = new JComboBox();
        Add_Component(panelContent,gbl,bookParentTradeCmb,gbc,1,8,1,1,0,0);

        JLabel book_TradeIDLabel=new JLabel("交易编号：");
        Add_Component(panelContent,gbl,book_TradeIDLabel,gbc,4,8,1,1,0,0);

        bookTradeIDField= new JTextField("",18);
        Add_Component(panelContent,gbl,bookTradeIDField,gbc,5,8,1,2,0,0);

        butBookCommit = new JButton("提交");
        Add_Component(panelContent,gbl,butBookCommit,gbc,2,10,1,2,0,0);
        butBookCommit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (bookUserCmb.getSelectedItem().toString().equals("绿盟")){
                    CommitFutureTradeLM();
                }else if(bookUserCmb.getSelectedItem().toString().equals("雨哲")){
                    CommitFutureTradeYZ();
                }else{
                    JOptionPane.showConfirmDialog(null, "无效的用户！", "警示框", JOptionPane.DEFAULT_OPTION);
                }
            }
        });
    }

    //获取PNL表中最大日期
    private void GetCurrentDate() {
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        strCurrentDate = currentDate.format(formatter);

        LocalDate startDate = LocalDate.now().plusDays(-15);
        strStartDate = startDate.format(formatter);
    }

    private void GetAccount(){
        listAccounts = new ArrayList<>();
        String query   = " SELECT distinct account FROM "+ dbBookSchema +".pnltable";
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

    private void GetParentTradeID(){
        listParentTradeID = new ArrayList<>();
        String query   = "SELECT distinct trade_id,strategy FROM "+ dbBookSchema +".pnltable where strategy not in ('hedge','autosettle','settle')";
        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null)
            return;

        try{
            while (resultSet.next()) {
                listParentTradeID.add(resultSet.getString("trade_id"));
            }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    private int GetTradeCount(String account, String date){
        int count = 1;
        String query   = "SELECT count(*) as count FROM "+ dbBookSchema +".trade_future where account = '"+ account +"' and  left(date,10) = '"+ date +"';";
        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null)
            return count;

        try{
            while (resultSet.next()) {
                count = resultSet.getInt("count");
            }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
            return count + 1;
        }
    }

    private void LoadFutureTradingData(){
        tableModelProduct.setRowCount(0);
        String start = startdateField.getText().toString();
        String date = dateField.getText().toString();
        System.out.println(date);
        String[] stringArray = {"用户", "账户", "关联交易编号", "交易编号", "交易日", "策略", "标的", "方向", "入场价", "手数", "数量", "手续费", "赔付收支", "平仓备注", "更新时间"};
        String query = "";
        query   = "select client_id,account,parent_id,trade_id,date_format(date,'%Y-%m-%d') as date,\n" +
                "strategy,instrument,b_s,price,lots,quantity,fee,premium_received_paid,remark,update_time \n" +
                "from "+ dbSchema +".trade_future where left(date,10) <= '" + date + "' and left(date,10) >= '"+ start +"' order by date";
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
                        row[i - 1] = String.format("%.0f", resultSet.getObject(i)); //decimalFormat.format(rs.getObject(i));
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
            TableFormat(tableFutureTrade, columnCount,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    private void GenrateTradeID(Boolean flag){
        if(!flag)
            return;
        String strBookDate = bookDateField.getText().toString();
        DateFormat s2d = new SimpleDateFormat("yyyy-MM-dd");
        Date bookDate = null;
        String strdate_lm = "";
        String strdate_yz = "";
        String trade_id = "";
        strFullTrade = "";
        try {
            String regex = "[0-9]{4}-[0-9]{2}-[0-9]{2}";
            Pattern pattern = Pattern.compile(regex);
            Matcher m = pattern.matcher(strBookDate);
            boolean dateFlag = m.matches();
            if (!dateFlag)
                return ;

            bookDate = s2d.parse(strBookDate);
            SimpleDateFormat d2s_lm = new SimpleDateFormat("MMdd");
            strdate_lm = d2s_lm.format(bookDate);

            SimpleDateFormat d2s_yz = new SimpleDateFormat("yyyyMMdd");
            strdate_yz = d2s_yz.format(bookDate);
        } catch (ParseException e) {
            updateUI();
            throw new RuntimeException(e);
        }

        if(bookUserCmb.getSelectedItem().toString() == "绿盟" && !bookStrategyRadio.isSelected()){
            String parentid = bookParentTradeCmb.getSelectedItem().toString();
            strFullTrade = "Acc-" + parentid;
            trade_id = "Acc-" + parentid + "-" + strdate_lm;
            if (bookStrategyCmb.getSelectedItem().toString() == "hedge")
                trade_id += "-hedge";
            else if (bookStrategyCmb.getSelectedItem().toString() == "settle")
                trade_id += "-settleClose";
        }else if(bookUserCmb.getSelectedItem().toString() == "绿盟" && bookStrategyRadio.isSelected()){
            String straccount = "";
            if (bookAccountRadio.isSelected())
                straccount = bookAccountField.getText();
            else
                straccount = bookAccountCmb.getSelectedItem().toString();
            trade_id = straccount + "-" + strdate_yz + "-" + GetTradeCount(straccount,strBookDate);
        }else if (bookUserCmb.getSelectedItem().toString() == "雨哲"){
            String straccount = "";
            if (bookAccountRadio.isSelected())
                straccount = bookAccountField.getText();
            else
                straccount = bookAccountCmb.getSelectedItem().toString();
            trade_id = straccount + "-" + strdate_yz + "-" + GetTradeCount(straccount,strBookDate);
        }
        bookTradeIDField.setText(trade_id);
        updateUI();
    }

    private void CommitFutureTradeLM(){
        String error_msg = "";
        String user_value = ConfigManager.GetConfigManager().userValueMap.get(bookUserCmb.getSelectedItem().toString());
        String account_value = bookAccountCmb.getSelectedItem().toString();
        if (bookAccountRadio.isSelected())
            account_value = bookAccountField.getText();

        String tradeDate_value = String.format("%s 15:00:00",bookDateField.getText());
        String instrument_value = bookInstrumentField.getText();
        double multi_value = 0.0;
        double price_value = 0.0;
        double double_direction_value = 1;
        double lots_value = 0.0;
        double quantity_value = 0.0;
        double fees_value = 0.0;
        double paid_value = 0.0;
        try{
            multi_value = Double.parseDouble(bookMultiField.getText());
        }catch (NumberFormatException e){
            error_msg = "无效的合约乘数";
        }

        try{
            price_value = Double.parseDouble(bookPriceField.getText());
        }catch (NumberFormatException e){
            error_msg = "无效的入场价";
        }

        String direction_value = bookDirectionCmb.getSelectedItem().toString();
        if (user_value.equals("LM"))
            direction_value = ConfigManager.GetConfigManager().bookingDirectionMap.get(bookDirectionCmb.getSelectedItem().toString());

        if (bookDirectionCmb.getSelectedItem().toString().equals("卖"))
            double_direction_value = -1;

        try{
            lots_value = Double.parseDouble(bookLotsField.getText());
        }catch (NumberFormatException e){
            error_msg = "无效的手数";
        }
        lots_value = double_direction_value * lots_value;
        quantity_value = lots_value * multi_value;

        try{
            fees_value = Double.parseDouble(bookFeesField.getText());
        }catch (NumberFormatException e){
            error_msg = "无效的手续费";
        }

        try{
            paid_value = Double.parseDouble(bookPaidField.getText());
        }catch (NumberFormatException e){
            error_msg = "无效的手续费";
        }

        String strategy_value = bookStrategyCmb.getSelectedItem().toString();
        if (bookStrategyRadio.isSelected())
            strategy_value = bookStrategyField.getText();

        String remark_value = bookRemarkField.getText();
        String parentId_value = bookParentTradeCmb.getSelectedItem().toString();
        String tradeId_value = bookTradeIDField.getText();
        String tradeFullId_value = strFullTrade;

        if (!error_msg.isEmpty()){
            JOptionPane.showConfirmDialog(null, error_msg, "警示框", JOptionPane.DEFAULT_OPTION);
            return;
        }else{
            if (account_value.isEmpty()){
                JOptionPane.showConfirmDialog(null, "请检查账户！", "警示框", JOptionPane.DEFAULT_OPTION);
                return;
            } else if (instrument_value.isEmpty()){
                JOptionPane.showConfirmDialog(null, "请检查标的！", "警示框", JOptionPane.DEFAULT_OPTION);
                return;
            } else if (strategy_value.isEmpty()) {
                JOptionPane.showConfirmDialog(null, "请检查合约乘数！", "警示框", JOptionPane.DEFAULT_OPTION);
                return;
            } else if (tradeId_value.isEmpty()) {
                JOptionPane.showConfirmDialog(null, "请检查交易编号！", "警示框", JOptionPane.DEFAULT_OPTION);
                return;
            }
        }

        String query = "replace into "+ dbBookSchema +".trade_future \n" +
                "(client_id,account,account_id,trade_id,trade_full_id,parent_id,date,strategy,instrument,b_s,price,\n" +
                "lots,quantity,fee,premium_received_paid,trans_no,remark,creator,create_time,updater,update_time,deleted,tenant_id)\n" +
                "values \n" +
                "('"+ user_value +"','"+ account_value +"','"+ account_value +"','"+ tradeId_value +"',\n" +
                "'"+ tradeFullId_value +"','"+ parentId_value +"','"+ tradeDate_value +"',\n" +
                "'"+ strategy_value +"','"+ instrument_value +"','"+ direction_value +"','"+ price_value +"',\n" +
                "'"+ lots_value +"','"+ quantity_value +"','"+ fees_value +"','"+ paid_value +"',\n" +
                "'0','"+ remark_value +"','"+ user_role +"',now(),'"+ user_role +"',\n" +
                "now(),0,'1')";
        System.out.println(query);
        Boolean result = this.conn.Update(query);
        if (result)
        {
            JOptionPane.showConfirmDialog(null, "提交成功！", "信息框", JOptionPane.DEFAULT_OPTION);
            GenrateTradeID(true);
            LoadFutureTradingData();
        }
        else
            JOptionPane.showConfirmDialog(null, "提交失败", "警示框", JOptionPane.DEFAULT_OPTION);
    }

    private void CommitFutureTradeYZ(){
        String error_msg = "";
        String user_value = ConfigManager.GetConfigManager().userValueMap.get(bookUserCmb.getSelectedItem().toString());
        String account_value = bookAccountCmb.getSelectedItem().toString();
        if (bookAccountRadio.isSelected())
            account_value = bookAccountField.getText();

        String tradeDate_value = String.format("%s 15:00:00",bookDateField.getText());
        String instrument_value = bookInstrumentField.getText();
        double multi_value = 0.0;
        double price_value = 0.0;
        double double_direction_value = 1;
        double lots_value = 0.0;
        double quantity_value = 0.0;
        double fees_value = 0.0;
        double paid_value = 0.0;
        try{
            multi_value = Double.parseDouble(bookMultiField.getText());
        }catch (NumberFormatException e){
            error_msg = "无效的合约乘数";
        }

        try{
            price_value = Double.parseDouble(bookPriceField.getText());
        }catch (NumberFormatException e){
            error_msg = "无效的入场价";
        }

        String direction_value = bookDirectionCmb.getSelectedItem().toString();
        if (user_value.equals("LM"))
            direction_value = ConfigManager.GetConfigManager().bookingDirectionMap.get(bookDirectionCmb.getSelectedItem().toString());

        if (bookDirectionCmb.getSelectedItem().toString().equals("卖"))
            double_direction_value = -1;

        try{
            lots_value = Double.parseDouble(bookLotsField.getText());
        }catch (NumberFormatException e){
            error_msg = "无效的手数";
        }
        lots_value = double_direction_value * lots_value;
        quantity_value = multi_value * lots_value;

        try{
            fees_value = Double.parseDouble(bookFeesField.getText());
        }catch (NumberFormatException e){
            error_msg = "无效的手续费";
        }

        try{
            paid_value = Double.parseDouble(bookPaidField.getText());
        }catch (NumberFormatException e){
            error_msg = "无效的手续费";
        }

        String strategy_value = bookStrategyCmb.getSelectedItem().toString();
        if (bookStrategyRadio.isSelected())
            strategy_value = bookStrategyField.getText();

        String remark_value = bookRemarkField.getText();
        String parentId_value = bookParentTradeCmb.getSelectedItem().toString();
        String tradeId_value = bookTradeIDField.getText();
        String tradeFullId_value = strFullTrade;

        if (!error_msg.isEmpty()){
            JOptionPane.showConfirmDialog(null, error_msg, "警示框", JOptionPane.DEFAULT_OPTION);
            return;
        }else{
            if (account_value.isEmpty()){
                JOptionPane.showConfirmDialog(null, "请检查账户！", "警示框", JOptionPane.DEFAULT_OPTION);
                return;
            } else if (instrument_value.isEmpty()){
                JOptionPane.showConfirmDialog(null, "请检查标的！", "警示框", JOptionPane.DEFAULT_OPTION);
                return;
            } else if (strategy_value.isEmpty()) {
                JOptionPane.showConfirmDialog(null, "请检查合约乘数！", "警示框", JOptionPane.DEFAULT_OPTION);
                return;
            } else if (tradeId_value.isEmpty()) {
                JOptionPane.showConfirmDialog(null, "请检查交易编号！", "警示框", JOptionPane.DEFAULT_OPTION);
                return;
            }
        }

        String query = "replace into "+ dbBookSchema +".trade_future \n" +
                "(client_id,account,account_id,trade_id,parent_id,date,strategy,instrument,b_s,price,\n" +
                "lots,quantity,fee,premium_received_paid,trans_no,remark,creator,create_time,updater,update_time,deleted,tenant_id)\n" +
                "values \n" +
                "('"+ user_value +"','"+ account_value +"','"+ account_value +"','"+ tradeId_value +"',\n" +
                "'"+ parentId_value +"','"+ tradeDate_value +"',\n" +
                "'"+ strategy_value +"','"+ instrument_value +"','"+ direction_value +"','"+ price_value +"',\n" +
                "'"+ lots_value +"','"+ quantity_value +"','"+ fees_value +"','"+ paid_value +"',\n" +
                "'0','"+ remark_value +"','"+ user_role +"',now(),'"+ user_role +"',\n" +
                "now(),0,'1')";
        System.out.println(query);
        Boolean result = this.conn.Update(query);
        if (result) {
            JOptionPane.showConfirmDialog(null, "提交成功！", "信息框", JOptionPane.DEFAULT_OPTION);
            GenrateTradeID(true);
            LoadFutureTradingData();
        }
        else
            JOptionPane.showConfirmDialog(null, "提交失败", "警示框", JOptionPane.DEFAULT_OPTION);

    }

    public void Add_Component(Panel panel,GridBagLayout gbl,Component comp,GridBagConstraints gbc,int gridx,int gridy,int gridheight,int gridwidth,int weight_x,int weight_y){
        gbc.weightx=weight_x;
        gbc.weighty=weight_y;
        gbc.gridheight=gridheight;
        gbc.gridwidth=gridwidth;
        gbc.gridx=gridx;
        gbc.gridy=gridy;
        gbl.setConstraints(comp, gbc);
        panel.add(comp);
    }

    //向JFrame中添加JScrollPane按钮
    public void MakePanel(JScrollPane pane,JPanel panel,GridBagLayout gridBagLayout,GridBagConstraints constraints) {
        gridBagLayout.setConstraints(pane,constraints);
        panel.add(pane);
    }

    //向JFrame中添加JPane按钮
    public void MakeJPanel(JPanel pane,JPanel panel,GridBagLayout gridBagLayout,GridBagConstraints constraints) {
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
        JMenuItem DeleteItem = new JMenuItem("删除");

        DeleteItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = tableFutureTrade.getSelectedRow();
                int column = tableFutureTrade.getSelectedColumn();
                if (row < 0 || row >= tableFutureTrade.getRowCount() || column < 0 || column >= tableFutureTrade.getColumnCount())
                    return;
                String client = (String) tableFutureTrade.getValueAt(row, 0);
                String account = (String) tableFutureTrade.getValueAt(row, 1);
                String parentId = (String) tableFutureTrade.getValueAt(row, 2);
                String TradeID = (String) tableFutureTrade.getValueAt(row, 3);
                String strTradeDate = (String) tableFutureTrade.getValueAt(row, 4);
                String strategy = (String) tableFutureTrade.getValueAt(row, 5);
                String instrument = (String) tableFutureTrade.getValueAt(row, 6);
                String direction = (String) tableFutureTrade.getValueAt(row, 7);
                String lots = (String) tableFutureTrade.getValueAt(row, 9);
                String quantity = (String) tableFutureTrade.getValueAt(row, 10);
                String remark = (String) tableFutureTrade.getValueAt(row, 13);
                String updateDate = (String) tableFutureTrade.getValueAt(row, 14);
                String msg = String.format("确认删除交易?%n 用户：%s  账户：%s  交易编号：%s %n 交易日期：%s  策略：%s  合约：%s 方向：%s 手数：%s",client,account,TradeID,strTradeDate,strategy,instrument,direction,lots);
                int flag = JOptionPane.showConfirmDialog(null, msg);
                System.out.println("结果" + flag);

                if (flag != 0)
                    return;

                String deleteSql = "delete from "+ dbBookSchema +".trade_future \n" +
                        "where client_id = '"+ client +"'\n" +
                        "and account = '"+ account +"'\n" +
                        "and trade_id = '"+ TradeID +"'\n" +
                        "and parent_id = '"+ parentId +"'\n" +
                        "and left(date,10) = '"+ strTradeDate +"'\n" +
                        "and strategy = '"+ strategy +"'\n" +
                        "and instrument = '"+ instrument +"'\n" +
                        "and b_s = '"+ direction +"'\n" +
                        "and lots = '"+ lots +"'\n" +
                        "and quantity = '"+ quantity +"'\n" +
                        "and remark = '"+ remark +"'";
                System.out.println(deleteSql);
                Boolean result = conn.Update(deleteSql);
                if (result) {
                    JOptionPane.showConfirmDialog(null, "删除成功！", "信息框", JOptionPane.DEFAULT_OPTION);
                    LoadFutureTradingData();
                }
                else
                    JOptionPane.showConfirmDialog(null, "删除失败", "警示框", JOptionPane.DEFAULT_OPTION);
            }
        });
        rightClickMenu.add(DeleteItem);
      return rightClickMenu;
    }
}
