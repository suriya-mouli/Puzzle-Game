import java.awt.Image;
import java.awt.Rectangle;

public class PuzzlePiece {
    private Image image;
    private final int originalPosition;
    private int currentPosition;
    private Rectangle bounds;
    
    public PuzzlePiece(Image image, int originalPosition) {
        this.image = image;
        this.originalPosition = originalPosition;
        this.currentPosition = originalPosition;
    }
    
    public Image getImage() {
        return image;
    }
    
    public int getOriginalPosition() {
        return originalPosition;
    }
    
    public int getCurrentPosition() {
        return currentPosition;
    }
    
    public void setCurrentPosition(int position) {
        this.currentPosition = position;
    }
    
    public Rectangle getBounds() {
        return bounds;
    }
    
    public void setBounds(Rectangle bounds) {
        this.bounds = bounds;
    }
    
    public boolean isInRightPlace() {
        return originalPosition == currentPosition;
    }
}