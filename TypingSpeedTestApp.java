import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import javax.imageio.ImageIO;

public class TypingSpeedTestApp extends JFrame {
    // Colors for themes
    private static final Color LIGHT_BG = new Color(240, 240, 240);
    private static final Color DARK_BG = new Color(40, 40, 40);
    private static final Color LIGHT_TEXT = Color.BLACK;
    private static final Color DARK_TEXT = new Color(200, 200, 200);
    private static final Color LIGHT_INPUT = Color.WHITE;
    private static final Color DARK_INPUT = new Color(8, 8, 8);
    
    // Main objects and variables
    private boolean darkMode = false;
    private List<String> words = new ArrayList<>();
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private JLabel statsLabel, timerLabel;
    private JTextArea textArea;
    private JTextField inputField;
    private int correctChars = 0;
    private int totalChars = 0;
    private long startTime;
    private Timer gameTimer;
    private Timer updateTimer;
    private String targetString = "";
    private int testDuration = 0;
    private ImageIcon keyboardIcon, clockIcon, exitIcon;

    public TypingSpeedTestApp() {
        setTitle("Typing Speed Game");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Load icons
        try {
            keyboardIcon = new ImageIcon(ImageIO.read(getClass().getResource("/assets/keyboard.png")).getScaledInstance(24, 24, Image.SCALE_SMOOTH));
            exitIcon = new ImageIcon(ImageIO.read(getClass().getResource("/assets/exit.png")).getScaledInstance(24, 24, Image.SCALE_SMOOTH));
            clockIcon = new ImageIcon(ImageIO.read(getClass().getResource("/assets/clock.png")).getScaledInstance(24, 24, Image.SCALE_SMOOTH));
        } catch (Exception e) {
            System.out.println("Keyboard and exit icons not found, using text buttons");
        }
        // Load words from file
        try {
            loadWordsFromFile("assets/words.txt");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading words.txt!", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        // Create main menu
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.add(createMenuPanel(), "menu");
        mainPanel.add(createGamePanel(), "game");

        applyTheme(); // Apply initial theme
        add(mainPanel);
        setVisible(true);
    }

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                try {
                    String bgImagePath = darkMode ? "/assets/bg_pattern_dark.png" : "/assets/bg_pattern.png";
                    Image bgImage = ImageIO.read(getClass().getResource(bgImagePath));
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                } catch (Exception e) {
                    // Fallback to solid color
                    g.setColor(darkMode ? DARK_BG : LIGHT_BG);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        panel.setOpaque(false);
        panel.add(createMenuPanelContent());
        return panel;
    }

    private JPanel createGamePanel() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                try {
                    String bgImagePath = darkMode ? "/assets/bg_pattern_dark.png" : "/assets/bg_pattern.png";
                    Image bgImage = ImageIO.read(getClass().getResource(bgImagePath));
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                } catch (Exception e) {
                    // Fallback to solid color
                    g.setColor(darkMode ? DARK_BG : LIGHT_BG);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        panel.add(createGamePanelContent());
        return panel;
    }

    private void applyTheme() {
        Color bgColor = darkMode ? DARK_BG : LIGHT_BG;
        Color textColor = darkMode ? DARK_TEXT : LIGHT_TEXT;
        Color inputBg = darkMode ? DARK_INPUT : LIGHT_INPUT;
        Color buttonBg = darkMode ? new Color(80, 80, 80) : new Color(220, 220, 220);
        mainPanel.setBackground(bgColor);

        // Apply theme to all components recursively
        applyThemeToComponents(mainPanel, bgColor, textColor, inputBg, buttonBg);

        // Special cases
        textArea.setBackground(inputBg);
        textArea.setForeground(textColor);
        textArea.setCaretColor(textColor);
        inputField.setBackground(inputBg);
        inputField.setForeground(textColor);
        inputField.setCaretColor(textColor);

        // Force repaint of all panels
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private JPanel createMenuPanelContent() {
        // Same content creation as original createMenuPanel() but without the JPanel creation
        JPanel content = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(15, 15, 15, 15);
        content.setOpaque(false);
        String[] durations = {"30 Seconds", "1 Minute", "2 Minutes", "Freestyle"};
        for (String duration : durations) {
            JButton btn = new JButton(duration);
            btn.setFont(new Font("Arial", Font.PLAIN, 20));
            if (keyboardIcon != null)
                btn.setIcon(keyboardIcon);
            btn.addActionListener(e -> startTest(duration));
            content.add(btn, gbc);
        }

        JButton themeButton = new JButton("Toggle Dark Mode");
        themeButton.setFont(new Font("Arial", Font.PLAIN, 20));
        themeButton.addActionListener(e -> {
            darkMode = !darkMode;
            applyTheme();
        });
        content.add(themeButton, gbc);

        JButton exitButton = new JButton("Exit");
        exitButton.setFont(new Font("Arial", Font.PLAIN, 20));
        if (exitIcon != null)
            exitButton.setIcon(exitIcon);
        exitButton.addActionListener(e -> System.exit(0));
        content.add(exitButton, gbc);
        return content;
    }
    
    private JPanel createGamePanelContent() {
        // Same content creation as original createGamePanel() but without the JPanel creation
        JPanel content = new JPanel(new BorderLayout());
        timerLabel = new JLabel("Time Left: ");
        timerLabel.setFont(new Font("Monospaced", Font.PLAIN, 20));
        if (clockIcon != null)
            timerLabel.setIcon(clockIcon);
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("Back to Menu");
        backButton.setFont(new Font("Arial", Font.PLAIN, 18));
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "menu"));
        topPanel.add(timerLabel, BorderLayout.WEST);
        topPanel.add(backButton, BorderLayout.EAST);
        content.setOpaque(false);

        // Center Panel: Text Display
        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 20));
        JScrollPane scrollPane = new JScrollPane(textArea);

        // Input Panel
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputField = new JTextField();
        inputField.setFont(new Font("Arial", Font.PLAIN, 20));

        // Stats Panel
        statsLabel = new JLabel(" ");
        statsLabel.setFont(new Font("Monospaced", Font.PLAIN, 18));

        // Layout
        content.add(topPanel, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(statsLabel, BorderLayout.SOUTH);
        content.add(inputPanel, BorderLayout.SOUTH);
        return content;
    }

    private void applyThemeToComponents(Container container, Color bg, Color text, Color inputBg, Color buttonBg) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                label.setForeground(text);
            } 
            else if (comp instanceof JButton) {
                JButton button = (JButton) comp;
                button.setBackground(buttonBg);
                button.setForeground(text);
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(text, 1),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
            } 
            else if (comp instanceof JTextArea || comp instanceof JTextField) {
                comp.setBackground(inputBg);
                comp.setForeground(text);
                if (comp instanceof JTextArea)
                    ((JTextArea)comp).setCaretColor(text);
                else
                    ((JTextField)comp).setCaretColor(text);
            } 
            else if (comp instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) comp;
                scrollPane.getViewport().getView().setBackground(inputBg);
                scrollPane.setBorder(BorderFactory.createLineBorder(text, 1));
            } 
            else if (comp instanceof Container) {
                Container cont = (Container) comp;
                cont.setBackground(bg);
                applyThemeToComponents(cont, bg, text, inputBg, buttonBg);
            }
        }
    }

    private void loadWordsFromFile(String filename) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty())
                    words.add(line);
            }
            if (words.isEmpty())
                throw new IOException("words.txt is empty!");
        }
    }

    private void startTest(String duration) {
        cardLayout.show(mainPanel, "game");
        inputField.setEnabled(true);
        inputField.setText("");
        correctChars = 0;
        totalChars = 0;
        startTime = System.currentTimeMillis();

        // Generate test string
        targetString = generateTestString();
        textArea.setText(targetString);
        textArea.setWrapStyleWord(true);
        textArea.setLineWrap(true);

        // Set test duration
        switch (duration) {
            case "30 Seconds" :
                testDuration = 30;
                break;
            case "1 Minute" :
                testDuration = 60;
                break;
            case "2 Minutes" :
                testDuration = 120;
                break;
            default :
                timerLabel.setText(" ");
                testDuration = -1; // Freestyle
        };

        // Setup timers
        setupTimers();
        inputField.requestFocus();
    }

    private String generateTestString() {
        Collections.shuffle(words);
        StringBuilder sb = new StringBuilder();
        Random rand = new Random();
        int targetLength = 800; // Approximate length for display
        
        while (sb.length() < targetLength) {
            sb.append(words.get(rand.nextInt(words.size()))).append(" ");
        }
        return sb.toString().trim();
    }

    private void setupTimers() {
        if (gameTimer != null) gameTimer.stop();
        if (updateTimer != null) updateTimer.stop();

        // Game timer for timed tests
        if (testDuration > 0) {
            gameTimer = new Timer(1000, e -> {
                int elapsed = (int) ((System.currentTimeMillis() - startTime) / 1000);
                int remaining = testDuration - elapsed;
                timerLabel.setText("Time Left: " + remaining + "s");

                if (remaining <= 0)
                    endTest();
            });
            gameTimer.start();
        }

        // Update timer for real-time stats
        updateTimer = new Timer(100, e -> updateStats());
        updateTimer.start();
    }

    private void updateStats() {
        String typed = inputField.getText();
        totalChars = Math.min(typed.length(), targetString.length());
        correctChars = 0;

        for (int i = 0; i < totalChars; i++) {
            if (i < targetString.length() && typed.charAt(i) == targetString.charAt(i))
                correctChars++;
        }

        long elapsed = (System.currentTimeMillis() - startTime) / 1000;
        double wpm = (elapsed > 0) ? (correctChars / 5.0 * 60) / elapsed : 0;
        double accuracy = (totalChars > 0) ? (correctChars * 100.0) / totalChars : 0;

        statsLabel.setText(String.format(
            "WPM: %.1f | Accuracy: %.1f%% | Correct Characters: %d/%d",
            wpm, accuracy, correctChars, totalChars
        ));
    }

    private void endTest() {
        // To display result at the end of test
        inputField.setEnabled(false);
        gameTimer.stop();
        updateTimer.stop();
        
        JOptionPane.showMessageDialog(this, 
            "Test Complete!\n" + statsLabel.getText(), 
            "Results",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TypingSpeedTestApp());
    }
}