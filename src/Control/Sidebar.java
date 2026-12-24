package Control;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Side navigation generated from a menu bar, so each role sees exactly the entries its menus hold.
 * Clicking a button runs the matching menu item's action.
 */
public class Sidebar extends JPanel {
    private final List<JToggleButton> buttons = new ArrayList<>();

    public Sidebar(JMenuBar menuBar) {
        super(new BorderLayout());
        setBackground(Theme.NAVY);

        JLabel brand = new JLabel("Astria");
        brand.setFont(Theme.font(Font.BOLD, 26f));
        brand.setForeground(Color.WHITE);
        brand.setBorder(BorderFactory.createEmptyBorder(20, 22, 8, 22));
        add(brand, BorderLayout.NORTH);

        JPanel list = new JPanel(new GridBagLayout());
        list.setBackground(Theme.NAVY);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;

        ButtonGroup group = new ButtonGroup();
        for (int m = 0; m < menuBar.getMenuCount(); m++) {
            JMenu menu = menuBar.getMenu(m);
            JLabel header = new JLabel(menu.getText());
            header.setFont(Theme.font(Font.BOLD, 11f));
            header.setForeground(Theme.SIDE_MUTED);
            c.insets = new Insets(16, 22, 4, 12);
            list.add(header, c);

            c.insets = new Insets(1, 10, 1, 10);
            for (int i = 0; i < menu.getItemCount(); i++) {
                JMenuItem item = menu.getItem(i);
                if (item == null) continue;    // separator
                JToggleButton button = createButton(item);
                group.add(button);
                buttons.add(button);
                list.add(button, c);
            }
        }
        // push the entries to the top
        c.weighty = 1;
        list.add(Box.createGlue(), c);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        setPreferredSize(new Dimension(230, 0));
    }

    private JToggleButton createButton(JMenuItem item) {
        JToggleButton button = new JToggleButton(item.getText());
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(Theme.SIDE_TEXT);
        button.setBackground(Theme.NAVY);
        button.setFocusPainted(false);
        button.putClientProperty("JButton.buttonType", "toolBarButton");
        button.putClientProperty("FlatLaf.style",
                "toolbar.hoverBackground: #1D3A6E; toolbar.selectedBackground: #2F6BFF;"
              + "toolbar.pressedBackground: #2F6BFF; selectedForeground: #FFFFFF;"
              + "margin: 7,12,7,12");
        button.addActionListener(e -> item.doClick(0));
        return button;
    }

    public void selectFirst() {
        if (!buttons.isEmpty()) buttons.get(0).doClick(0);
    }
}
