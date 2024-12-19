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


public class QTACCPanel extends JPanel {
    private GridBagLayout gbaglayout;
    private GridBagConstraints constraints;
    private String dbSchema;
    private JButton loadButton;

    private JTable tableAccTrade;
    private DefaultTableModel tableModelAccTrade;

    private JTable tableAccHeadline;
    private DefaultTableModel tableModelAccHeadline;

    private JTable tableAccDailyReport;
    private DefaultTableModel tableModelAccDailyReport;

    private MysqlConnection conn;
    private JFrame parentFrame;
    private String user_role;
    private String strCurrentDate;

    public QTACCPanel(JFrame frame,String user_role) {
        parentFrame = frame;
        this.user_role = user_role;
        this.dbSchema = ConfigManager.GetConfigManager().getQtAccDB();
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
        loadButton = new JButton("刷新数据");
        JLabel commentlable = new JLabel("表格支持右键导出");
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
                GetCurrentDate();
                LoadQTAccTradeData();
                LoadQTAccHeadlineData();
                LoadQTAccDailyReportData();
                loadButton.setText("刷新数据");
                loadButton.setEnabled(true);
            }
        });
        loadButton.setText("Loading....");
        loadButton.setEnabled(false);

        tableModelAccTrade = new DefaultTableModel();
        tableAccTrade = new JTable(tableModelAccTrade);
        JScrollPane scrollPanel01 = new JScrollPane(tableAccTrade);
        constraints.weighty=1;
        constraints.gridwidth=GridBagConstraints.REMAINDER;    //结束行
        constraints.weightx=0.6;
        MakePanel(scrollPanel01,this,gbaglayout,constraints);

        tableModelAccHeadline = new DefaultTableModel();
        tableAccHeadline = new JTable(tableModelAccHeadline);
        JScrollPane scrollPanel02 = new JScrollPane(tableAccHeadline);
        constraints.weighty=1;
        constraints.gridwidth=GridBagConstraints.REMAINDER;    //结束行
        constraints.weightx=0.6;
        MakePanel(scrollPanel02,this,gbaglayout,constraints);

        tableModelAccDailyReport = new DefaultTableModel();
        tableAccDailyReport = new JTable(tableModelAccDailyReport);
        JScrollPane scrollPanel03 = new JScrollPane(tableAccDailyReport);
        constraints.weighty=1;
        constraints.gridwidth=GridBagConstraints.REMAINDER;    //结束行
        constraints.weightx=0.6;
        MakePanel(scrollPanel03,this,gbaglayout,constraints);
        //右键菜单
        tableAccTrade.setComponentPopupMenu(createRightClickMenuTrade());
        tableAccHeadline.setComponentPopupMenu(createRightClickMenuHeadline());
        tableAccDailyReport.setComponentPopupMenu(createRightClickMenuDailyReport());
    }

    public void InitData(){
        GetCurrentDate();
        LoadQTAccTradeData();
        LoadQTAccHeadlineData();
        LoadQTAccDailyReportData();
        loadButton.setText("刷新数据");
        loadButton.setEnabled(true);
    }

    //获取PNL表中最大日期
    private void GetCurrentDate() {
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        strCurrentDate = currentDate.format(formatter);
    }

    private void LoadQTAccTradeData(){

        String[] stringArray = {"交易ID","交易账号","客户编码","交易策略","赔付类型","赔付金额-每吨收益","交易日期","标的合约","开始日期","结束日期","总观察天数","交易类别","行权价","敲出价","敲入价","区间","数量","杠杆比例","标的价格波动率","保证金","期权状态","了结时间","了结点位","了结盈亏","了结估值"};
        String query ="SELECT trade_id,account,client_id,strategy,premium_type,premium,trade_date,contract,start_date,end_date,obs_days,deal_type,strike,ko_price,init_price,`range`,quantity,leverage,price_vol,margin,status,action_time,action_value,action_premium,action_pv \n" +
                "FROM "+ this.dbSchema +".trade_accumulator where account = '"+ ConfigManager.GetConfigManager().getQtAccAccount() +"' and strategy like '%"+ ConfigManager.GetConfigManager().getQtAccDataStrategy() +"%'  order by trade_date desc";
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

    private void LoadQTAccHeadlineData(){
        String[] stringArray = {"日期","交易编号","合作方","结构","期货合约","入场点位","区间","结构模式","当日收盘价","交易吨数","代持量","每吨收益","当日收益","累计收益","总观察天数","剩余交易日","报告类别","option_value"};
        String query = "SELECT date,h.trade_id,counterparty,structure,h.contract,h.init_price,headline_range,payoff_des,headline_index,daily_volume,settle_volume,unit_premium,daily_premium,total_premium,h.obs_days,days_to_maturity,report_type,option_value \n" +
                "FROM "+ this.dbSchema +".headline as h join "+ this.dbSchema +".trade_accumulator as acc on h.trade_id = acc.trade_id\n" +
                "where acc.account = '" + ConfigManager.GetConfigManager().getQtAccAccount() +"' and acc.strategy like '%"+ ConfigManager.GetConfigManager().getQtAccDataStrategy() +"%'";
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
            TableFormat(tableAccHeadline, columnCount,true);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    private void LoadQTAccDailyReportData(){
        String[] stringArray = {"日期","交易编号","合作方","结构","期货合约","入场点位","区间","结构模式","当日收盘价","交易吨数","代持量","每吨收益","当日收益","累计收益","总观察天数","剩余交易日","报告类别","option_value"};
        String query = "SELECT date,h.trade_id,counterparty,structure,h.contract,h.init_price,headline_range,payoff_des,headline_index,daily_volume,settle_volume,unit_premium,daily_premium,total_premium,h.obs_days,days_to_maturity,report_type,option_value \n" +
                "FROM "+ this.dbSchema +".dailyreport as h join "+ this.dbSchema +".trade_accumulator as acc on h.trade_id = acc.trade_id\n" +
                "where acc.account = '" + ConfigManager.GetConfigManager().getQtAccAccount() +"' and acc.strategy like '%"+ ConfigManager.GetConfigManager().getQtAccDataStrategy() +"%' order by date desc";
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
    private JPopupMenu createRightClickMenuTrade() {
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
                    export.exportTable(tableAccTrade, new File(stringfile));
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });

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
}
