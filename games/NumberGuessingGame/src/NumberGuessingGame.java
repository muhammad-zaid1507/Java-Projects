import java.util.Scanner;
import java.util.Random;

public class NumberGuessingGame {
    public static void main(String[] args) {
        int maxGuesses = 10;
        int guessesLeft = maxGuesses;
        int randomNumber;
        int userGuess;
        boolean gameWon = false;

        Scanner scanner = new Scanner(System.in);

        Random rand = new Random();
        randomNumber = rand.nextInt(1001);

        StringBuilder guessedNumbers = new StringBuilder();

        System.out.println("Welcome to the Number Guessing Game!");
        System.out.println("I am thinking of a number between 0 and 1000.");
        System.out.println("You have " + maxGuesses + " guesses. Good luck!");

        while (guessesLeft > 0 && !gameWon) {
            System.out.println("\nYou have " + guessesLeft + " guesses left.");
            System.out.println("Guessed numbers: " + guessedNumbers);
            System.out.print("Please guess a number: ");

            if (scanner.hasNextInt()) {
                userGuess = scanner.nextInt();

                if (userGuess < 0 || userGuess > 1000) {
                    System.out.println("Your guess is out of range! Please guess a number between 0 and 1000.");
                    continue;
                }

                if (guessedNumbers.toString().contains(String.valueOf(userGuess))) {
                    System.out.println("You have already guessed that number.");
                    continue;
                }

                guessedNumbers.append(userGuess).append(" ");

                if (userGuess == randomNumber) {
                    gameWon = true;
                    System.out.println("Hurray! You guessed the correct number.");
                } else {
                    if (userGuess > randomNumber) {
                        System.out.println("Your guess is high!");
                    } else {
                        System.out.println("Your guess is low!");
                    }

                    guessesLeft--;
                }
            } else {
                System.out.println("Invalid input! Please enter a valid number.");
                scanner.next();
            }
        }

        if (!gameWon) {
            System.out.println("Sorry! You've run out of guesses. The correct number was " + randomNumber);
        }

        scanner.close();
    }
}
