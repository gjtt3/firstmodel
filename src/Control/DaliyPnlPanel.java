package Control;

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
    private JButton loadButton;

    private JTextField dateField;

    private JTable table0;
    private JTable table1;
    private JTable table2;
    private JTable table3;
    private JTable table4;
    private JTable table5;

    private DefaultTableModel tableModel0;
    private DefaultTableModel tableModel1;
    private DefaultTableModel tableModel2;
    private DefaultTableModel tableModel3;
    private DefaultTableModel tableModel4;
    private DefaultTableModel tableModel5;

    private String currentData;
    private MysqlConnection conn;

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
        JLabel datelable = new JLabel("日期:");
        dateField = new JTextField(18);
        loadButton = new JButton("刷新损益");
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

        //添加JTable
        tableModel0 = new DefaultTableModel();
        tableModel1 = new DefaultTableModel();
        tableModel2 = new DefaultTableModel();
        tableModel3 = new DefaultTableModel();
        tableModel4 = new DefaultTableModel();
        tableModel5 = new DefaultTableModel();
        table0 = new JTable(tableModel0);
        table1 = new JTable(tableModel1);
        table2 = new JTable(tableModel2);
        table3 = new JTable(tableModel3);
        table4 = new JTable(tableModel4);
        table5 = new JTable(tableModel5);
        JScrollPane scrollPanel0 = new JScrollPane(table0);
        JScrollPane scrollPanel1 = new JScrollPane(table1);
        JScrollPane scrollPanel2 = new JScrollPane(table2);
        JScrollPane scrollPanel3 = new JScrollPane(table3);
        JScrollPane scrollPanel4 = new JScrollPane(table4);
        JScrollPane scrollPanel5 = new JScrollPane(table5);

        constraints.weightx=0.7;    // 指定组件的分配区域
        constraints.weighty=1;
        constraints.gridwidth=1;
        MakePanel(scrollPanel0,this,gbaglayout,constraints);    //调用方法，添加按钮组件
        constraints.gridwidth=GridBagConstraints.REMAINDER;    //结束行
        constraints.weightx=0.3;
        MakePanel(scrollPanel1,this,gbaglayout,constraints);
        constraints.gridwidth=1;    //重新设置gridwidth的值

        MakePanel(scrollPanel2,this,gbaglayout,constraints);
        constraints.gridwidth=GridBagConstraints.REMAINDER;
        MakePanel(scrollPanel3,this,gbaglayout,constraints);
        constraints.gridwidth=1;

        MakePanel(scrollPanel4,this,gbaglayout,constraints);
        constraints.gridwidth=GridBagConstraints.REMAINDER;
        MakePanel(scrollPanel5,this,gbaglayout,constraints);
        constraints.gridwidth=1;

    }

    public void InitData(){
        loadButton.setText("Loading....");
        loadButton.setEnabled(false);
        GetMaxDate();
        dateField.setText(currentData);
        LoadDaliyPNLData();
        loadButton.setText("刷新损益");
        loadButton.setEnabled(true);
    }

    //获取PNL表中最大日期
    private void GetMaxDate() {
        String query   = "SELECT MAX(trade_date) as max_date FROM pnltable";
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

    //加载最新PNL数据
    private void LoadDaliyPNLData(){
        String date = dateField.getText().toString();
        System.out.println(date);
        String[] stringArray = {"日期", "账户", "策略", "合约", "当日损益",  "delta",  "昨日delta", "价格", "昨日价格"};

        String query   = "(select trade_date,account,strategy,contract,total_pnl,delta,delta1,pnl_index,pnl_index1 \n" +
                "from pnltable where left(trade_date,10) = '"+ date +"'\n" +
                "order by trade_date,account,strategy,contract)\n" +
                "union\n" +
                "(select '' as trade_date,'总计' as account,'' as strategy,'' as contract,sum(total_pnl) as total_pnl,\n" +
                "'' as delta,'' as delta1,'' as pnl_index,'' as pnl_index1 \n" +
                "from pnltable where left(trade_date,10) = '" + date + "'\n" +
                "group by trade_date)\n";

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
                    else if ((columnTypes[i-1]=="DATETIME" )&& resultSet.getObject(i)!=null){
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
