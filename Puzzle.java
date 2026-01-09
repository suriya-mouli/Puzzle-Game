import java.awt.Image;
import java.util.List;

public class Puzzle {
    private final String id;
    private final Image solvedImage;
    private final Difficulty difficulty;
    private final List<PuzzlePiece> pieces;
    private boolean solved;
    
    public Puzzle(String id, Image solvedImage, Difficulty difficulty, List<PuzzlePiece> pieces) {
        this.id = id;
        this.solvedImage = solvedImage;
        this.difficulty = difficulty;
        this.pieces = pieces;
        this.solved = false;
    }
    
    public String getId() {
        return id;
    }
    
    public Image getSolvedImage() {
        return solvedImage;
    }
    
    public Difficulty getDifficulty() {
        return difficulty;
    }
    
    public List<PuzzlePiece> getPieces() {
        return pieces;
    }
    
    public boolean isSolved() {
        return solved;
    }
    
    public boolean checkSolution() {
        for (PuzzlePiece piece : pieces) {
            if (!piece.isInRightPlace()) {
                return false;
            }
        }
        solved = true;
        return true;
    }
}