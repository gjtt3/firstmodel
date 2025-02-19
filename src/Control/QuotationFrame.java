package Control;

import utility.MysqlConnection;
import javax.swing.*;
import java.awt.event.*;

public class QuotationFrame extends JFrame  {
    private MMPanel mmpanel;
    private QuotationACCPanel quoAccPanel;
    private QuotationSpreadACCPanel quoSpreadAccPanel;
    private MysqlConnection conn;

    public QuotationFrame() {
        this.conn = new MysqlConnection();
        InitUI();
        InitPanel();
        InitData();
    }

    private void InitUI() {
        setTitle("AstriaQuotation_V1.0.6.0");
        JTabbedPane tabbedPane=new JTabbedPane();
        add(tabbedPane);

        quoAccPanel= new QuotationACCPanel(this, "ALL");
        tabbedPane.addTab("累计期权报价",null,quoAccPanel,"累计期权报价");
        tabbedPane.setMnemonicAt(0,KeyEvent.VK_1);

        mmpanel= new MMPanel(this, "ALL");
        tabbedPane.addTab("价差期权报价",null,mmpanel,"价差期权报价");
        tabbedPane.setMnemonicAt(1,KeyEvent.VK_2);

        quoSpreadAccPanel= new QuotationSpreadACCPanel(this, "ALL");
        tabbedPane.addTab("价差累计期权报价",null,quoSpreadAccPanel,"价差累计期权报价");
        tabbedPane.setMnemonicAt(1,KeyEvent.VK_2);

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
        quoAccPanel.InitUI();
        mmpanel.InitUI();
        quoSpreadAccPanel.InitUI();
    }

    private void InitData(){
        quoAccPanel.SetConn(this.conn);
        quoAccPanel.InitData();

        mmpanel.SetConn(this.conn);
        mmpanel.InitData();

        quoSpreadAccPanel.SetConn(this.conn);
        quoSpreadAccPanel.InitData();
    }
}
