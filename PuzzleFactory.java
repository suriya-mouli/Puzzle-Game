import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;  // Explicitly import java.util.List

public class PuzzleFactory {
    public Puzzle createPuzzle(Difficulty difficulty, int puzzleNumber) {
        Image solvedImage = loadImage(difficulty, puzzleNumber);
        List<PuzzlePiece> pieces = createPuzzlePieces(solvedImage, difficulty);
        return new Puzzle(
            difficulty.name() + "_puzzle_" + puzzleNumber,
            solvedImage,
            difficulty,
            pieces
        );
    }
    
    private Image loadImage(Difficulty difficulty, int puzzleNumber) {
        BufferedImage image = new BufferedImage(400, 300, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        Color[] bgColors = {
            new Color(230, 240, 250), // Very light blue
            new Color(250, 240, 230), // Very light peach
            new Color(230, 250, 230), // Very light green
            new Color(250, 230, 240), // Very light pink
            new Color(240, 230, 250)  // Very light purple
        };
        
        Color bgColor = bgColors[(puzzleNumber - 1) % bgColors.length];
        g.setColor(bgColor);
        g.fillRect(0, 0, 400, 300);
        
        Color[] shapeColors = {
            new Color(70, 130, 180),   // Steel blue
            new Color(220, 20, 60),    // Crimson
            new Color(50, 205, 50),    // Lime green
            new Color(148, 0, 211),    // Dark violet
            new Color(210, 105, 30)    // Chocolate
        };
        
        Color shapeColor = shapeColors[(puzzleNumber - 1) % shapeColors.length];
        g.setColor(shapeColor);
        
        switch (puzzleNumber) {
            case 1:
                g.fillOval(50, 50, 100, 100);
                g.fillOval(250, 150, 80, 80);
                g.fillOval(150, 200, 60, 60);
                break;
            case 2:
                g.fillRect(50, 50, 120, 80);
                g.fillRect(230, 150, 100, 60);
                g.fillRect(150, 200, 70, 40);
                break;
            case 3:
                int[] xPoints1 = {100, 150, 50};
                int[] yPoints1 = {50, 120, 120};
                g.fillPolygon(xPoints1, yPoints1, 3);
                
                int[] xPoints2 = {250, 300, 200};
                int[] yPoints2 = {180, 250, 250};
                g.fillPolygon(xPoints2, yPoints2, 3);
                
                int[] xPoints3 = {150, 180, 120};
                int[] yPoints3 = {200, 230, 230};
                g.fillPolygon(xPoints3, yPoints3, 3);
                break;
            case 4:
                g.fillOval(70, 70, 90, 90);
                g.fillRect(230, 100, 120, 70);
                
                int[] xPoints = {150, 180, 120};
                int[] yPoints = {200, 230, 230};
                g.fillPolygon(xPoints, yPoints, 3);
                break;
            case 5:
                g.fillRect(50, 50, 80, 80);
                g.fillOval(200, 150, 100, 100);
                
                int[] xPoints4 = {300, 350, 250};
                int[] yPoints4 = {80, 150, 150};
                g.fillPolygon(xPoints4, yPoints4, 3);
                
                g.fillOval(280, 200, 60, 60);
                break;
        }
        
        g.dispose();
        return image;
    }
    
    private List<PuzzlePiece> createPuzzlePieces(Image solvedImage, Difficulty difficulty) {
        List<PuzzlePiece> pieces = new ArrayList<>();
        int rows = difficulty.getRows();
        int cols = difficulty.getCols();
        
        BufferedImage bufferedImage = toBufferedImage(solvedImage);
        int pieceWidth = bufferedImage.getWidth() / cols;
        int pieceHeight = bufferedImage.getHeight() / rows;
        
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int position = row * cols + col;
                Image pieceImage = bufferedImage.getSubimage(
                    col * pieceWidth,
                    row * pieceHeight,
                    pieceWidth,
                    pieceHeight
                );
                pieces.add(new PuzzlePiece(pieceImage, position));
            }
        }
        
        // Shuffle pieces (keep first piece in place for easier testing)
        Collections.shuffle(pieces.subList(1, pieces.size()));
        
        // Update current positions after shuffling
        for (int i = 0; i < pieces.size(); i++) {
            pieces.get(i).setCurrentPosition(i);
        }
        
        return pieces;
    }
    
    private BufferedImage toBufferedImage(Image img) {
        if (img instanceof BufferedImage) {
            return (BufferedImage) img;
        }
        
        BufferedImage bimage = new BufferedImage(
            img.getWidth(null),
            img.getHeight(null),
            BufferedImage.TYPE_INT_ARGB
        );
        
        Graphics2D bGr = bimage.createGraphics();
        bGr.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        bGr.drawImage(img, 0, 0, null);
        bGr.dispose();
        
        return bimage;
    }
}