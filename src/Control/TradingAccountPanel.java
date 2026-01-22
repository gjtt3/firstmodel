package Control;

import org.jfree.chart.ChartPanel;
import utility.ConfigManager;
import utility.MysqlConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Vector;


public class TradingAccountPanel extends JPanel {
    private JButton loadButton;
    private String dbSchema;
    private JTextField dateField;

    private JPanel panel_TradingAccount;
    private JTable table0;

    private DefaultTableModel tableModel0;

    private String currentDate;
    private MysqlConnection conn;
    private JFrame parentFrame;
    private String user_role;

    public TradingAccountPanel(JFrame frame, String user_role) {
        parentFrame = frame;
        this.user_role = user_role;
        dbSchema = "ctp_data";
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
        loadButton = new JButton("刷新数据");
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
                ShowTradingAccount();
                loadButton.setText("刷新数据");
                loadButton.setEnabled(true);
            }
        });
        loadButton.setText("Loading....");
        loadButton.setEnabled(false);

        //添加JTable
        tableModel0 = new DefaultTableModel();
        table0 = new JTable(tableModel0);
        JScrollPane scrollPanel0 = new JScrollPane(table0);
        panel_TradingAccount = new JPanel();
        panel_TradingAccount.setBorder(BorderFactory.createEtchedBorder());
        panel_TradingAccount.setLayout(new BoxLayout(panel_TradingAccount, BoxLayout.Y_AXIS));

        constraints.weightx=0.8;    // 指定组件的分配区域
        constraints.weighty=1;
        constraints.gridwidth=2;
        MakePanel(scrollPanel0,this,gbaglayout,constraints);    //调用方法，添加按钮组件
    }

    public void InitData(){
        GetMaxDate();
        dateField.setText(currentDate);
        ShowTradingAccount();
        loadButton.setText("刷新数据");
        loadButton.setEnabled(true);
    }

    //获取PNL表中最大日期
    private void GetMaxDate() {
        String query = "SELECT MAX(TradingDay) as max_date FROM "+ dbSchema +".trading_account";
        System.out.println(query);
        ResultSet resultSet = this.conn.Query(query);
        if (resultSet == null)
            return;
        try{
            if (resultSet.next()) {
                currentDate = resultSet.getString("max_date");}
            System.out.println(currentDate);
        }catch(SQLException | NullPointerException e){
            System.out.println(e.getMessage());
        }
        finally {
            this.conn.ReleaseStatement();
        }
    }

    //加载最新PNL数据
    private void ShowTradingAccount(){
        String date = dateField.getText().toString();
        System.out.println(dbSchema);
        String[] stringArray = {"投资者帐号",
                "入金金额","出金金额","冻结的保证金","冻结的资金","冻结的手续费","当前保证金总额",
                "手续费","平仓盈亏","持仓盈亏","期货结算准备金","可用资金","可取资金","基本准备金","更新时间"};
        tableModel0.setRowCount(0);
        tableModel0.setColumnIdentifiers(stringArray);
        String columns  = "AccountID,Deposit,Withdraw,FrozenMargin,FrozenCash,FrozenCommission,CurrMargin,Commission,CloseProfit,PositionProfit,Balance,Available,WithdrawQuota,Reserve,update_time";

        String query   = "SELECT "+columns+ " FROM "+ dbSchema +".trading_account where TradingDay = '" + date + "'";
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
                    if ((columnTypes[i-1]=="DOUBLE"||columnTypes[i-1]=="DECIMAL" )){
                        row[i - 1] = String.format("%.2f", resultSet.getObject(i)); //decimalFormat.format(rs.getObject(i));
                    }
//                    else if ((columnTypes[i-1]=="DATETIME" )){
//                        Date tmpDate = resultSet.getDate(columnNames[i-1]);
//                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
//                        String formattedDate = dateFormat.format(tmpDate);
//                        row[i - 1] = formattedDate;
//                    }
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
}
