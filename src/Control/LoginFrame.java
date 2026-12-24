package Control;

import utility.ConfigManager;
import utility.MysqlConnection;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private JFrame mainFrame;
    private Container mainContainer;
    private JLabel label_userName;
    private JTextField txt_username;
    private JLabel label_pwd;
    private JPasswordField txt_password;
    private JButton login_btn;
    private JButton cancel_btn;
    private MysqlConnection conn;

    public LoginFrame() {
        mainFrame = new JFrame("登录");
        mainContainer = mainFrame.getContentPane();
        mainContainer.setLayout(new GridLayout(1, 2));
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        InitUI();
        InitData();
        mainFrame.setSize(820, 500);
        mainFrame.setResizable(false);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }

    public void InitUI() {
        label_userName = new JLabel("用户名");
        label_pwd = new JLabel("密码");

        txt_username = new JTextField();
        txt_username.putClientProperty("JTextField.placeholderText", "请输入用户名");
        txt_password = new JPasswordField();
        txt_password.putClientProperty("JTextField.placeholderText", "请输入密码");
        txt_password.putClientProperty("FlatLaf.style", "showRevealButton: true");

        login_btn = new JButton("登 录");
        login_btn.setBackground(Theme.ACCENT);
        login_btn.setForeground(Color.WHITE);
        login_btn.setFont(Theme.font(Font.BOLD, 15f));
        cancel_btn = new JButton("取消");
        cancel_btn.putClientProperty("JButton.buttonType", "borderless");
        cancel_btn.setForeground(Theme.MUTED);

        mainContainer.add(createBrandPanel());
        mainContainer.add(createFormPanel());
        // Enter in either field triggers the login button
        mainFrame.getRootPane().setDefaultButton(login_btn);

        login_btn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent event){
                Login();
            }
        });

        cancel_btn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent event){
                mainFrame.dispose();
            }
        });

        File file = new File(ConfigManager.GetConfigManager().str_userConfig);
        String str_userName = "";
        String str_password = "";
        if(file.exists()){
            try (BufferedReader br = new BufferedReader(new FileReader(ConfigManager.GetConfigManager().str_userConfig))) {
                String line;
                int count = 0;
                while ((line = br.readLine()) != null) {
                    System.out.println(line);
                    if (count == 0) {
                        str_userName = line;
                    }else if (count == 1) {
                        str_password = line;
                    }
                    count++;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        txt_username.setText(str_userName);
        txt_password.setText(str_password);
    }

    private JPanel createBrandPanel(){
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, Theme.NAVY, getWidth(), getHeight(), Theme.NAVY_LIGHT));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillOval(-120, getHeight() - 190, 340, 340);
                g2.fillOval(getWidth() - 150, -90, 240, 240);
                g2.dispose();
            }
        };
        JLabel name = new JLabel("Astria");
        name.setFont(Theme.font(Font.BOLD, 46f));
        name.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("大宗商品交易风险管理系统");
        subtitle.setFont(Theme.font(Font.PLAIN, 16f));
        subtitle.setForeground(Theme.SIDE_TEXT);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        panel.add(name, c);
        c.insets = new Insets(8, 0, 0, 0);
        panel.add(subtitle, c);
        return panel;
    }

    private JPanel createFormPanel(){
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 56, 0, 56));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("欢迎登录");
        title.setFont(Theme.font(Font.BOLD, 26f));
        c.insets = new Insets(0, 0, 28, 0);
        panel.add(title, c);

        c.insets = new Insets(0, 0, 6, 0);
        panel.add(label_userName, c);
        c.insets = new Insets(0, 0, 16, 0);
        c.ipady = 14;
        panel.add(txt_username, c);

        c.insets = new Insets(0, 0, 6, 0);
        c.ipady = 0;
        panel.add(label_pwd, c);
        c.insets = new Insets(0, 0, 28, 0);
        c.ipady = 14;
        panel.add(txt_password, c);

        c.insets = new Insets(0, 0, 8, 0);
        panel.add(login_btn, c);
        c.ipady = 0;
        panel.add(cancel_btn, c);
        return panel;
    }

    private void InitData(){
        this.conn = new MysqlConnection();
    }

    private void Login(){
        login_btn.setEnabled(false);
        String username = txt_username.getText();
        String password = String.valueOf(txt_password.getPassword());
        String query = "SELECT user_role FROM fsp_uat.astria_users where user_name = '"+ username +"' and user_pwd = '"+ password +"'";
        System.out.println(query);
        ResultSet resultSet = conn.Query(query);
        if (resultSet == null){
            JOptionPane.showConfirmDialog(null, "用户名、密码错误！", "警示框", JOptionPane.DEFAULT_OPTION);
            login_btn.setEnabled(true);
            return;
        }
        String user_role = "";
        try{
            while (resultSet.next()) {
                user_role = resultSet.getString("user_role");
            }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            conn.ReleaseStatement();
        }
        if(!user_role.isEmpty() || user_role == null){
            AstriaFrame astria = new AstriaFrame(conn,user_role);
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(ConfigManager.GetConfigManager().str_userConfig))) {
                bw.write(username);
                bw.newLine();
                bw.write(password);
            }catch (IOException e) {
                throw new RuntimeException(e);
            }
            mainFrame.dispose();
        }else{
            JOptionPane.showConfirmDialog(null, "用户名、密码错误！", "警示框", JOptionPane.DEFAULT_OPTION);
            login_btn.setEnabled(true);
        }
    }
}
