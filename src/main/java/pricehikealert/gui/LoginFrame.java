package pricehikealert.gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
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
 * LoginFrame - the first window. Checks the username and password through Store.login()
 * and opens the main window for that user (Owner or Staff).
 */
public class LoginFrame extends JFrame implements ActionListener {

    private Store store;
    private ProfitAnalyzer analyzer;
    private ReportGenerator reports;
    private NegotiationAssistant assistant;

    private JTextField usernameField = new JTextField(16);
    private JPasswordField passwordField = new JPasswordField(16);
    private JButton loginButton = Theme.button("Log in", true);
    private JLabel message = Theme.label(" ", Theme.SMALL, Theme.ERROR);

    public LoginFrame(Store store, ProfitAnalyzer analyzer, ReportGenerator reports, NegotiationAssistant assistant) {
        super("PriceHikeAlert - Log in");
        this.store = store;
        this.analyzer = analyzer;
        this.reports = reports;
        this.assistant = assistant;

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Theme.CANVAS);
        panel.setBorder(BorderFactory.createEmptyBorder(32, 40, 32, 40));
        panel.add(Theme.label("PriceHikeAlert", Theme.TITLE, Theme.INK));
        panel.add(Theme.label("See which products supplier price hikes are eating into.", Theme.BODY, Theme.SLATE));
        panel.add(Theme.label(" ", Theme.BODY, Theme.SLATE));

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.setOpaque(false);
        form.add(Theme.label("Username", Theme.BOLD, Theme.INK));
        form.add(usernameField);
        form.add(Theme.label("Password", Theme.BOLD, Theme.INK));
        form.add(passwordField);
        form.add(message);
        form.add(loginButton);
        form.setAlignmentX(0);
        panel.add(form);
        panel.add(Theme.label("Demo: owner / owner123  or  staff / staff123", Theme.SMALL, Theme.STONE));

        loginButton.addActionListener(this);
        passwordField.addActionListener(this); // Enter in the password box also logs in

        add(panel, BorderLayout.CENTER);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    /** Runs when Log in is clicked or Enter is pressed in the password box. */
    @Override
    public void actionPerformed(ActionEvent e) {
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
