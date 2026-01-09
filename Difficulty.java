public enum Difficulty {
    EASY(3, 3),
    MEDIUM(4, 4),
    HARD(5, 5);
    
    private final int rows;
    private final int cols;
    
    Difficulty(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
    }
    
    public int getRows() {
        return rows;
    }
    
    public int getCols() {
        return cols;
    }
    
    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}