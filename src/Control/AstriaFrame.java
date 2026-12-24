package Control;

import utility.ConfigManager;
import utility.MysqlConnection;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AstriaFrame extends JFrame {
    private CardLayout cardLayout=new CardLayout();
    private JMenuBar menuBar;
    private JPanel mainPanel = null;
    private PnlPanel pnlPanel;
    private SenarioPanel senarioPanel;
    private DaliyPnlPanel daliyPnlPanel;
    private DaliyPnlPanel2 daliyPnlPanel2;
    private LivePnlPanel livePnlPanel;
    private OptionAnalysisPanel optionAnalysisPanel;
    private ReportPanel reportPanel;    
    private AnalysisPanel marketanalysis;    
    private JPanel cashFlowPanel;
    private StrategyPanel strategyanalysis;
    private BookPanel bookPanel;
    private QuotationACCPanel quoAccPanel;
    private QuotationSpreadACCPanel quoSpreadAccPanel;
    private QuoteRequestForm quoteRequest;
    private QuoteRequestForm_ACC quoteRequest_acc;    
    private PhysicalControl physicalcontrol;
    private PhysicalTradePanel physicaltradepanel;
    private PhysicalInventoryPanel physicalinventorypanel;
    private MMPanel mmpanel;
    private QTACCPanel qtaccPanel;
    private QTSACCPanel qtsaccPanel;
    private ClientProxyPanel clientproxyPanel;    
    private AccountSummaryPanel accountsummaryPanel;
    private MysqlConnection conn;
    private String user_role;

    private String version = "Astria_V1.0.18.0";
    public AstriaFrame(MysqlConnection conn,String user_role) {
        this.conn = conn;
        this.user_role = user_role;
        InitMenuUI();
    }

    private void InitMenuUI(){
        setTitle(version);
        InitUserPanel();
        InitUserMenu();
        //Frame关闭事件
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                super.windowClosing(e);
                conn.ReleaseConnection();
            }

        });
        InitShell();
        setSize(1600,1000);    //设置容器大小
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // Side navigation and page header replace the visible menu bar
    private void InitShell(){
        JLabel pageTitle = new JLabel();
        pageTitle.setFont(Theme.font(Font.BOLD, 20f));
        addPropertyChangeListener("title", e ->
                pageTitle.setText(getTitle().substring(version.length()).trim()));

        JLabel roleLabel = new JLabel(user_role + "  |  " + version);
        roleLabel.setForeground(Theme.MUTED);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)));
        header.add(pageTitle, BorderLayout.WEST);
        header.add(roleLabel, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout());
        content.add(header, BorderLayout.NORTH);
        content.add(mainPanel, BorderLayout.CENTER);

        Sidebar sidebar = new Sidebar(menuBar);
        setJMenuBar(null);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        sidebar.selectFirst();
    }

    private void InitUserPanel(){
        mainPanel = new JPanel();
        mainPanel.setLayout(cardLayout);
        add(mainPanel);
    }

    private void InitUserMenu(){
        menuBar = new JMenuBar();
        setJMenuBar(menuBar);
        JMenu profitMenu = new JMenu("持仓损益");
        JMenu analysisMenu = new JMenu("市场分析");
        JMenu bookMenu = new JMenu("交易簿记");
        JMenu marketMenu = new JMenu("期权报价");
        JMenu qtMenu = new JMenu("QT期权报告");
        JMenu quoteMenu = new JMenu("定价设置");
        JMenu physicalMenu = new JMenu("现货交易");        

        JMenuItem PosReportMenuItem = new JMenuItem("持仓损益风险报告");
        PosReportMenuItem.setMnemonic(KeyEvent.VK_N);
        PosReportMenuItem.setActionCommand("PosReport");
        PosReportMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + PosReportMenuItem.getText());
                cardLayout.show(mainPanel, "P1");
            }
        });

        JMenuItem PosAnalysisMenuItem = new JMenuItem("持仓损益场景分析");
        PosAnalysisMenuItem.setActionCommand("PosAnalysis");
        PosAnalysisMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + PosAnalysisMenuItem.getText());
                cardLayout.show(mainPanel, "P2");
            }
        });

        JMenuItem TotalReportMenuItem = new JMenuItem("损益综合汇报表");
        TotalReportMenuItem.setActionCommand("TotalReport");
        TotalReportMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + TotalReportMenuItem.getText());
                cardLayout.show(mainPanel, "P3");
            }
        });

        JMenuItem TotalReportMenuItem2 = new JMenuItem("损益综合汇报表(New)");
        TotalReportMenuItem2.setActionCommand("TotalReport");
        TotalReportMenuItem2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + TotalReportMenuItem2.getText());
                cardLayout.show(mainPanel, "P3_2");
            }
        });

        JMenuItem LiveReportMenuItem = new JMenuItem("实时头寸损益");
        LiveReportMenuItem.setActionCommand("LiveReport");
        LiveReportMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + LiveReportMenuItem.getText());
                cardLayout.show(mainPanel, "P4");
            }
        });

        JMenuItem ReportMenuItem = new JMenuItem("损益总结表");
        ReportMenuItem.setActionCommand("Report");
        ReportMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + ReportMenuItem.getText());
                cardLayout.show(mainPanel, "P5");
            }
        });

        JMenuItem ProductAnalysisMenuItem = new JMenuItem("品种市场分析");
        ProductAnalysisMenuItem.setMnemonic(KeyEvent.VK_N);
        ProductAnalysisMenuItem.setActionCommand("ProductAnalysis");
        ProductAnalysisMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + ProductAnalysisMenuItem.getText());
                cardLayout.show(mainPanel, "P6");
            }
        });

        JMenuItem StrateyAnalysisMenuItem = new JMenuItem("策略分析");
        StrateyAnalysisMenuItem.setActionCommand("StrateyAnalysis");
        StrateyAnalysisMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + StrateyAnalysisMenuItem.getText());
                cardLayout.show(mainPanel, "P7");
            }
        });

        JMenuItem BookingMenuItem = new JMenuItem("交易簿记");
        BookingMenuItem.setMnemonic(KeyEvent.VK_N);
        BookingMenuItem.setActionCommand("Booking");
        BookingMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + BookingMenuItem.getText());
                cardLayout.show(mainPanel, "P8");
            }
        });

        JMenuItem AccQuoteMenuItem = new JMenuItem("累计期权报价");
        AccQuoteMenuItem.setMnemonic(KeyEvent.VK_N);
        AccQuoteMenuItem.setActionCommand("AccQuote");
        AccQuoteMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + AccQuoteMenuItem.getText());
                cardLayout.show(mainPanel, "P9");
            }
        });

        JMenuItem SpreadQuoteMenuItem = new JMenuItem("价差期权报价");
        SpreadQuoteMenuItem.setActionCommand("SpreadQuote");
        SpreadQuoteMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + SpreadQuoteMenuItem.getText());
                cardLayout.show(mainPanel, "P10");
            }
        });

        JMenuItem SpreadAccQuoteMenuItem = new JMenuItem("价差累计期权报价");
        SpreadAccQuoteMenuItem.setActionCommand("SpreadAccQuote");
        SpreadAccQuoteMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + SpreadAccQuoteMenuItem.getText());
                cardLayout.show(mainPanel, "P11");
            }
        });

        JMenuItem QTAccMenuItem = new JMenuItem("QT累计期权");
        QTAccMenuItem.setMnemonic(KeyEvent.VK_N);
        QTAccMenuItem.setActionCommand("QTAcc");
        QTAccMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + QTAccMenuItem.getText());
                cardLayout.show(mainPanel, "P12");
            }
        });

        JMenuItem QTSpreadAccMenuItem = new JMenuItem("QT价差累计期权");
        QTSpreadAccMenuItem.setActionCommand("QTSpreadAcc");
        QTSpreadAccMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + QTSpreadAccMenuItem.getText());
                cardLayout.show(mainPanel, "P13");
            }
        });

        JMenuItem OptionAnalysisMenuItem = new JMenuItem("期权分析");
        OptionAnalysisMenuItem.setActionCommand("RiskAnalysis");
        OptionAnalysisMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + OptionAnalysisMenuItem.getText());
                cardLayout.show(mainPanel, "P14");
            }
        });

        JMenuItem ClientProxyMenuItem = new JMenuItem("期权代持汇总");
        ClientProxyMenuItem.setActionCommand("QTSpreadAcc");
        ClientProxyMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + ClientProxyMenuItem.getText());
                cardLayout.show(mainPanel, "P15");
            }
        });

        JMenuItem AccountSummaryMenuItem = new JMenuItem("账户权益汇总");
        AccountSummaryMenuItem.setActionCommand("AccountSummary");
        AccountSummaryMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + AccountSummaryMenuItem.getText());
                cardLayout.show(mainPanel, "P16");
            }
        });

        JMenuItem QuoteRequestSACC = new JMenuItem("价差累积期权定价设置");
        QuoteRequestSACC.setActionCommand("quoteRequestSACC");
        QuoteRequestSACC.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + QuoteRequestSACC.getText());
                cardLayout.show(mainPanel, "P17");
            }
        });

        JMenuItem QuoteRequestACC = new JMenuItem("单边累积期权定价设置");
        QuoteRequestACC.setActionCommand("quoteRequestACC");
        QuoteRequestACC.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + QuoteRequestACC.getText());
                cardLayout.show(mainPanel, "P18");
            }
        });

        JMenuItem PhysicalControl1 = new JMenuItem("现货业务");
        PhysicalControl1.setActionCommand("physicalcontrol");
        PhysicalControl1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + PhysicalControl1.getText());
                cardLayout.show(mainPanel, "P19");
            }
        });

        JMenuItem PhysicalControl2 = new JMenuItem("现货交易");
        PhysicalControl2.setActionCommand("PhysicalControl2");
        PhysicalControl2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + PhysicalControl2.getText());
                cardLayout.show(mainPanel, "P20");
            }
        });

        JMenuItem PhysicalControl3 = new JMenuItem("库存管理");
        PhysicalControl3.setActionCommand("PhysicalControl3");
        PhysicalControl3.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle(version + "    " + PhysicalControl3.getText());
                cardLayout.show(mainPanel, "P21");
            }
        });



        if(this.user_role.equals(ConfigManager.GetConfigManager().getQtAccRole())){
            qtaccPanel = new QTACCPanel(this, this.user_role);
            qtaccPanel.InitUI();
            qtaccPanel.SetConn(conn);
            qtaccPanel.InitData();

            qtsaccPanel= new QTSACCPanel(this, this.user_role);
            qtsaccPanel.InitUI();
            qtsaccPanel.SetConn(conn);
            qtsaccPanel.InitData();

            clientproxyPanel = new ClientProxyPanel(this, this.user_role);
            clientproxyPanel.InitUI();
            clientproxyPanel.SetConn(conn);
            clientproxyPanel.InitData();

            mainPanel.add(qtaccPanel,"P12");
            mainPanel.add(qtsaccPanel,"P13");
            mainPanel.add(clientproxyPanel,"P15");

            menuBar.add(qtMenu);
            qtMenu.add(QTAccMenuItem);
            qtMenu.add(QTSpreadAccMenuItem);
            qtMenu.add(ClientProxyMenuItem);


        }else if(this.user_role.equals(ConfigManager.GetConfigManager().getLMFinanceRole())){
            daliyPnlPanel= new DaliyPnlPanel(this, this.user_role);
            daliyPnlPanel.InitUI();
            daliyPnlPanel.SetConn(conn);
            daliyPnlPanel.InitData();

            mainPanel.add(daliyPnlPanel,"P3");

            menuBar.add(profitMenu);
            profitMenu.add(TotalReportMenuItem);
        }else{
            pnlPanel = new PnlPanel(this, this.user_role);
            pnlPanel.InitUI();
            pnlPanel.SetConn(conn);
            pnlPanel.InitData();

            senarioPanel = new SenarioPanel( this, this.user_role);
            senarioPanel.InitUI();
            senarioPanel.SetConn(conn);
            senarioPanel.InitData();

            daliyPnlPanel= new DaliyPnlPanel(this, this.user_role);
            daliyPnlPanel.InitUI();
            daliyPnlPanel.SetConn(conn);
            daliyPnlPanel.InitData();

            daliyPnlPanel2= new DaliyPnlPanel2(this, this.user_role);
            daliyPnlPanel2.InitUI();
            daliyPnlPanel2.SetConn(conn);
            daliyPnlPanel2.InitData();


            livePnlPanel= new LivePnlPanel(this, this.user_role);
            livePnlPanel.InitUI();
            livePnlPanel.SetConn(conn);
            livePnlPanel.InitData();


            reportPanel = new ReportPanel(this, this.user_role);
            reportPanel.InitUI();
            reportPanel.SetConn(conn);
            reportPanel.InitData();

            marketanalysis= new AnalysisPanel(this, this.user_role);
            marketanalysis.InitUI();
            marketanalysis.SetConn(conn);
            marketanalysis.InitData();

            strategyanalysis= new StrategyPanel(this, this.user_role);
            strategyanalysis.InitUI();
            strategyanalysis.SetConn(conn);
            strategyanalysis.InitData();

            bookPanel= new BookPanel(this, this.user_role);
            bookPanel.InitUI();
            bookPanel.SetConn(conn);
            bookPanel.InitData();

            quoAccPanel= new QuotationACCPanel(this, this.user_role);
            quoAccPanel.InitUI();
            quoAccPanel.SetConn(conn);
            quoAccPanel.InitData();

            mmpanel= new MMPanel(this, this.user_role);
            mmpanel.InitUI();
            mmpanel.SetConn(conn);
            mmpanel.InitData();

            quoSpreadAccPanel= new QuotationSpreadACCPanel(this, this.user_role);
            quoSpreadAccPanel.InitUI();
            quoSpreadAccPanel.SetConn(conn);
            quoSpreadAccPanel.InitData();

            qtaccPanel = new QTACCPanel(this, this.user_role);
            qtaccPanel.InitUI();
            qtaccPanel.SetConn(conn);
            qtaccPanel.InitData();

            qtsaccPanel= new QTSACCPanel(this, this.user_role);
            qtsaccPanel.InitUI();
            qtsaccPanel.SetConn(conn);
            qtsaccPanel.InitData();

            optionAnalysisPanel= new OptionAnalysisPanel(this, this.user_role);
            optionAnalysisPanel.InitUI();
            optionAnalysisPanel.SetConn(conn);
            optionAnalysisPanel.InitData();

            clientproxyPanel = new ClientProxyPanel(this, this.user_role);
            clientproxyPanel.InitUI();
            clientproxyPanel.SetConn(conn);
            clientproxyPanel.InitData();

            clientproxyPanel = new ClientProxyPanel(this, this.user_role);
            clientproxyPanel.InitUI();
            clientproxyPanel.SetConn(conn);
            clientproxyPanel.InitData();

            accountsummaryPanel = new AccountSummaryPanel(this, this.user_role);
            accountsummaryPanel.InitUI();
            accountsummaryPanel.SetConn(conn);
            accountsummaryPanel.InitData();

            quoteRequest = new QuoteRequestForm();
            quoteRequest.SetConn(conn);
            quoteRequest.QuoteRequestForm();
            
            quoteRequest_acc = new QuoteRequestForm_ACC();
            quoteRequest_acc.SetConn(conn);
            quoteRequest_acc.QuoteRequestForm_ACC();

            physicalcontrol = new PhysicalControl(this,this.user_role);
            physicalcontrol.SetConn(conn);
            physicalcontrol.PhysicalControl_Init();
            physicalcontrol.InitData();

            physicaltradepanel = new PhysicalTradePanel(this, this.user_role);
            physicaltradepanel.InitUI();
            physicaltradepanel.SetConn(conn);
            physicaltradepanel.InitData();

            physicalinventorypanel = new PhysicalInventoryPanel(this, this.user_role);
            physicalinventorypanel.InitUI();
            physicalinventorypanel.SetConn(conn);
            physicalinventorypanel.InitData();            

            mainPanel.add(pnlPanel,"P1");
            mainPanel.add(senarioPanel,"P2");
            mainPanel.add(daliyPnlPanel,"P3");
            mainPanel.add(daliyPnlPanel2,"P3_2");
            mainPanel.add(livePnlPanel,"P4");
            mainPanel.add(reportPanel,"P5");
            mainPanel.add(marketanalysis,"P6");
            mainPanel.add(strategyanalysis,"P7");
            mainPanel.add(bookPanel,"P8");
            mainPanel.add(quoAccPanel,"P9");
            mainPanel.add(mmpanel,"P10");
            mainPanel.add(quoSpreadAccPanel,"P11");
            mainPanel.add(qtaccPanel,"P12");
            mainPanel.add(qtsaccPanel,"P13");
            mainPanel.add(optionAnalysisPanel,"P14");
            mainPanel.add(clientproxyPanel,"P15");            
            mainPanel.add(accountsummaryPanel,"P16");            
            mainPanel.add(quoteRequest,"P17");
            mainPanel.add(quoteRequest_acc,"P18");
            mainPanel.add(physicalcontrol,"P19");     
            mainPanel.add(physicaltradepanel,"P20");  
            mainPanel.add(physicalinventorypanel,"P21");            

            menuBar.add(profitMenu);
            menuBar.add(analysisMenu);
            menuBar.add(bookMenu);
            menuBar.add(marketMenu);
            menuBar.add(qtMenu);
            menuBar.add(quoteMenu);
            menuBar.add(physicalMenu);            

            profitMenu.add(PosReportMenuItem);
            profitMenu.add(PosAnalysisMenuItem);
            profitMenu.add(TotalReportMenuItem);
            profitMenu.add(TotalReportMenuItem2);
            profitMenu.add(LiveReportMenuItem);
            profitMenu.add(ReportMenuItem);

            analysisMenu.add(ProductAnalysisMenuItem);
            analysisMenu.add(StrateyAnalysisMenuItem);

            bookMenu.add(BookingMenuItem);

            marketMenu.add(AccQuoteMenuItem);
            marketMenu.add(SpreadQuoteMenuItem);
            marketMenu.add(SpreadAccQuoteMenuItem);

            qtMenu.add(QTAccMenuItem);
            qtMenu.add(QTSpreadAccMenuItem);
            qtMenu.add(OptionAnalysisMenuItem);
            qtMenu.add(ClientProxyMenuItem);
            qtMenu.add(AccountSummaryMenuItem);  
            quoteMenu.add(QuoteRequestSACC);
            quoteMenu.add(QuoteRequestACC);            

            physicalMenu.add(PhysicalControl1);
            physicalMenu.add(PhysicalControl2);
            physicalMenu.add(PhysicalControl3);
        }
    }
}