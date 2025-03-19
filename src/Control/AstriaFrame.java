package Control;

import utility.ConfigManager;
import utility.MysqlConnection;
import javax.swing.*;
import java.awt.event.*;

public class AstriaFrame extends JFrame {
    private PnlPanel pnlPanel;
    private SenarioPanel senarioPanel;
    private DaliyPnlPanel daliyPnlPanel;
    private LivePnlPanel livePnlPanel;
    private ReportPanel reportPanel;    
    private AnalysisPanel marketanalysis;    
    private JPanel cashFlowPanel;
    private StrategyPanel strategyanalysis;
    private BookPanel bookPanel;
    private QuotationACCPanel quoAccPanel;
    private QuotationSpreadACCPanel quoSpreadAccPanel;
    private MMPanel mmpanel;
    private QTACCPanel qtaccPanel;
    private QTSACCPanel qtsaccPanel;
    private MysqlConnection conn;
    private String user_role;

    public AstriaFrame(MysqlConnection conn,String user_role) {
        this.conn = conn;
        this.user_role = user_role;
        InitUI();
        InitPanel();
        InitData();
    }

    private void InitUI() {
        setTitle("Astria_V1.0.13.0");
        JTabbedPane tabbedPane=new JTabbedPane();
        add(tabbedPane);
        if(this.user_role.equals(ConfigManager.GetConfigManager().getQtAccRole())){
            qtaccPanel = new QTACCPanel(this, this.user_role);
            tabbedPane.addTab("QT累计期权",null, qtaccPanel,"QT累计期权");
            tabbedPane.setMnemonicAt(0,KeyEvent.VK_1);

            qtsaccPanel= new QTSACCPanel(this, this.user_role);
            tabbedPane.addTab("QT价差累计期权",null, qtsaccPanel,"QT价差累计期权");
            tabbedPane.setMnemonicAt(1,KeyEvent.VK_2);
        }else if(this.user_role.equals(ConfigManager.GetConfigManager().getLMFinanceRole())){
            daliyPnlPanel= new DaliyPnlPanel(this, this.user_role);
            tabbedPane.addTab("损益综合汇报表",null,daliyPnlPanel,"损益综合汇报表");
            tabbedPane.setMnemonicAt(0,KeyEvent.VK_1);
        }else{
            pnlPanel = new PnlPanel(this, this.user_role);
            tabbedPane.addTab("持仓损益风险报告",null, pnlPanel,"持仓损益风险报告");
            tabbedPane.setMnemonicAt(0,KeyEvent.VK_1);

            senarioPanel = new SenarioPanel(this, this.user_role);
            tabbedPane.addTab("持仓损益场景分析",null,senarioPanel,"持仓损益场景分析");
            tabbedPane.setMnemonicAt(1,KeyEvent.VK_2);

            daliyPnlPanel= new DaliyPnlPanel(this, this.user_role);
            tabbedPane.addTab("损益综合汇报表",null,daliyPnlPanel,"损益综合汇报表");
            tabbedPane.setMnemonicAt(2,KeyEvent.VK_3);

            livePnlPanel= new LivePnlPanel(this, this.user_role);
            tabbedPane.addTab("实时头寸损益",null,livePnlPanel,"实时损益汇报表");
            tabbedPane.setMnemonicAt(2,KeyEvent.VK_3);

            reportPanel = new ReportPanel(this, this.user_role);
            tabbedPane.addTab("损益汇总",null,reportPanel,"损益总结表");
            tabbedPane.setMnemonicAt(2,KeyEvent.VK_3);



//        cashFlowPanel= new JPanel(false);
//        tabbedPane.addTab("现金流资产负债表",null,cashFlowPanel,"现金流资产负债表");
//        tabbedPane.setMnemonicAt(3,KeyEvent.VK_4);
//        add(tabbedPane);

            marketanalysis= new AnalysisPanel(this, this.user_role);
            tabbedPane.addTab("品种市场分析",null,marketanalysis,"市场分析");
            tabbedPane.setMnemonicAt(3,KeyEvent.VK_4);

            strategyanalysis= new StrategyPanel(this, this.user_role);
            tabbedPane.addTab("策略分析",null,strategyanalysis,"策略分析");
            tabbedPane.setMnemonicAt(4,KeyEvent.VK_5);

            bookPanel= new BookPanel(this, this.user_role);
            tabbedPane.addTab("交易簿记",null,bookPanel,"交易簿记");
            tabbedPane.setMnemonicAt(5,KeyEvent.VK_6);

            quoAccPanel= new QuotationACCPanel(this, this.user_role);
            tabbedPane.addTab("累计期权报价",null,quoAccPanel,"累计期权报价");
            tabbedPane.setMnemonicAt(6,KeyEvent.VK_7);

            mmpanel= new MMPanel(this, this.user_role);
            tabbedPane.addTab("价差期权报价",null,mmpanel,"价差期权报价");
            tabbedPane.setMnemonicAt(7,KeyEvent.VK_8);

            quoSpreadAccPanel= new QuotationSpreadACCPanel(this, this.user_role);
            tabbedPane.addTab("价差累计期权报价",null,quoSpreadAccPanel,"价差累计期权报价");
            tabbedPane.setMnemonicAt(8,KeyEvent.VK_9);

            qtaccPanel = new QTACCPanel(this, this.user_role);
            tabbedPane.addTab("QT累计期权",null, qtaccPanel,"QT累计期权");
            tabbedPane.setMnemonicAt(9,KeyEvent.VK_ADD);

            qtsaccPanel= new QTSACCPanel(this, this.user_role);
            tabbedPane.addTab("QT价差累计期权",null, qtsaccPanel,"QT价差累计期权");
            tabbedPane.setMnemonicAt(9,KeyEvent.VK_ADD);

        }
        
        //Frame关闭事件             
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                super.windowClosing(e);
                conn.ReleaseConnection();
            }

        });
        setBounds(200,100,1600,1200);    //设置容器大小
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void InitPanel() {
        if(this.user_role.equals(ConfigManager.GetConfigManager().getQtAccRole())){
            qtaccPanel.InitUI();
            qtsaccPanel.InitUI();
        }else if(this.user_role.equals(ConfigManager.GetConfigManager().getLMFinanceRole())){
            daliyPnlPanel.InitUI();
        }else{
            pnlPanel.InitUI();
            senarioPanel.InitUI();
            daliyPnlPanel.InitUI();
            livePnlPanel.InitUI();
            reportPanel.InitUI();            
            marketanalysis.InitUI();
            strategyanalysis.InitUI();
            bookPanel.InitUI();
            quoAccPanel.InitUI();
            mmpanel.InitUI();
            quoSpreadAccPanel.InitUI();
            qtaccPanel.InitUI();
            qtsaccPanel.InitUI();            
        }
    }

    private void InitData(){
        if(this.user_role.equals(ConfigManager.GetConfigManager().getQtAccRole())){
            qtaccPanel.SetConn(this.conn);
            qtaccPanel.InitData();

            qtsaccPanel.SetConn(this.conn);
            qtsaccPanel.InitData();
        }else if(this.user_role.equals(ConfigManager.GetConfigManager().getLMFinanceRole())){
            daliyPnlPanel.SetConn(this.conn);
            daliyPnlPanel.InitData();
        }else{
            pnlPanel.SetConn(this.conn);
            pnlPanel.InitData();

            senarioPanel.SetConn(this.conn);
            senarioPanel.InitData();

            daliyPnlPanel.SetConn(this.conn);
            daliyPnlPanel.InitData();

            livePnlPanel.SetConn(this.conn);
            livePnlPanel.InitData();

            reportPanel.SetConn(this.conn);
            reportPanel.InitData();

            marketanalysis.SetConn(this.conn);
            marketanalysis.InitData();

            strategyanalysis.SetConn(this.conn);
            strategyanalysis.InitData();

            bookPanel.SetConn(this.conn);
            bookPanel.InitData();

            quoAccPanel.SetConn(this.conn);
            quoAccPanel.InitData();

            mmpanel.SetConn(this.conn);
            mmpanel.InitData();

            quoSpreadAccPanel.SetConn(this.conn);
            quoSpreadAccPanel.InitData();

            qtaccPanel.SetConn(this.conn);
            qtaccPanel.InitData();

            qtsaccPanel.SetConn(this.conn);
            qtsaccPanel.InitData();

        }
    }
}