public class Player {
    private int remainingGuesses;
    private int warnings;
    private String guessedLetters;

    public Player(int maxGuesses, int warnings) {
        this.remainingGuesses = maxGuesses;
        this.warnings = warnings;
        this.guessedLetters = "";
    }

    public boolean hasGuessesLeft() {
        return remainingGuesses > 0;
    }

    public boolean hasWarningsLeft() {
        return warnings > 0;
    }

    public void loseGuess() {
        remainingGuesses--;
    }

    public void loseWarning() {
        warnings--;
    }

    public void addGuessedLetter(char letter) {
        guessedLetters += letter;
    }

    public boolean hasGuessedLetter(char letter) {
        return guessedLetters.indexOf(letter) != -1;
    }

    public int getRemainingGuesses() {
        return remainingGuesses;
    }

    public int getWarnings() {
        return warnings;
    }
}