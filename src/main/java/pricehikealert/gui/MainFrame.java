package pricehikealert.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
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
 * MainFrame - the main window after login: a header, a sidebar and the page area.
 * Sidebar: Record (purchase or sale), Home and Stock for everyone, then the Owner tools.
 * Each sidebar entry is a menu item number from User.ALL_MENU_ITEMS (0 = Home), and the
 * back end decides access with Store.checkMenuAccess: Staff can see the Owner tools but
 * clicking one is refused with PermissionDeniedException.
 */
public class MainFrame extends JFrame implements ActionListener {

    private static final int HOME = 0;
    private static final int RECORD = 1;   // menu items 1 and 2 share the Record page
    private static final int STOCK = 3;
    private static final int ASK_AI = 11;  // the AI lives on the alert cards on Home

    private Store store;
    private ProfitAnalyzer analyzer;
    private ReportGenerator reports;
    private NegotiationAssistant assistant;
    private User user;

    private String[] items = User.getAllMenuItems();
    // Sidebar order: Record, Home, Stock, then Owner items 4-12.
    private int[] navTargets = {RECORD, HOME, STOCK, 4, 5, 6, 7, 8, 9, 10, ASK_AI, 12};
    private JButton[] navButtons = new JButton[navTargets.length];
    private Page[] pages = new Page[items.length + 1];   // index = menu item number, 0 = Home
    private JButton logoutButton = Theme.button("Log out", false);

    // Message language for every AI request (index into NegotiationAssistant.LANGUAGES); 2 = Manglish.
    private int messageLanguage = 2;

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

        // Header: logo on the left, who is logged in and Log out on the right
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.CANVAS);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.HAIRLINE));
        header.add(logo(), BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        right.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        right.add(Theme.label("<html><b>" + user.getUsername() + "</b> · " + user.getRole() + "</html>", Theme.BODY, Theme.SLATE));
        right.add(logoutButton);
        header.add(right, BorderLayout.EAST);
        logoutButton.addActionListener(this);

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.INK);
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        sidebar.setPreferredSize(new Dimension(300, 0));
        int allowed = user.getMenuOptions().length;
        for (int i = 0; i < navTargets.length; i++) {
            int target = navTargets[i];
            if (target == 4) {
                sidebar.add(Box.createVerticalStrut(14));
                JLabel ownerLabel = Theme.label(allowed < 4 ? "  OWNER TOOLS (LOCKED FOR STAFF)" : "  OWNER TOOLS",
                        Theme.SMALL_BOLD, Theme.ON_INK);
                sidebar.add(ownerLabel);
                sidebar.add(Box.createVerticalStrut(6));
            }
            boolean locked = target > allowed;
            String text = navText(target);
            navButtons[i] = Theme.button(text, target == RECORD);
            navButtons[i].setHorizontalAlignment(JButton.LEFT);
            navButtons[i].setMaximumSize(new Dimension(276, 42));
            navButtons[i].setAlignmentX(0);
            if (target == RECORD) {
                navButtons[i].setBackground(Theme.CANVAS);   // white Record button on the navy sidebar
                navButtons[i].setForeground(Theme.INK);
            } else {
                ((RoundButton) navButtons[i]).setEdge(null);
                navButtons[i].setBackground(Theme.INK);
                navButtons[i].setForeground(Color.WHITE);
            }
            if (locked) {
                navButtons[i].setForeground(Theme.STONE);
            }
            navButtons[i].addActionListener(this);
            sidebar.add(navButtons[i]);
            sidebar.add(Box.createVerticalStrut(target == RECORD ? 12 : 2));
        }

        // Pages: Home, Record and Stock for everyone; Owner pages only if allowed
        pageArea.setBackground(Theme.SURFACE);
        addPage(HOME, new DashboardPage(this));
        addPage(RECORD, new RecordPage(this));
        addPage(STOCK, new StockPage(this));
        for (int n = 4; n <= 10 && n <= allowed; n++) {
            addPage(n, createOwnerPage(n));
        }
        if (allowed >= 12) {
            addPage(12, new HistoryPage(this));
        }

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(pageArea, BorderLayout.CENTER);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setLocationRelativeTo(null);
        showPage(HOME);
    }

    /** The logo on a navy block as wide as the sidebar: a red rising arrow, then the name in white. */
    private JPanel logo() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 14));
        p.setBackground(Theme.INK);
        p.setPreferredSize(new Dimension(300, 56));
        p.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        p.add(Theme.label("↗", Theme.HEADING, Theme.RED_ON_INK));
        p.add(Theme.label("PriceHikeAlert", Theme.HEADING, Color.WHITE));
        return p;
    }

    /** Sidebar text for a target: the shared menu text, or Home / Record. */
    private String navText(int target) {
        if (target == HOME) {
            return "Home";
        }
        if (target == RECORD) {
            return "+  Record purchase / sale";
        }
        if (target == 7) {
            return "Target margin & alert threshold";
        }
        return items[target - 1];
    }

    private void addPage(int number, Page page) {
        pages[number] = page;
        pageArea.add(page, "page" + number);
    }

    /** Creates the Owner page for one menu item number (same numbers as the text menu). */
    private Page createOwnerPage(int itemNumber) {
        switch (itemNumber) {
            case 4: return new AddProductPage(this);
            case 5: return new AddSupplierPage(this);
            case 6: return new PricePage(this);
            case 7: return new SettingsPage(this);
            case 8: return new AlertsPage(this);
            case 9: return new ReportPage(this);
            default: return new SimulationPage(this);
        }
    }

    /** Opens a sidebar target after the back end confirms this user may use it. */
    private void openItem(int target) {
        try {
            if (target != HOME) {
                store.checkMenuAccess(user, target);
            }
            if (target == ASK_AI) {
                showPage(HOME);
            } else if (target == 2) {
                showPage(RECORD); // a sale uses the Record page too
            } else {
                showPage(target);
            }
        } catch (PermissionDeniedException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Owner only (PermissionDeniedException)",
                    JOptionPane.WARNING_MESSAGE);
        } catch (InvalidInputException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Please check (InvalidInputException)",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Shows a page with fresh data and highlights its sidebar button. */
    private void showPage(int number) {
        pages[number].refresh();
        cards.show(pageArea, "page" + number);
        for (int i = 0; i < navButtons.length; i++) {
            if (navTargets[i] != RECORD && navTargets[i] <= user.getMenuOptions().length) {
                navButtons[i].setBackground(navTargets[i] == number ? Theme.YELLOW : Theme.INK);
                navButtons[i].setForeground(navTargets[i] == number ? Theme.INK : Color.WHITE);
            }
        }
    }

    /** Opens the Record page as a purchase (true) or a sale (false); used by the Staff home page. */
    public void openRecord(boolean purchase) {
        ((RecordPage) pages[RECORD]).setPurchaseMode(purchase);
        openItem(purchase ? 1 : 2);
    }

    /** Handles the sidebar buttons and Log out. */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == logoutButton) {
            new LoginFrame(store, analyzer, reports, assistant).setVisible(true);
            dispose();
            return;
        }
        for (int i = 0; i < navButtons.length; i++) {
            if (e.getSource() == navButtons[i]) {
                openItem(navTargets[i]);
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

    public int getMessageLanguage() {
        return messageLanguage;
    }

    public void setMessageLanguage(int languageIndex) {
        messageLanguage = languageIndex;
    }
}
