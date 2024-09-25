package Control;

import utility.ConfigManager;
import utility.MysqlConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class DaliyPnlPanel extends JPanel {
    private JComboBox userCmb;
    private String dbSchema;
    private JComboBox accountCmb;
    private JTextField dateField;
    private JButton loadButton;

    private JTable table0;
    private JTable table1;
    private DefaultTableModel tableModel0;
    private DefaultTableModel tableModel1;

    private String currentData;
    private MysqlConnection conn;
    private List<String> listAccounts;

    public DaliyPnlPanel() {

    }

    public void SetConn(MysqlConnection conn) {
        this.conn = conn;
    }

    public void InitUI(){
        GridBagLayout gbaglayout=new GridBagLayout();    //创建GridBagLayout布局管理器
        GridBagConstraints constraints=new GridBagConstraints();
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
                LoadDaliyPNLData();
                loadButton.setText("刷新损益");
                loadButton.setEnabled(true);
            }
        });
        loadButton.setText("Loading....");
        loadButton.setEnabled(false);

        //添加JTable
        tableModel0 = new DefaultTableModel();
        tableModel1 = new DefaultTableModel();
        table0 = new JTable(tableModel0);
        table1 = new JTable(tableModel1);
        JScrollPane scrollPanel0 = new JScrollPane(table0);
        JScrollPane scrollPanel1 = new JScrollPane(table1);

        constraints.weightx=1;    // 指定组件的分配区域
        constraints.weighty=0.3;
        constraints.gridwidth=GridBagConstraints.REMAINDER;    //结束行
        MakePanel(scrollPanel0,this,gbaglayout,constraints);    //调用方法，添加按钮组件
//        constraints.weightx=1;
//        constraints.weighty=0.7;
//        MakePanel(scrollPanel1,this,gbaglayout,constraints);
    }

    public void InitData(){
        GetMaxDate();
        InitAccountCmb();
        dateField.setText(currentData);
        LoadDaliyPNLData();
        loadButton.setText("刷新损益");
        loadButton.setEnabled(true);
    }

    private void  InitUserCmb(){
        for (int i = 0; i < ConfigManager.GetConfigManager().userList.size(); i++){
            userCmb.addItem(ConfigManager.GetConfigManager().userList.get(i));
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
                        LoadDaliyPNLData();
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
        GetAccount();
        accountCmb.addItem("ALL");
        for (int i = 0; i < listAccounts.size();i++){
            accountCmb.addItem(listAccounts.get(i));
        }

        accountCmb.addItemListener(new ItemListener(){
            public void itemStateChanged(ItemEvent event) {
                switch (event.getStateChange()){
                    case ItemEvent.SELECTED:
                        System.out.println("选中" + event.getItem());
                        LoadDaliyPNLData();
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
    private void LoadDaliyPNLData(){
        String date = dateField.getText().toString();
        String account = accountCmb.getSelectedItem().toString();
        System.out.println(date);
        String[] stringArray = {"日期", "账户", "策略", "合约", "当日损益",  "delta",  "昨日delta", "价格", "昨日价格","入场价","资金占用"};
        String query = "";
        if(!account.equalsIgnoreCase("ALL")){
            query   = "select * from ((select trade_date,account,strategy,contract,total_pnl,delta,delta1,pnl_index,pnl_index1,entry_price,capital \n" +
                    "from "+ dbSchema +".pnltable where left(trade_date,10) = '"+ date +"' and account = '"+ account +"')\n" +
                    "union\n" +
                    "(select '' as trade_date,'总计' as account,'' as strategy,'' as contract,sum(total_pnl) as total_pnl,\n" +
                    "'' as delta,'' as delta1,'' as pnl_index,'' as pnl_index1,'' as entry_price,sum(capital) as capital \n" +
                    "from "+ dbSchema +".pnltable where left(trade_date,10) = '" + date + "' and account = '"+ account +"'\n" +
                    "group by trade_date)) as subquery\n" +
                    "order by trade_date,account,strategy,contract\n";
        }else{
            query   = "select * from ((select trade_date,account,strategy,contract,total_pnl,delta,delta1,pnl_index,pnl_index1,entry_price,capital \n" +
                    "from "+ dbSchema +".pnltable where left(trade_date,10) = '"+ date +"') \n" +
                    "union\n" +
                    "(select '' as trade_date,'总计' as account,'' as strategy,'' as contract,sum(total_pnl) as total_pnl,\n" +
                    "'' as delta,'' as delta1,'' as pnl_index,'' as pnl_index1,'' as entry_price,sum(capital) as capital \n" +
                    "from "+ dbSchema +".pnltable where left(trade_date,10) = '" + date + "' \n" +
                    "group by trade_date)) as subquery\n" +
                    "order by trade_date,account,strategy,contract\n";
        }

        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        try{
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            String[] columnNames = new String[columnCount];
            String[] columnTypes = new String[columnCount];

            for (int i = 1; i <= columnCount; i++) {
                columnNames[i-1] = metaData.getColumnName(i);
                columnTypes[i-1] = metaData.getColumnTypeName(i);
            }
            tableModel0.setRowCount(0);
            tableModel0.setColumnIdentifiers(stringArray);

            // Load new data
            while (resultSet.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    if ((columnTypes[i-1]=="DOUBLE"||columnTypes[i-1]=="DECIMAL" )&& resultSet.getObject(i)!=null){
                        row[i - 1] = String.format("%,.0f", resultSet.getObject(i)); //decimalFormat.format(rs.getObject(i));
                    }
                    else if ((columnTypes[i-1] == "DATETIME" )&& resultSet.getObject(i)!=null){
                        Date tmpDate = resultSet.getDate(columnNames[i-1]);
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                        String formattedDate = dateFormat.format(tmpDate);
                        row[i - 1] = formattedDate;
                    }
                    else{
                        row[i - 1] = resultSet.getObject(i);}
                }
                tableModel0.addRow(row);
            }
            //数据显示格式化
            TableFormat(table0, columnCount,true);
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
}
