import javax.swing.*;
import java.awt.event.*;

public class RightClickMenuExample {
    public static void main(String[] args) {
        // Create a JFrame
        JFrame frame = new JFrame("Right-Click Menu Example");
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Create a JTextArea
        JTextArea textArea = new JTextArea("Right-click anywhere in this area to see the context menu.");
        textArea.setComponentPopupMenu(createRightClickMenu());  // Attach the right-click menu to the text area

        // Add the text area to the frame
        frame.add(textArea);

        // Display the frame
        frame.setVisible(true);
    }

    // Method to create a right-click (context) menu
    private static JPopupMenu createRightClickMenu() {
        // Create the popup menu
        JPopupMenu rightClickMenu = new JPopupMenu();

        // Create menu items
        JMenuItem cutItem = new JMenuItem("Cut");
        JMenuItem copyItem = new JMenuItem("Copy");
        JMenuItem pasteItem = new JMenuItem("Paste");

        // Add action listeners to menu items
        cutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.out.println("Cut action triggered");
                // Add cut functionality here
            }
        });

        copyItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.out.println("Copy action triggered");
                // Add copy functionality here
            }
        });

        pasteItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.out.println("Paste action triggered");
                // Add paste functionality here
            }
        });

        // Add menu items to the popup menu
        rightClickMenu.add(cutItem);
        rightClickMenu.add(copyItem);
        rightClickMenu.add(pasteItem);

        return rightClickMenu;
    }
}
