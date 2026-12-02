package pricehikealert.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import pricehikealert.InvalidInputException;
import pricehikealert.NegotiationAssistant;
import pricehikealert.ProfitAnalyzer;
import pricehikealert.ReportGenerator;
import pricehikealert.Store;
import pricehikealert.User;

/**
 * LoginFrame - the first window: the dark "mesh" panel on the left, the login on the right.
 * Two demo buttons fill in the Owner or Staff account; Store.login() still checks the password
 * and the main window opens for that user (Owner or Staff).
 */
public class LoginFrame extends JFrame implements ActionListener {

    private Store store;
    private ProfitAnalyzer analyzer;
    private ReportGenerator reports;
    private NegotiationAssistant assistant;

    private JTextField usernameField = new JTextField(16);
    private JPasswordField passwordField = new JPasswordField(16);
    private JButton loginButton = Theme.button("Log in", true);
    private JButton ownerButton = Theme.button("Try as Owner  →", false);
    private JButton staffButton = Theme.button("Try as Staff  →", false);
    private JLabel message = Theme.label(" ", Theme.SMALL, Theme.ERROR);

    public LoginFrame(Store store, ProfitAnalyzer analyzer, ReportGenerator reports, NegotiationAssistant assistant) {
        super("PriceHikeAlert - Log in");
        this.store = store;
        this.analyzer = analyzer;
        this.reports = reports;
        this.assistant = assistant;

        // Left: brand panel
        MeshPanel hero = new MeshPanel();
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(BorderFactory.createEmptyBorder(36, 34, 36, 34));
        hero.setPreferredSize(new Dimension(380, 520));
        hero.add(Theme.label("PriceHikeAlert", Theme.HEADING, Color.WHITE));
        hero.add(Box.createVerticalStrut(60));
        hero.add(Theme.label("<html><div style='width:230px'>See when supplier price hikes eat your profit.</div></html>",
                new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 30), Color.WHITE));
        hero.add(Box.createVerticalStrut(14));
        hero.add(Theme.label("<html><div style='width:230px'>Java checks every delivery cost against the ones before it. "
                + "AI drafts the message to your supplier.</div></html>", Theme.BODY, new Color(255, 255, 255, 220)));

        // Right: demo buttons and the normal form
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Theme.CANVAS);
        side.setBorder(BorderFactory.createEmptyBorder(36, 34, 30, 34));
        side.add(left(Theme.label("TRY THE DEMO SHOP", Theme.SMALL_BOLD, Theme.SLATE)));
        side.add(Box.createVerticalStrut(10));
        JPanel quick = new JPanel(new GridLayout(2, 1, 0, 10));
        quick.setOpaque(false);
        quick.add(ownerButton);
        quick.add(staffButton);
        side.add(left(quick));
        side.add(Box.createVerticalStrut(22));
        side.add(left(Theme.label("Or log in with a username", Theme.BOLD, Theme.INK)));
        side.add(Box.createVerticalStrut(8));
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.setOpaque(false);
        form.add(Theme.label("Username", Theme.SMALL_BOLD, Theme.SLATE));
        form.add(usernameField);
        form.add(Theme.label("Password", Theme.SMALL_BOLD, Theme.SLATE));
        form.add(passwordField);
        form.add(message);
        form.add(loginButton);
        side.add(left(form));
        side.add(Box.createVerticalStrut(14));
        side.add(left(Theme.label("Demo: owner / owner123  or  staff / staff123", Theme.SMALL, Theme.STONE)));

        loginButton.addActionListener(this);
        passwordField.addActionListener(this); // Enter in the password box also logs in
        ownerButton.addActionListener(this);
        staffButton.addActionListener(this);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Theme.CANVAS);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 0));
        root.add(hero, BorderLayout.WEST);
        root.add(side, BorderLayout.CENTER);
        add(root);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(840, 580);
        setLocationRelativeTo(null);
    }

    private JComponent left(JComponent c) {
        c.setAlignmentX(0);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    /** Runs when Log in / a demo button is clicked or Enter is pressed in the password box. */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == ownerButton) {
            usernameField.setText("owner");
            passwordField.setText("owner123");
        } else if (e.getSource() == staffButton) {
            usernameField.setText("staff");
            passwordField.setText("staff123");
        }
        try {
            User user = store.login(usernameField.getText().trim(), new String(passwordField.getPassword()));
            new MainFrame(store, analyzer, reports, assistant, user).setVisible(true);
            dispose();
        } catch (InvalidInputException ex) {
            message.setText(ex.getMessage());
            passwordField.setText("");
        }
    }
}
