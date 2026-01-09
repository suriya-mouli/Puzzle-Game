import javax.swing.*;
import java.util.List;

public class HintedPuzzle extends Puzzle {
    private Puzzle decoratedPuzzle;
    private int hintsUsed = 0;
    private int maxHints;
    
    public HintedPuzzle(Puzzle decoratedPuzzle, int maxHints) {
        super(
            decoratedPuzzle.getId(),
            decoratedPuzzle.getSolvedImage(),
            decoratedPuzzle.getDifficulty(),
            decoratedPuzzle.getPieces()
        );
        this.decoratedPuzzle = decoratedPuzzle;
        this.maxHints = maxHints;
    }
    
    @Override
    public boolean checkSolution() {
        return decoratedPuzzle.checkSolution();
    }
    
    public void useHint(PuzzleGame game) {
        if (hintsUsed >= maxHints) {
            JOptionPane.showMessageDialog(game, "No hints remaining!");
            return;
        }
        
        List<PuzzlePiece> pieces = getPieces();
        PuzzlePiece misplacedPiece = null;
        
        // Find a piece that's not in the right place
        for (PuzzlePiece piece : pieces) {
            if (!piece.isInRightPlace()) {
                misplacedPiece = piece;
                break;
            }
        }
        
        if (misplacedPiece != null) {
            int correctPosition = misplacedPiece.getOriginalPosition();
            PuzzlePiece correctPiece = pieces.get(correctPosition);
            
            // Swap positions
            int tempPosition = misplacedPiece.getCurrentPosition();
            misplacedPiece.setCurrentPosition(correctPiece.getCurrentPosition());
            correctPiece.setCurrentPosition(tempPosition);
            
            // Update the list
            pieces.set(misplacedPiece.getCurrentPosition(), misplacedPiece);
            pieces.set(correctPiece.getCurrentPosition(), correctPiece);
            
            hintsUsed++;
            JOptionPane.showMessageDialog(game, 
                "Hint used! " + (maxHints - hintsUsed) + " hints remaining.");
        } else {
            JOptionPane.showMessageDialog(game, "All pieces are already in the right place!");
        }
    }
    
    public int getHintsRemaining() {
        return maxHints - hintsUsed;
    }
}