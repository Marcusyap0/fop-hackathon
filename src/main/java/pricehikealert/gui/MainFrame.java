package pricehikealert.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import pricehikealert.InvalidInputException;
import pricehikealert.NegotiationAssistant;
import pricehikealert.PermissionDeniedException;
import pricehikealert.ProfitAnalyzer;
import pricehikealert.ReportGenerator;
import pricehikealert.Store;
import pricehikealert.User;

/**
 * MainFrame - the main window after login: a header, a sidebar with one button per
 * menu item, and the page area. The sidebar comes from user.getMenuOptions(), so Owner
 * and Staff see different menus (polymorphism). Owner-only items are shown locked for
 * Staff; clicking one asks the back end, which throws PermissionDeniedException.
 */
public class MainFrame extends JFrame implements ActionListener {

    private Store store;
    private ProfitAnalyzer analyzer;
    private ReportGenerator reports;
    private NegotiationAssistant assistant;
    private User user;

    private String[] items = User.getAllMenuItems();
    private JButton[] menuButtons = new JButton[items.length];
    private Page[] pages = new Page[items.length];
    private JButton logoutButton = Theme.button("Log out", false);

    private CardLayout cards = new CardLayout();
    private JPanel pageArea = new JPanel(cards);

    public MainFrame(Store store, ProfitAnalyzer analyzer, ReportGenerator reports,
            NegotiationAssistant assistant, User user) {
        super("PriceHikeAlert - " + user);
        this.store = store;
        this.analyzer = analyzer;
        this.reports = reports;
        this.assistant = assistant;
        this.user = user;

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.CANVAS);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.HAIRLINE),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));
        header.add(Theme.label("PriceHikeAlert", Theme.BOLD, Theme.PRIMARY), BorderLayout.WEST);
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.add(Theme.label("Logged in as " + user, Theme.BODY, Theme.SLATE));
        right.add(logoutButton);
        header.add(right, BorderLayout.EAST);
        logoutButton.addActionListener(this);

        // Sidebar: allowed items are normal buttons, the rest are marked "(Owner)"
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.SURFACE);
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        int allowed = user.getMenuOptions().length;
        for (int i = 0; i < items.length; i++) {
            String text = (i < allowed) ? items[i] : items[i] + "  (Owner)";
            menuButtons[i] = Theme.button(text, false);
            menuButtons[i].setHorizontalAlignment(JButton.LEFT);
            menuButtons[i].setMaximumSize(new Dimension(420, 40));
            if (i >= allowed) {
                menuButtons[i].setForeground(Theme.STONE);
            }
            menuButtons[i].addActionListener(this);
            sidebar.add(menuButtons[i]);
        }

        // Pages, only for the items this user may open
        pageArea.setBackground(Theme.CANVAS);
        for (int i = 0; i < allowed; i++) {
            pages[i] = createPage(i + 1);
            pageArea.add(pages[i], "page" + i);
        }

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(pageArea, BorderLayout.CENTER);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 740);
        setLocationRelativeTo(null);
        openItem(3); // start on "View stock", which everyone may see
    }

    /** Creates the page for one menu item number (same numbers as the text menu). */
    private Page createPage(int itemNumber) {
        switch (itemNumber) {
            case 1: return new PurchasePage(this);
            case 2: return new SalePage(this);
            case 3: return new StockPage(this);
            case 4: return new AddProductPage(this);
            case 5: return new AddSupplierPage(this);
            case 6: return new PricePage(this);
            case 7: return new SettingsPage(this);
            case 8: return new AlertsPage(this);
            case 9: return new ReportPage(this);
            case 10: return new SimulationPage(this);
            default: return new AIPage(this);
        }
    }

    /** Opens a menu item after the back end confirms this user may use it. */
    private void openItem(int itemNumber) {
        try {
            store.checkMenuAccess(user, itemNumber);
            int index = itemNumber - 1;
            pages[index].refresh();
            cards.show(pageArea, "page" + index);
            for (int i = 0; i < menuButtons.length; i++) {
                if (i < user.getMenuOptions().length) {
                    menuButtons[i].setBackground(i == index ? Theme.MINT : Theme.SURFACE);
                }
            }
        } catch (PermissionDeniedException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "PermissionDeniedException",
                    JOptionPane.WARNING_MESSAGE);
        } catch (InvalidInputException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "InvalidInputException",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Handles the sidebar buttons and Log out. */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == logoutButton) {
            new LoginFrame(store, analyzer, reports, assistant).setVisible(true);
            dispose();
            return;
        }
        for (int i = 0; i < menuButtons.length; i++) {
            if (e.getSource() == menuButtons[i]) {
                openItem(i + 1);
            }
        }
    }

    // ---------- getters the pages use to reach the back end ----------

    public Store getStore() {
        return store;
    }

    public ProfitAnalyzer getAnalyzer() {
        return analyzer;
    }

    public ReportGenerator getReports() {
        return reports;
    }

    public NegotiationAssistant getAssistant() {
        return assistant;
    }

    public User getUser() {
        return user;
    }
}
