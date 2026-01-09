public class TimedPuzzle extends Puzzle {
    private Puzzle decoratedPuzzle;
    private javax.swing.Timer timer;
    private int timeLimit;
    private int elapsedTime;
    private boolean timeExpired;
    
    public TimedPuzzle(Puzzle decoratedPuzzle, int timeLimit) {
        super(
            decoratedPuzzle.getId(),
            decoratedPuzzle.getSolvedImage(),
            decoratedPuzzle.getDifficulty(),
            decoratedPuzzle.getPieces()
        );
        this.decoratedPuzzle = decoratedPuzzle;
        this.timeLimit = timeLimit;
        this.elapsedTime = 0;
        this.timeExpired = false;
        
        this.timer = new javax.swing.Timer(1000, e -> {
            elapsedTime++;
            if (elapsedTime >= timeLimit) {
                timeExpired = true;
                timer.stop();
            }
        });
    }
    
    public void startTimer() {
        timer.start();
    }
    
    public void stopTimer() {
        timer.stop();
    }
    
    public int getRemainingTime() {
        return timeLimit - elapsedTime;
    }
    
    public boolean isTimeExpired() {
        return timeExpired;
    }
    
    @Override
    public boolean checkSolution() {
        if (timeExpired) {
            return false;
        }
        return decoratedPuzzle.checkSolution();
    }
}