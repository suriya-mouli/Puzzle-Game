public class PuzzleBuilder {
    private Difficulty difficulty;
    private int puzzleNumber;
    private boolean withTimer = false;
    private int timeLimit;
    private boolean withHints = false;
    private int hintCount;
    
    private PuzzleFactory puzzleFactory = new PuzzleFactory();
    
    public PuzzleBuilder setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
        return this;
    }
    
    public PuzzleBuilder setPuzzleNumber(int puzzleNumber) {
        this.puzzleNumber = puzzleNumber;
        return this;
    }
    
    public PuzzleBuilder withTimer(int timeLimit) {
        this.withTimer = true;
        this.timeLimit = timeLimit;
        return this;
    }
    
    public PuzzleBuilder withHints(int hintCount) {
        this.withHints = true;
        this.hintCount = hintCount;
        return this;
    }
    
    public Puzzle build() {
        Puzzle basePuzzle = puzzleFactory.createPuzzle(difficulty, puzzleNumber);
        
        if (withTimer) {
            return new TimedPuzzle(basePuzzle, timeLimit);
        }
        
        if (withHints) {
            return new HintedPuzzle(basePuzzle, hintCount);
        }
        
        return basePuzzle;
    }
}
