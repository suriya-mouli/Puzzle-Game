import javax.swing.*;

public class UIUpdater implements GameObserver {
    private JLabel scoreLabel;
    private JLabel levelLabel;
    private JLabel completedLabel;
    
    public UIUpdater(JLabel scoreLabel, JLabel levelLabel, JLabel completedLabel) {
        this.scoreLabel = scoreLabel;
        this.levelLabel = levelLabel;
        this.completedLabel = completedLabel;
    }
    
    @Override
    public void onScoreChanged(int newScore) {
        scoreLabel.setText("Score: " + newScore);
    }
    
    @Override
    public void onPuzzleCompleted(Difficulty difficulty, int puzzleNumber) {
        completedLabel.setText("Completed: " + puzzleNumber + "/5");
    }
    
    @Override
    public void onLevelChanged(Difficulty newLevel) {
        levelLabel.setText("Level: " + newLevel.toString());
    }
}