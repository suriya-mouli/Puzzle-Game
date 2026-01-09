public interface GameObserver {
    void onScoreChanged(int newScore);

    void onPuzzleCompleted(Difficulty difficulty, int puzzleNumber);

    void onLevelChanged(Difficulty newLevel);
}