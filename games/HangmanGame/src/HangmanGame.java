import java.util.Scanner;

public class HangmanGame {
    private WordList wordList;
    private Player player;
    private String wordToGuess;
    private StringBuilder displayWord;

    public HangmanGame() {
        wordList = new WordList();
        player = new Player(6, 4); // Example: 6 guesses and 4 warnings
        wordToGuess = wordList.getRandomWord();
        displayWord = new StringBuilder("_".repeat(wordToGuess.length()));
    }

    public void startGame() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to Hangman!");
        System.out.println("I am thinking of a word with " + wordToGuess.length() + " letters.");
        System.out.println("You have " + player.getWarnings() + " warnings left.");

        while (player.hasGuessesLeft()) {
            System.out.println("------------");
            System.out.println("You have " + player.getRemainingGuesses() + " guesses left.");
            System.out.println("Available letters: " + getAvailableLetters());
            System.out.println("Current word: " + displayWord);
            System.out.print("Please guess a letter: ");
            String guess = scanner.nextLine().toLowerCase();

            if (guess.length() != 1 || !Character.isAlphabetic(guess.charAt(0))) {
                handleInvalidInput();
                continue;
            }

            char guessedLetter = guess.charAt(0);

            if (player.hasGuessedLetter(guessedLetter)) {
                handleRepeatedGuess();
                continue;
            }

            player.addGuessedLetter(guessedLetter);

            if (wordToGuess.indexOf(guessedLetter) != -1) {
                updateDisplayWord(guessedLetter);
                System.out.println("Good guess: " + displayWord);
            } else {
                System.out.println("Oops! That letter is not in my word.");
                player.loseGuess();
            }

            if (displayWord.toString().equals(wordToGuess)) {
                System.out.println("Congratulations, you won!");
                break;
            }
        }

        if (!displayWord.toString().equals(wordToGuess)) {
            System.out.println("Sorry, you lost! The word was: " + wordToGuess);
        }
    }

    private void handleInvalidInput() {
        System.out.println("Oops! That is not a valid letter. You have " + player.getWarnings() + " warnings left.");
        if (player.hasWarningsLeft()) {
            player.loseWarning();
        } else {
            player.loseGuess();
        }
    }

    private void handleRepeatedGuess() {
        System.out.println("Oops! You've already guessed that letter. You have " + player.getWarnings() + " warnings left.");
        if (player.hasWarningsLeft()) {
            player.loseWarning();
        } else {
            player.loseGuess();
        }
    }

    private void updateDisplayWord(char letter) {
        for (int i = 0; i < wordToGuess.length(); i++) {
            if (wordToGuess.charAt(i) == letter) {
                displayWord.setCharAt(i, letter);
            }
        }
    }

    private String getAvailableLetters() {
        String alphabet = "abcdefghijklmnopqrstuvwxyz";
        StringBuilder availableLetters = new StringBuilder();
        for (char letter : alphabet.toCharArray()) {
            if (!player.hasGuessedLetter(letter)) {
                availableLetters.append(letter);
            }
        }
        return availableLetters.toString();
    }

    public static void main(String[] args) {
        HangmanGame game = new HangmanGame();
        game.startGame();
    }
}
