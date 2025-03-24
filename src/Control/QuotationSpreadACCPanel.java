package Control;

import utility.ExcelExporter;
import utility.MysqlConnection;

import javax.swing.*;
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
import java.util.ArrayList;
import java.util.List;

public class QuotationSpreadACCPanel extends javax.swing.JPanel {
    private JComboBox instrumentCmb_1;
    private JComboBox instrumentCmb_2;
    private JButton loadButton;
    private JTable table0;

    private DefaultTableModel tableModel0;

    private MysqlConnection conn;
    private JFrame parentFrame;
    private String user_role;
    private List<String> listInstruments_1;
    private List<String> listInstruments_2;

    public QuotationSpreadACCPanel(JFrame frame,String user_role) {
        parentFrame = frame;
        this.user_role = user_role;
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
        JLabel instrumentlable_1 = new JLabel("标的合约1:");
        instrumentCmb_1 = new JComboBox();
        instrumentCmb_1.setSize(200,20);

        JLabel instrumentlable_2 = new JLabel("标的合约2:");
        instrumentCmb_2 = new JComboBox();
        instrumentCmb_2.setSize(200,20);

        loadButton = new JButton("刷新报价");
        JLabel commentlable = new JLabel("表格支持右键导出,默认2倍杠杆");
        inputPanel.add(instrumentlable_1);
        inputPanel.add(instrumentCmb_1);
        inputPanel.add(instrumentlable_2);
        inputPanel.add(instrumentCmb_2);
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
                GetQuotation();
                loadButton.setText("刷新报价");
                loadButton.setEnabled(true);
            }
        });

        //添加JTable
        tableModel0 = new DefaultTableModel();
        table0 = new JTable(tableModel0);
        JScrollPane scrollPanel0 = new JScrollPane(table0);
        constraints.weightx=0.8;    // 指定组件的分配区域
        constraints.weighty=1;
        constraints.gridwidth=2;
        MakePanel(scrollPanel0,this,gbaglayout,constraints);    //调用方法，添加按钮组件
        constraints.gridwidth=GridBagConstraints.REMAINDER;    //结束行
        constraints.weightx=0.4;

        //右键菜单
        table0.setComponentPopupMenu(createRightClickMenu());
    }

    public void InitData(){
        loadButton.setText("数据加载中....");
        loadButton.setEnabled(false);
        InitInstrumentCmb1();
        InitInstrumentCmb2();
        GetQuotation();
        loadButton.setText("刷新报价");
        loadButton.setEnabled(true);
    }

    public void InitInstrumentCmb1(){
        instrumentCmb_1.removeAllItems();
        GetInstruments1();
        instrumentCmb_1.addItem("ALL");
        for (int i = 0; i < listInstruments_1.size();i++){
            instrumentCmb_1.addItem(listInstruments_1.get(i));
        }

        instrumentCmb_1.addItemListener(new ItemListener(){
            public void itemStateChanged(ItemEvent event) {
                switch (event.getStateChange()){
                    case ItemEvent.SELECTED:
                        System.out.println("选中" + event.getItem());
                        GetQuotation();
                        break;
                    case ItemEvent.DESELECTED:
                        //System.out.println("取消选中"+event.getItem());
                        break;
                }
            }
        });
    }

    public void InitInstrumentCmb2(){
        instrumentCmb_2.removeAllItems();
        GetInstruments2();
        instrumentCmb_2.addItem("ALL");
        for (int i = 0; i < listInstruments_2.size();i++){
            instrumentCmb_2.addItem(listInstruments_2.get(i));
        }

        instrumentCmb_2.addItemListener(new ItemListener(){
            public void itemStateChanged(ItemEvent event) {
                switch (event.getStateChange()){
                    case ItemEvent.SELECTED:
                        System.out.println("选中" + event.getItem());
                        GetQuotation();
                        break;
                    case ItemEvent.DESELECTED:
                        //System.out.println("取消选中"+event.getItem());
                        break;
                }
            }
        });
    }

    private void GetInstruments1(){
        listInstruments_1 = new ArrayList<>();
        String query   = " SELECT distinct contract1 FROM market_maker.quote_spreadaccumulator;";
        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null)
            return;

        try{
            while (resultSet.next()) {
                listInstruments_1.add(resultSet.getString("contract1"));
            }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    private void GetInstruments2(){
        listInstruments_2 = new ArrayList<>();
        String query   = " SELECT distinct contract2 FROM market_maker.quote_spreadaccumulator;";
        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null)
            return;

        try{
            while (resultSet.next()) {
                listInstruments_2.add(resultSet.getString("contract2"));
            }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            this.conn.ReleaseStatement();
        }
    }

    //加载最新PNL数据
    private void GetQuotation(){
        String instrument_1 = instrumentCmb_1.getSelectedItem().toString();
        String instrument_2 = instrumentCmb_2.getSelectedItem().toString();
        String[] stringArray = {"报价时间","交易类别","标的合约一","标的合约二","标的合约一系数","标的合约二系数", "起始日", "到期日", "行权价价差(到市价距离)","敲出价价差(到市价距离)","报价有效期"};
        tableModel0.setRowCount(0);
        tableModel0.setColumnIdentifiers(stringArray);
        String columns  = "DATE_FORMAT(valtime,'%Y-%m-%d') as valtime, (CASE UPPER(dealtype) WHEN 'UKO' THEN '累购' WHEN 'DKO' THEN '累沽' ELSE '其他' END ) as dealtype, contract1,contract2,w1,w2,DATE_FORMAT(start_date,'%Y-%m-%d') as start_date,\n" +
                "DATE_FORMAT(end_date,'%Y-%m-%d') as end_date,dStrike,dKO,DATE_FORMAT(validtill,'%Y-%m-%d %H:%i:%s') as validtill ";

        String query = "";
        if (instrument_1.equals("ALL") && instrument_2.equals("ALL")){
            query = "SELECT "+columns+ " FROM market_maker.quote_spreadaccumulator ";
        }else if(!instrument_1.equals("ALL") && instrument_2.equals("ALL")){
            query = "SELECT "+columns+ " FROM market_maker.quote_spreadaccumulator where contract1 = '" + instrument_1 + "'";
        }else if(instrument_1.equals("ALL") && !instrument_2.equals("ALL")){
            query = "SELECT "+columns+ " FROM market_maker.quote_spreadaccumulator where contract2 = '" + instrument_2 + "'";
        }else if (!instrument_1.equals("ALL") && !instrument_2.equals("ALL")){
            query = "SELECT "+columns+ " FROM market_maker.quote_spreadaccumulator where contract1 = '" + instrument_1 + "' and  contract2 = '" + instrument_2 + "'";
        }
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
            // Load new data
            while (resultSet.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    if (resultSet.getObject(i) == null )
                        continue;
                    if ((columnTypes[i-1]=="DOUBLE")){
                        row[i - 1] = String.format("%.2f", resultSet.getObject(i));; //decimalFormat.format(rs.getObject(i));
                    }
                    else{
                        row[i - 1] = resultSet.getObject(i).toString();
                    }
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

    //Method to create a right-click (context) menu
    private JPopupMenu createRightClickMenu() {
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
                    export.exportTable(table0, new File(stringfile));
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });

        rightClickMenu.add(ExportItem);
        return rightClickMenu;
    }
}
