import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.security.SecureRandom;

public class PasswordGeneratorGUI extends JFrame {

    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()-_=+[]{}|;:,.<>?";

    private final SecureRandom random = new SecureRandom();
    private final JTextField outputField = new JTextField();
    private final JSpinner lengthSpinner = new JSpinner(new SpinnerNumberModel(16, 6, 64, 1));
    private final JCheckBox upperCheck = new JCheckBox("Büyük Harfler (A-Z)", true);
    private final JCheckBox lowerCheck = new JCheckBox("Küçük Harfler (a-z)", true);
    private final JCheckBox digitsCheck = new JCheckBox("Rakamlar (0-9)", true);
    private final JCheckBox symbolsCheck = new JCheckBox("Semboller (!@#$...)", true);
    private final JLabel strengthLabel = new JLabel("Güvenlik: -");

    public PasswordGeneratorGUI() {
        super("Güçlü Şifre Üretici");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 340);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        outputField.setEditable(false);
        outputField.setFont(new Font("Monospaced", Font.BOLD, 16));

        JButton copyBtn = new JButton("Kopyala");
        JPanel topPanel = new JPanel(new BorderLayout(8, 0));
        topPanel.add(outputField, BorderLayout.CENTER);
        topPanel.add(copyBtn, BorderLayout.EAST);

        JPanel optionsPanel = new JPanel(new GridLayout(6, 1, 6, 6));
        JPanel lengthPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        lengthPanel.add(new JLabel("Şifre Uzunluğu: "));
        lengthPanel.add(lengthSpinner);

        optionsPanel.add(lengthPanel);
        optionsPanel.add(upperCheck);
        optionsPanel.add(lowerCheck);
        optionsPanel.add(digitsCheck);
        optionsPanel.add(symbolsCheck);
        optionsPanel.add(strengthLabel);

        JButton generateBtn = new JButton("Yeni Şifre Üret");
        generateBtn.setFont(new Font("SansSerif", Font.BOLD, 14));

        root.add(topPanel, BorderLayout.NORTH);
        root.add(optionsPanel, BorderLayout.CENTER);
        root.add(generateBtn, BorderLayout.SOUTH);
        setContentPane(root);

        generateBtn.addActionListener(e -> generatePassword());
        copyBtn.addActionListener(e -> {
            String pwd = outputField.getText();
            if (!pwd.isEmpty()) {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(pwd), null);
                JOptionPane.showMessageDialog(this, "Şifre panoya kopyalandı!");
            }
        });

        generatePassword();
    }

    private void generatePassword() {
        StringBuilder pool = new StringBuilder();
        int activeSets = 0;

        if (upperCheck.isSelected()) { pool.append(UPPER); activeSets++; }
        if (lowerCheck.isSelected()) { pool.append(LOWER); activeSets++; }
        if (digitsCheck.isSelected()) { pool.append(DIGITS); activeSets++; }
        if (symbolsCheck.isSelected()) { pool.append(SYMBOLS); activeSets++; }

        if (pool.length() == 0) {
            JOptionPane.showMessageDialog(this, "En az bir karakter türü seçmelisiniz.");
            return;
        }

        int length = (Integer) lengthSpinner.getValue();
        StringBuilder pwd = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            pwd.append(pool.charAt(random.nextInt(pool.length())));
        }

        outputField.setText(pwd.toString());
        strengthLabel.setText("Güvenlik: " + evaluateStrength(length, activeSets));
    }

    private String evaluateStrength(int length, int sets) {
        if (length >= 16 && sets == 4) return "Çok Güçlü";
        if (length >= 12 && sets >= 3) return "Güçlü";
        if (length >= 8 && sets >= 2) return "Orta";
        return "Zayıf";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PasswordGeneratorGUI().setVisible(true));
    }
}
