package Control;
import javax.swing.*;

import utility.ConfigManager;
import utility.ExcelExporter;
import utility.MysqlConnection;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class QuoteRequestForm extends JPanel {

    private JComboBox<String> accountComboBox;
    private JComboBox<String> targetComboBox;
    private JComboBox<String> premiumtypeComboBox;    
    private JComboBox<String> dealtypeComboBox;        
    private JComboBox<String> strikemodeComboBox;        
    private JComboBox<String> contract1ComboBox;
    private JComboBox<String> contract2ComboBox;
    private JComboBox<String> weight1ComboBox;
    private JComboBox<String> weight2ComboBox;
    private JComboBox<String> obsdaysComboBox;
    private JComboBox<String> moneynessComboBox;
    private JComboBox<String> leverageComboBox;
    private JComboBox<String> bidaskvolComboBox;
    private JComboBox<String> bidaskcorrComboBox;
    private JComboBox<String> quotegranComboBox;
    private JComboBox<String> quoteidComboBox;    

    private Connection conn;

    private JSpinner dateOfBirthSpinner;
    private JTextArea addressArea;
    private JButton submitButton;
    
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

    public void QuoteRequestForm() {
        //setTitle("Personal Information Form");
        //setSize(500, 1100);
        //setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        //setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setSize(500,1100);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        List<QuoteItem> quoteList = new ArrayList<>();
        quoteList.add(new QuoteItem("做市账户", new String[]{"MM1","MM2"},"选择报价账户"));
        quoteList.add(new QuoteItem("目标参数", new String[]{"ko_price","premium"},"选择报价参数"));        
        quoteList.add(new QuoteItem("定价类别", new String[]{"float","fixed"},"期权费类别-浮动/固定"));        


        // market maker account
        for (int i =0;i<3;i++){
            String itemName    = quoteList.get(i).getTitle();
            String[] inputinfo = quoteList.get(i).getParameters();
            String hintText    = quoteList.get(i).getHint();
            JLabel hint        = new JLabel(hintText);
            JComboBox<String> inputBox = new JComboBox<>(inputinfo);

            gbc.gridx = 0; gbc.gridy = i;
            mainPanel.add(new JLabel(itemName+":"), gbc);

            gbc.gridx = 1;
            mainPanel.add(inputBox, gbc);

            gbc.gridx = 2;
            gbc.anchor = GridBagConstraints.WEST;
            hint.setFont(new Font("Microsoft YaHei", Font.ITALIC, 11));
            hint.setForeground(Color.GRAY);
            mainPanel.add(hint, gbc);        
        }

        // deal type
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("DealType:"), gbc);
        gbc.gridx = 1;
        String[] dealtype  = {"UKO","DKO"};
        dealtypeComboBox   = new JComboBox<>(dealtype);
        mainPanel.add(dealtypeComboBox, gbc);

        // strike mode
        gbc.gridx = 0; gbc.gridy = 4;
        mainPanel.add(new JLabel("StrikeMode:"), gbc);
        gbc.gridx = 1;
        String[] strikemode  = {"auto"};
        strikemodeComboBox   = new JComboBox<>(strikemode);
        mainPanel.add(strikemodeComboBox, gbc);

        // contract1
        gbc.gridx = 0; gbc.gridy = 5;
        mainPanel.add(new JLabel("Contract1:"), gbc);
        gbc.gridx = 1;
        String[] contract1  = {"EG2601"};
        contract1ComboBox   = new JComboBox<>(contract1);
        mainPanel.add(contract1ComboBox, gbc);

        // contract2
        gbc.gridx = 0; gbc.gridy = 6;
        mainPanel.add(new JLabel("Contract2:"), gbc);
        gbc.gridx = 1;
        String[] contract2  = {"SC2601"};
        contract2ComboBox   = new JComboBox<>(contract2);
        mainPanel.add(contract2ComboBox, gbc);

        // weight1
        gbc.gridx = 0; gbc.gridy = 7;
        mainPanel.add(new JLabel("Weight1:"), gbc);
        gbc.gridx = 1;
        String[] weight1  = {"1"};
        weight1ComboBox   = new JComboBox<>(weight1);
        mainPanel.add(weight1ComboBox, gbc);

        //weight2
        gbc.gridx = 0; gbc.gridy = 8;
        mainPanel.add(new JLabel("Weight2:"), gbc);
        gbc.gridx = 1;
        String[] weight2  = {"-10"};
        weight2ComboBox   = new JComboBox<>(weight2);
        mainPanel.add(weight2ComboBox, gbc);

        //obs day
        gbc.gridx = 0; gbc.gridy = 9;
        mainPanel.add(new JLabel("ObsDay:"), gbc);
        gbc.gridx = 1;
        String[] obsdays  = {"40"};
        obsdaysComboBox   = new JComboBox<>(obsdays);
        mainPanel.add(obsdaysComboBox, gbc);

        //moneyness
        gbc.gridx = 0; gbc.gridy = 10;
        mainPanel.add(new JLabel("Moneyness:"), gbc);
        gbc.gridx = 1;
        String[] moneyness  = {"0.005","0.01","0.015","0.02","0.025"};
        moneynessComboBox   = new JComboBox<>(moneyness);
        mainPanel.add(moneynessComboBox, gbc);

        //leverage
        gbc.gridx = 0; gbc.gridy = 11;
        mainPanel.add(new JLabel("Leverage:"), gbc);
        gbc.gridx = 1;
        String[] leverage  = {"1","1.5","2"};
        leverageComboBox   = new JComboBox<>(leverage);
        mainPanel.add(leverageComboBox, gbc);

        //bid_ask_vol
        gbc.gridx = 0; gbc.gridy = 12;
        mainPanel.add(new JLabel("Bid-Ask-Vol:"), gbc);
        gbc.gridx = 1;
        String[] bavol  = {"0.05","0.08","0.10","0.15"};
        bidaskvolComboBox   = new JComboBox<>(bavol);
        mainPanel.add(bidaskvolComboBox, gbc);

        //bid_ask_corr
        gbc.gridx = 0; gbc.gridy = 13;
        mainPanel.add(new JLabel("Bid-Ask-Corr:"), gbc);
        gbc.gridx = 1;
        String[] bacorr  = {"0.05","0.08","0.10","0.15"};
        bidaskcorrComboBox   = new JComboBox<>(bacorr);
        mainPanel.add(bidaskcorrComboBox, gbc);

        //quote_granularity
        gbc.gridx = 0; gbc.gridy = 14;
        mainPanel.add(new JLabel("QuoteGranularity:"), gbc);
        gbc.gridx = 1;
        String[] quotegran  = {"5","10","20","50"};
        quotegranComboBox   = new JComboBox<>(quotegran);
        mainPanel.add(quotegranComboBox, gbc);

        //quote_granularity
        gbc.gridx = 0; gbc.gridy = 15;
        mainPanel.add(new JLabel("QuoteID:"), gbc);
        gbc.gridx = 1;
        String[] quoteid  = {"acc_quote_123"};
        quoteidComboBox   = new JComboBox<>(quoteid);
        mainPanel.add(quoteidComboBox, gbc);

        // Date of Birth
        gbc.gridx = 0; gbc.gridy = 16;
        mainPanel.add(new JLabel("Date of Birth:"), gbc);
        gbc.gridx = 1;
        SpinnerDateModel model = new SpinnerDateModel();
        dateOfBirthSpinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateOfBirthSpinner, "dd/MM/yyyy");
        dateOfBirthSpinner.setEditor(editor);
        mainPanel.add(dateOfBirthSpinner, gbc);

        // Address
        gbc.gridx = 0; gbc.gridy = 17;
        mainPanel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        addressArea = new JTextArea(5, 20);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(addressArea);
        mainPanel.add(scrollPane, gbc);

        // Submit Button
        gbc.gridx  = 0; gbc.gridy = 18;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        submitButton = new JButton("Submit");
        submitButton.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(submitButton, gbc);


        submitButton.addActionListener(e -> submitForm());

        add(mainPanel);
        setVisible(true);
    }


    private void submitForm() {
        String account      = (String)accountComboBox.getSelectedItem();
        String target       = (String)targetComboBox.getSelectedItem();
        String premiumtype  = (String)premiumtypeComboBox.getSelectedItem();        
        String dealtype     = (String)dealtypeComboBox.getSelectedItem();        
        String strikemode   = (String)strikemodeComboBox.getSelectedItem();                
        String contract1    = (String)contract1ComboBox.getSelectedItem();
        String contract2    = (String)contract2ComboBox.getSelectedItem();
        String weight1      = (String)weight1ComboBox.getSelectedItem();        
        String weight2      = (String)weight2ComboBox.getSelectedItem();      
        String obsday       = (String)obsdaysComboBox.getSelectedItem();
        String moneyness    = (String)moneynessComboBox.getSelectedItem();
        String leverage     = (String)leverageComboBox.getSelectedItem();
        String bidaskvol    = (String)bidaskvolComboBox.getSelectedItem();
        String bidaskcorr   = (String)bidaskcorrComboBox.getSelectedItem();
        String quotegran    = (String)quotegranComboBox.getSelectedItem();
        String quoteid      = (String)quoteidComboBox.getSelectedItem();    
        String ko_mode      = "auto";    
        
        
        Date dob            = (Date) dateOfBirthSpinner.getValue();
        String address = addressArea.getText().trim();

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        String formattedDob = sdf.format(dob);

        if (account.isEmpty() || quoteid.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in account and quote_id!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String Cmd = "INSERT INTO market_maker.setup_spreadaccumulator\n" + //
               "(account,target,premium_type,deal_type,strike_mode,\n" + //
               " contract1,contract2,w1,w2,obs_days,moneyness,\n" + //
               " leverage,bid_ask_vol12,bid_ask_corr,quote_gran,quote_id,ko_mode) \n" + //
               " VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)\n";

        try (PreparedStatement pstmt = this.conn.prepareStatement(Cmd)) {

                    pstmt.setString(1, account);
                    pstmt.setString(2, target);
                    pstmt.setString(3, premiumtype);
                    pstmt.setString(4, dealtype);
                    pstmt.setString(5, strikemode);
                    pstmt.setString(6, contract1);
                    pstmt.setString(7, contract2);
                    pstmt.setString(8, weight1);
                    pstmt.setString(9, weight2);
                    pstmt.setString(10, obsday);
                    pstmt.setString(11, moneyness);
                    pstmt.setString(12, leverage);
                    pstmt.setString(13, bidaskvol);
                    pstmt.setString(14, bidaskcorr);
                    pstmt.setString(15, quotegran);
                    pstmt.setString(16, quoteid);
                    pstmt.setString(17, ko_mode);

                    int rowsAffected = pstmt.executeUpdate();

                    if (rowsAffected > 0) {
                        JOptionPane.showMessageDialog(this,
                            "Data saved successfully to database!\nRows inserted: " + rowsAffected,
                            "Success", JOptionPane.INFORMATION_MESSAGE);

                        // Optional: Clear form
                        //nameField.setText("");
                        //sexComboBox.setSelectedIndex(0);
                        //dateOfBirthSpinner.setValue(new java.util.Date());
                        //addressArea.setText("");
                    }

                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this,
                        "Database Error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }               


        String result = String.format("""
            === Personal Information ===
            Account: %s
            Target: %s
            PremiumType:%s
            DealType:%s
            StrikeMode:%s
            Contract1:%s
            Contract2:%s
            Weight1:%s
            Weight2:%s
            ObsDay: %s
            Moneyness: %s
            Leverage: %s
            Bid_Ask_Vol: %s
            Bid_Ask_Corr: %s
            Granularity: %s
            QuoteID:%s
            Dob,%s,
            Address:%s
            """, account, target,premiumtype,dealtype,strikemode,
                 contract1,contract2,weight1,weight2,obsday,moneyness,
                 leverage,bidaskvol,bidaskcorr,quotegran,quoteid,
                 formattedDob,address);



        JOptionPane.showMessageDialog(this, result, "Submitted Successfully", JOptionPane.INFORMATION_MESSAGE);




    }

    // FIXED MAIN METHOD
    public static void main(String[] args) {
        // Correct way to set native Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Always create Swing components on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new QuoteRequestForm());
    }
}