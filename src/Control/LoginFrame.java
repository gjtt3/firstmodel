package Control;

import utility.ConfigManager;
import utility.MysqlConnection;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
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
        mainFrame.setBounds(600, 200, 300, 220);
        mainContainer.setLayout(new BorderLayout());
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        InitUI();
        InitData();
        mainFrame.setVisible(true);
    }

    public void InitUI() {
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new FlowLayout());
        titlePanel.add(new JLabel("Astria系统登录"));
        mainContainer.add(titlePanel, "North");

        JPanel fieldPanel = new JPanel();
        fieldPanel.setLayout(null);

        label_userName = new JLabel("用户名");
        label_userName.setBounds(50, 20, 50, 20);
        fieldPanel.add(label_userName);
        label_pwd = new JLabel("密   码");
        label_pwd.setBounds(50, 60, 50, 20);
        fieldPanel.add(label_pwd);

        txt_username = new JTextField();
        txt_username.setBounds(110, 20, 120, 20);
        txt_password = new JPasswordField();
        txt_password.setBounds(110, 60, 120, 20);
        fieldPanel.add(txt_username);
        fieldPanel.add(txt_password);
        mainContainer.add(fieldPanel, "Center");

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());
        login_btn = new JButton("确定");
        cancel_btn = new JButton("取消");
        buttonPanel.add(login_btn);
        buttonPanel.add(cancel_btn);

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

        txt_username.addKeyListener(new KeyAdapter(){
            public void keyTyped(KeyEvent e){
                if (e.getKeyChar() == KeyEvent.VK_ENTER){
                    Login();
                }
            }
        });

        txt_password.addKeyListener(new KeyAdapter(){
            public void keyTyped(KeyEvent e){
                if (e.getKeyChar() == KeyEvent.VK_ENTER){
                    Login();
                }
            }
        });

        mainContainer.add(buttonPanel, "South");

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
