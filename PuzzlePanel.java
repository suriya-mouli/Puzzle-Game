import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class PuzzlePanel extends JPanel {
    private Puzzle puzzle;
    private PuzzlePiece selectedPiece;
    private Point mouseOffset;
    private PuzzleGame game;
    
    public PuzzlePanel(PuzzleGame game) {
        this.game = game;
        setBackground(new Color(240, 240, 240));
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (puzzle == null) return;
                
                Point point = e.getPoint();
                selectedPiece = getPieceAt(point);
                if (selectedPiece != null) {
                    Rectangle bounds = selectedPiece.getBounds();
                    mouseOffset = new Point(
                        point.x - bounds.x,
                        point.y - bounds.y
                    );
                    repaint();
                }
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                if (selectedPiece != null) {
                    Point point = e.getPoint();
                    PuzzlePiece targetPiece = getPieceAt(point);
                    
                    if (targetPiece != null && targetPiece != selectedPiece) {
                        int tempPosition = selectedPiece.getCurrentPosition();
                        selectedPiece.setCurrentPosition(targetPiece.getCurrentPosition());
                        targetPiece.setCurrentPosition(tempPosition);
                        
                        List<PuzzlePiece> pieces = puzzle.getPieces();
                        pieces.set(selectedPiece.getCurrentPosition(), selectedPiece);
                        pieces.set(targetPiece.getCurrentPosition(), targetPiece);
                        
                        if (puzzle.checkSolution()) {
                            JOptionPane.showMessageDialog(game, "Puzzle solved! +100 points");
                            int score = game.getScore() + 100;
                            game.setScore(score);
                            Difficulty currentDifficulty = game.getCurrentDifficulty();
                            int[] completedPuzzles = game.getCompletedPuzzles();
                            completedPuzzles[currentDifficulty.ordinal()]++;
                            
                            if (completedPuzzles[currentDifficulty.ordinal()] >= 5) {
                                JOptionPane.showMessageDialog(game,
                                    "Congratulations! You've completed all " +
                                    currentDifficulty.toString().toLowerCase() + " puzzles!");
                            }
                            game.updateUI();
                        }
                    }
                    selectedPiece = null;
                    repaint();
                }
            }
        });
        
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (selectedPiece != null) {
                    repaint();
                }
            }
        });
    }
    
    public void setPuzzle(Puzzle puzzle) {
        this.puzzle = puzzle;
        selectedPiece = null;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        
        if (puzzle == null) {
            g2d.setColor(new Color(240, 240, 240));
            g2d.fillRect(0, 0, getWidth(), getHeight());
            
            g2d.setColor(Color.GRAY);
            g2d.setFont(new Font("Arial", Font.BOLD, 20));
            String message = "Select a puzzle from the menu to begin!";
            int messageWidth = g2d.getFontMetrics().stringWidth(message);
            g2d.drawString(message, (getWidth() - messageWidth) / 2, getHeight() / 2);
            return;
        }
        
        int puzzleWidth = 400;
        int puzzleHeight = 300;
        int startX = (getWidth() - puzzleWidth) / 2;
        int startY = (getHeight() - puzzleHeight) / 2;
        
        int rows = puzzle.getDifficulty().getRows();
        int cols = puzzle.getDifficulty().getCols();
        int pieceWidth = puzzleWidth / cols;
        int pieceHeight = puzzleHeight / rows;
        
        List<PuzzlePiece> pieces = puzzle.getPieces();
        for (PuzzlePiece piece : pieces) {
            int position = piece.getCurrentPosition();
            int row = position / cols;
            int col = position % cols;
            
            int x = startX + col * pieceWidth;
            int y = startY + row * pieceHeight;
            
            Image pieceImage = piece.getImage();
            g2d.drawImage(pieceImage, x, y, pieceWidth, pieceHeight, null);
            
            g2d.setColor(Color.BLACK);
            g2d.drawRect(x, y, pieceWidth, pieceHeight);
            
            piece.setBounds(new Rectangle(x, y, pieceWidth, pieceHeight));
        }
        
        if (selectedPiece != null) {
            Rectangle bounds = selectedPiece.getBounds();
            g2d.setColor(Color.RED);
            g2d.setStroke(new BasicStroke(3));
            g2d.drawRect(bounds.x, bounds.y, bounds.width, bounds.height);
            g2d.setStroke(new BasicStroke(1));
        }
    }
    
    private PuzzlePiece getPieceAt(Point point) {
        if (puzzle == null) return null;
        
        for (PuzzlePiece piece : puzzle.getPieces()) {
            if (piece.getBounds() != null && piece.getBounds().contains(point)) {
                return piece;
            }
        }
        return null;
    }
}