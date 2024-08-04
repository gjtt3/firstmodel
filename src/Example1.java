import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.OutputStream;
import java.io.PrintStream;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class Example1 extends JFrame {
    private JButton loadButton;
    private JTable table;
    //private JTextField queryField;
    private DefaultTableModel tableModel;
    private JTextField stField;   
    private JTextField etField;   

    //private Connection connection;
    public Example1() {

        // Create the frame (window)
        setTitle("Database Table Display");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());


        //JPanel inputPanel = new JPanel(new BorderLayout());
        JPanel inputPanel = new JPanel(new GridLayout(4,2));
        
        stField = new JTextField();
        etField = new JTextField();
        loadButton = new JButton("Load Data");

        inputPanel.add(new JLabel("Start:"));
        inputPanel.add(stField);
        inputPanel.add(new JLabel("End:"));
        inputPanel.add(etField);   
        inputPanel.add(new JLabel());     
        inputPanel.add(loadButton);        


        // Create a table model and a table
        tableModel = new DefaultTableModel();
        table      = new JTable(tableModel);

        add(inputPanel, BorderLayout.SOUTH);
        add(new JScrollPane(table), BorderLayout.CENTER);        

        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //loadData(queryField.getText());
                loadData(stField.getText(),etField.getText());
            }
        });        
        
        // Make the frame visible
        setVisible(true);
    }

    private void loadData(String startTime, String endTime) {
        // Database credentials
        String jdbcUrl  = "jdbc:mysql://114.55.94.104:3306/fsp_uat"; // Replace with your database URL
        String username = "root"; // Replace with your database username
        String password = "Drkj@123456"; // Replace with your database password
        String columns = "date,trade_id,counterparty,structure,contract,init_price,"
                       + "headline_range,payoff_des,headline_index,"
                       + "settle_volume,unit_premium,daily_premium,total_premium,obs_days";
        try (Connection conn = DriverManager.getConnection(jdbcUrl, username, password)) {
            //if (name.isBlank()){
            //    String query   = "SELECT * FROM headline";
            //    Statement stmt = conn.createStatement();
            //    ResultSet rs   = stmt.executeQuery(query);
            //}else{
                //String query   = "SELECT "+columns+ " FROM headline where trade_id like ? ";
                String query   = "SELECT "+columns+ " FROM headline where date >= ? and date<=?";
                PreparedStatement stmt = conn.prepareStatement(query);
                //stmt.setString(1, "%" + name + "%");
                stmt.setString(1, startTime);
                stmt.setString(2, endTime);                
                ResultSet rs   = stmt.executeQuery();
            //}

            //ResultSet rs = stmt.executeQuery(query);
            tableModel.setRowCount(0);

            // Get column names
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            String[] columnNames = new String[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                columnNames[i - 1] = metaData.getColumnName(i);
            }

            // Clear existing data
            tableModel.setRowCount(0);
            tableModel.setColumnIdentifiers(columnNames);

            // Load new data
            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load data from the database", "Error", JOptionPane.ERROR_MESSAGE);
        }
        
    }

    public static void main(String[] args) {
        // Load the MySQL JDBC driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        
        // Create and display the GUI
        SwingUtilities.invokeLater(() -> new Example1());
    }
}
