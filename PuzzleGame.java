import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class PuzzleGame extends JFrame {
    private static PuzzleGame instance;
    private int score = 0;
    private Difficulty currentDifficulty = Difficulty.EASY;
    private int[] completedPuzzles = {0, 0, 0};
    
    private PuzzleFactory puzzleFactory = new PuzzleFactory();
    private Puzzle currentPuzzle;
    private PuzzleBuilder puzzleBuilder = new PuzzleBuilder();
    private List<GameObserver> observers = new ArrayList<>();
    
    private JLabel scoreLabel;
    private JLabel levelLabel;
    private JLabel completedLabel;
    private JLabel solvedImageLabel;
    private PuzzlePanel puzzlePanel;
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PuzzleGame game = PuzzleGame.getInstance();
            game.setVisible(true);
        });
    }
    
    public static PuzzleGame getInstance() {
        if (instance == null) {
            instance = new PuzzleGame();
        }
        return instance;
    }
    
    private PuzzleGame() {
        super("Java Puzzle Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 750);
        setLocationRelativeTo(null);
        initializeUI();
        showLevelSelection();
    }
    
    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }
    
    private void notifyScoreChanged() {
        for (GameObserver observer : observers) {
            observer.onScoreChanged(score);
        }
    }
    
    private void notifyPuzzleCompleted(Difficulty difficulty, int puzzleNumber) {
        for (GameObserver observer : observers) {
            observer.onPuzzleCompleted(difficulty, puzzleNumber);
        }
    }
    
    private void notifyLevelChanged(Difficulty difficulty) {
        for (GameObserver observer : observers) {
            observer.onLevelChanged(difficulty);
        }
    }
    
    private void initializeUI() {
        setIconImage(createAppIcon());
        setLayout(new BorderLayout());
        
        // Top panel with game info
        JPanel infoPanel = new JPanel(new GridLayout(1, 3));
        infoPanel.setBackground(new Color(70, 130, 180));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        levelLabel = new JLabel("Level: EASY", SwingConstants.CENTER);
        levelLabel.setForeground(Color.WHITE);
        levelLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        completedLabel = new JLabel("Completed: 0/5", SwingConstants.CENTER);
        completedLabel.setForeground(Color.WHITE);
        completedLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        infoPanel.add(scoreLabel);
        infoPanel.add(levelLabel);
        infoPanel.add(completedLabel);
        add(infoPanel, BorderLayout.NORTH);
        
        // Center panel for puzzle display
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(240, 240, 240));
        
        // Solved image display
        JPanel imagePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
        imagePanel.setBackground(new Color(240, 240, 240));
        solvedImageLabel = new JLabel("", SwingConstants.CENTER);
        solvedImageLabel.setPreferredSize(new Dimension(300, 225));
        solvedImageLabel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
            "Reference Image"));
        imagePanel.add(solvedImageLabel);
        centerPanel.add(imagePanel, BorderLayout.NORTH);
        
        // Puzzle area
        puzzlePanel = new PuzzlePanel(this);
        centerPanel.add(puzzlePanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
        
        // Bottom panel with buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(70, 130, 180));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton levelButton = createStyledButton("Change Level");
        levelButton.addActionListener(e -> showLevelSelection());
        
        JButton checkButton = createStyledButton("Check Solution");
        checkButton.addActionListener(e -> checkSolution());
        
        JButton hintButton = createStyledButton("Use Hint");
        hintButton.addActionListener(e -> useHint());
        
        buttonPanel.add(levelButton);
        buttonPanel.add(checkButton);
        buttonPanel.add(hintButton);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Add UI components as observers
        addObserver(new UIUpdater(scoreLabel, levelLabel, completedLabel));
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(30, 144, 255));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return button;
    }
    
    private Image createAppIcon() {
        BufferedImage icon = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icon.createGraphics();
        g.setColor(new Color(70, 130, 180));
        g.fillRect(0, 0, 32, 32);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("P", 10, 24);
        g.dispose();
        return icon;
    }
    
    private void showLevelSelection() {
        currentPuzzle = null;
        solvedImageLabel.setIcon(null);
        puzzlePanel.setPuzzle(null);
        puzzlePanel.repaint();
        
        JDialog levelDialog = new JDialog(this, "Select Difficulty", true);
        levelDialog.setSize(500, 400);
        levelDialog.setLocationRelativeTo(this);
        levelDialog.setLayout(new BorderLayout());
        levelDialog.getContentPane().setBackground(new Color(240, 248, 255));
        
        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(70, 130, 180));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        JLabel titleLabel = new JLabel("Select Difficulty Level", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        levelDialog.add(titlePanel, BorderLayout.NORTH);
        
        // Difficulty buttons panel
        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 20, 20));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        buttonPanel.setBackground(new Color(240, 248, 255));
        
        for (Difficulty difficulty : Difficulty.values()) {
            JPanel levelPanel = new JPanel(new BorderLayout());
            levelPanel.setBackground(new Color(240, 248, 255));
            
            JButton button = new JButton(difficulty.toString() + " (" +
                completedPuzzles[difficulty.ordinal()] + "/5 completed)");
            
            switch (difficulty) {
                case EASY:
                    button.setBackground(new Color(144, 238, 144));
                    break;
                case MEDIUM:
                    button.setBackground(new Color(255, 215, 0));
                    break;
                case HARD:
                    button.setBackground(new Color(240, 128, 128));
                    break;
            }
            
            button.setFont(new Font("Arial", Font.BOLD, 16));
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            button.setEnabled(true);
            
            button.addActionListener(e -> {
                currentDifficulty = difficulty;
                notifyLevelChanged(difficulty);
                loadPuzzle(difficulty);
                levelDialog.dispose();
            });
            
            JLabel descLabel = new JLabel(getDifficultyDescription(difficulty), SwingConstants.CENTER);
            descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            descLabel.setForeground(Color.DARK_GRAY);
            
            levelPanel.add(button, BorderLayout.CENTER);
            levelPanel.add(descLabel, BorderLayout.SOUTH);
            buttonPanel.add(levelPanel);
        }
        
        levelDialog.add(buttonPanel, BorderLayout.CENTER);
        
        // Score display at bottom
        JPanel scorePanel = new JPanel();
        scorePanel.setBackground(new Color(240, 248, 255));
        JLabel scoreDisplay = new JLabel("Current Score: " + score, SwingConstants.CENTER);
        scoreDisplay.setFont(new Font("Arial", Font.BOLD, 14));
        scorePanel.add(scoreDisplay);
        levelDialog.add(scorePanel, BorderLayout.SOUTH);
        
        levelDialog.setVisible(true);
    }
    
    private String getDifficultyDescription(Difficulty difficulty) {
        switch (difficulty) {
            case EASY:
                return "3x3 grid - Perfect for beginners";
            case MEDIUM:
                return "4x4 grid - A bit more challenging";
            case HARD:
                return "5x5 grid - For puzzle experts";
            default:
                return "";
        }
    }
    
    public void loadPuzzle(Difficulty difficulty) {
        int puzzleNumber = completedPuzzles[difficulty.ordinal()] + 1;
        
        if (difficulty == Difficulty.HARD) {
            currentPuzzle = puzzleBuilder
                .setDifficulty(difficulty)
                .setPuzzleNumber(puzzleNumber)
                .withTimer(120)
                .build();
        } else if (difficulty == Difficulty.MEDIUM) {
            currentPuzzle = puzzleBuilder
                .setDifficulty(difficulty)
                .setPuzzleNumber(puzzleNumber)
                .withHints(3)
                .build();
        } else {
            currentPuzzle = puzzleBuilder
                .setDifficulty(difficulty)
                .setPuzzleNumber(puzzleNumber)
                .build();
        }
        
        Image solvedImage = currentPuzzle.getSolvedImage();
        Image scaledImage = solvedImage.getScaledInstance(300, 225, Image.SCALE_SMOOTH);
        solvedImageLabel.setIcon(new ImageIcon(scaledImage));
        puzzlePanel.setPuzzle(currentPuzzle);
        puzzlePanel.repaint();
        updateUI();
        
        if (currentPuzzle instanceof TimedPuzzle) {
            ((TimedPuzzle) currentPuzzle).startTimer();
            javax.swing.Timer uiTimer = new javax.swing.Timer(1000, e -> {
                TimedPuzzle timedPuzzle = (TimedPuzzle) currentPuzzle;
                if (timedPuzzle.isTimeExpired()) {
                    ((javax.swing.Timer) e.getSource()).stop();
                    JOptionPane.showMessageDialog(this, "Time's up! Puzzle failed.");
                    showLevelSelection();
                } else {
                    levelLabel.setText("Level: HARD - Time: " + timedPuzzle.getRemainingTime() + "s");
                }
            });
            uiTimer.start();
        }
    }
    
    private void checkSolution() {
        if (currentPuzzle == null) return;
        
        if (currentPuzzle instanceof TimedPuzzle) {
            TimedPuzzle timedPuzzle = (TimedPuzzle) currentPuzzle;
            if (timedPuzzle.isTimeExpired()) {
                JOptionPane.showMessageDialog(this, "Time's up! Puzzle failed.");
                showLevelSelection();
                return;
            }
        }
        
        if (currentPuzzle.checkSolution()) {
            JOptionPane.showMessageDialog(this, "Puzzle solved! +100 points");
            score += 100;
            int difficultyIndex = currentDifficulty.ordinal();
            completedPuzzles[difficultyIndex]++;
            notifyScoreChanged();
            notifyPuzzleCompleted(currentDifficulty, completedPuzzles[difficultyIndex]);
            
            if (completedPuzzles[difficultyIndex] >= 5) {
                JOptionPane.showMessageDialog(this,
                    "Congratulations! You've completed all " +
                    currentDifficulty.toString().toLowerCase() + " puzzles!");
            }
            showLevelSelection();
        } else {
            JOptionPane.showMessageDialog(this, "Not quite right. Keep trying!");
        }
        updateUI();
    }
    
    private void useHint() {
        if (currentPuzzle == null) return;
        
        if (currentPuzzle instanceof HintedPuzzle) {
            ((HintedPuzzle) currentPuzzle).useHint(this);
            puzzlePanel.repaint();
        } else {
            JOptionPane.showMessageDialog(this, "Hints not available for this puzzle!");
        }
    }
    
    public void updateUI() {
        scoreLabel.setText("Score: " + score);
        if (!(currentPuzzle instanceof TimedPuzzle)) {
            levelLabel.setText("Level: " + currentDifficulty.toString());
        }
        completedLabel.setText("Completed: " + completedPuzzles[currentDifficulty.ordinal()] + "/5");
    }
    
    public int getScore() {
        return score;
    }
    
    public void setScore(int score) {
        this.score = score;
    }
    
    public Difficulty getCurrentDifficulty() {
        return currentDifficulty;
    }
    
    public int[] getCompletedPuzzles() {
        return completedPuzzles;
    }
}