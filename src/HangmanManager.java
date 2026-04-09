/*  Student information for assignment:
 *
 *  On my honor, Bridget Broyles, this programming assignment is my own work
 *  and I have not provided this code to any other student.
 *
 *  Name: Bridget Broyles
 *  email address: bridgetcb2@gmail.com
 *  UTEID: bcb3384
 *  Section 5 digit ID: 50740
 *  Grader name: Namish
 *  Number of slip days used on this assignment: 
 */

import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.ArrayList;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.HashMap;

/**
 * Manages the details of EvilHangman. This class keeps tracks of the possible
 * words from a dictionary during rounds of hangman, based on guesses so far.
 *
 */
public class HangmanManager {
    private int guessesLeft;
    private Set<String> originalWords;
    private Set<String> currentWords;
    private String currentPattern;
    private Set<Character> guessedLetters;
    private HangmanDifficulty difficulty;
    private boolean debug;

    /**
     * Create a new HangmanManager from the provided set of words and phrases. pre:
     * words != null, words.size() > 0
     *
     * @param words   A set with the words for this instance of Hangman.
     * @param debugOn true if we should print out debugging to System.out.
     */
    public HangmanManager(Set<String> words, boolean debugOn) {
        if (words == null || words.size() <= 0) {
            throw new IllegalArgumentException("Words must not be null "
                    + "and size must be > 0");
        }
        originalWords = new HashSet<>(words);
        debug = debugOn;
    }

    /**
     * Create a new HangmanManager from the provided set of words and phrases.
     * Debugging is off. pre: words != null, words.size() > 0
     *
     * @param words A set with the words for this instance of Hangman.
     */
    public HangmanManager(Set<String> words) {
        this(words, false);
    }

    /**
     * Get the number of words in this HangmanManager of the given length. pre: none
     *
     * @param length The given length to check.
     * @return the number of words in the original Dictionary with the given length
     */
    public int numWords(int length) {
        int count = 0;
        for (String word : originalWords) {
            if (word.length() == length) {
                count++;
            }
        }
        return count;
    }

    /**
     * Get for a new round of Hangman. Think of a round as a complete game of
     * Hangman.
     *
     * @param wordLen    the length of the word to pick this time. numWords(wordLen)
     *                   > 0
     * @param numGuesses the number of wrong guesses before the player loses the
     *                   round. numGuesses >= 1
     * @param diff       The difficulty for this round.
     */
    public void prepForRound(int wordLen, int numGuesses, HangmanDifficulty diff) {
        if (wordLen <= 0 || numGuesses <= 0) {
            throw new IllegalArgumentException(
                    "Word length and number of guesses must be greater than 0");
        }
        guessesLeft = numGuesses;
        difficulty = diff;
        currentWords = new HashSet<String>();
        for (String word : originalWords) {
            if (word.length() == wordLen) {
                currentWords.add(word);
            }
        }
        if (currentWords.isEmpty()) {
            throw new IllegalArgumentException(
                    "No words found with the specified length: " + wordLen);
        }
        StringBuilder patternBuilder = new StringBuilder();
        for (int i = 0; i < wordLen; i++) {
            patternBuilder.append('-');
        }
        currentPattern = patternBuilder.toString();
        guessedLetters = new TreeSet<>();

        if (debug) {
            System.out.println("DEBUG: New round prepared with word length " + wordLen +
                    ", " + numGuesses + " guesses allowed, difficulty " + diff);
            System.out.println("DEBUG: Active words: " + currentWords);
            System.out.println("DEBUG: Current pattern: " + currentPattern);
        }
    }

    /**
     * The number of words still possible (live) based on the guesses so far.
     * Guesses will eliminate possible words.
     *
     * @return the number of words that are still possibilities based on the
     *         original dictionary and the guesses so far.
     */
    public int numWordsCurrent() {
        return currentWords.size();
    }

    /**
     * Get the number of wrong guesses the user has left in this round (game) of
     * Hangman.
     *
     * @return the number of wrong guesses the user has left in this round (game) of
     *         Hangman.
     */
    public int getGuessesLeft() {
        return guessesLeft;
    }

    /**
     * Return a String that contains the letters the user has guessed so far during
     * this round. The characters in the String are in alphabetical order. The
     * String is in the form [let1, let2, let3, ... letN]. For example: [a, c, e, s,
     * t, z]
     *
     * @return a String that contains the letters the user has guessed so far during
     *         this round.
     */
    public String getGuessesMade() {
        return guessedLetters.toString();
    }

    /**
     * Check the status of a character.
     *
     * @param guess The characater to check.
     * @return true if guess has been used or guessed this round of Hangman, false
     *         otherwise.
     */
    public boolean alreadyGuessed(char guess) {
        return guessedLetters.contains(Character.toLowerCase(guess));
    }

    /**
     * Get the current pattern. The pattern contains '-''s for unrevealed (or
     * guessed) characters and the actual character for "correctly guessed"
     * characters.
     *
     * @return the current pattern.
     */
    public String getPattern() {
        return currentPattern;
    }

    /**
     * Update the game status (pattern, wrong guesses, word list), based on the
     * given guess.
     *
     * @param guess pre: !alreadyGuessed(ch), the current guessed character
     * @return return a tree map with the resulting patterns and the number of words
     *         in each of the new patterns. The return value is for testing and
     *         debugging purposes.
     */
    public TreeMap<String, Integer> makeGuess(char guess) {
        guess = Character.toLowerCase(guess);
        if (alreadyGuessed(guess)) {
            throw new IllegalArgumentException("Already guessed that letter");
        }
        guessedLetters.add(guess);

        Map<String, ArrayList<String>> families = splitWords(guess);
        TreeMap<String, Integer> debugMap = new TreeMap<>();

        for (String pattern : families.keySet()) {
            debugMap.put(pattern, families.get(pattern).size());

        }

        String bestPattern = selectBestPattern(families, guess, guessedLetters.size(), difficulty);
        ArrayList<String> bestFamily = families.get(bestPattern);

        if (debug) {
            System.out.println("DEBUG: Families map: " + debugMap);
            System.out.println("DEBUG: Chosen family: " + bestPattern + " with " +
                    bestFamily.size() + " words.");
        }

        if (bestPattern.equals(currentPattern)) {
            guessesLeft--;
        }
        currentPattern = bestPattern;
        currentWords = new HashSet<>(bestFamily);
        return debugMap;
    }

    /**
     * Splits the current set of words into families based on the given guess. Each
     * family is represented by a pattern string where the positions of the guessed
     * character are revealed and other positions remain as they were in the current
     * pattern.
     *
     * @param guess the character guessed by the user.
     * @return a Map where each key is a pattern and each value is an ArrayList of
     *         words that match that pattern.
     */
    private Map<String, ArrayList<String>> splitWords(char guess) {
        Map<String, ArrayList<String>> families = new HashMap<String, ArrayList<String>>();
        for (String word : currentWords) {
            String pattern = buildPattern(word, guess);
            if (!families.containsKey(pattern)) {
                families.put(pattern, new ArrayList<String>());
            }
            families.get(pattern).add(word);
        }
        return families;
    }

    /**
     * Selects the best pattern from the list of families based on the guess count
     * and difficulty.
     * 
     * @param families   The map of patterns to their corresponding word families.
     * @param guess      The current guessed letter.
     * @param guessCount The number of guesses made so far.
     * @param difficulty The current difficulty level.
     * @return The selected pattern based on the difficulty and guess count.
     */
    private String selectBestPattern(Map<String, ArrayList<String>> families, char guess,
            int guessCount, HangmanDifficulty difficulty) {
        Map<String, Integer> patternOccurrences = new HashMap<>();
        for (String pattern : families.keySet()) {
            patternOccurrences.put(pattern, countOccurrences(pattern, guess));
        }

        String bestPattern = null;
        String secondBestPattern = null;

        for (String pattern : families.keySet()) {
            if (bestPattern == null
                    || isBetterPattern(pattern, bestPattern, patternOccurrences, families)) {
                secondBestPattern = bestPattern;
                bestPattern = pattern;
            } else if (secondBestPattern == null
                    || isBetterPattern(pattern, secondBestPattern, patternOccurrences, families)) {
                secondBestPattern = pattern;
            }
        }

        if (difficulty == HangmanDifficulty.HARD) {
            return bestPattern;
        }

        if (difficulty == HangmanDifficulty.MEDIUM) {
            return (guessCount % 4 == 0 && secondBestPattern != null) ? secondBestPattern
                    : bestPattern;
        }

        return (difficulty == HangmanDifficulty.EASY && guessCount % 2 == 0
                && secondBestPattern != null) ? secondBestPattern : bestPattern;
    }

    /**
     * Determines whether a given pattern is better than the best pattern based on
     * the family size, occurrences of the guessed letter, and lexicographical
     * order.
     * 
     * @param pattern            The pattern to be compared.
     * @param bestPattern        The current best pattern.
     * @param patternOccurrences A map of patterns to their occurrences of the
     *                           guessed letter.
     * @param families           The map of patterns to their corresponding word
     *                           families.
     * @return true if the pattern is better than the best pattern, false otherwise.
     */
    private boolean isBetterPattern(String pattern, String bestPattern,
            Map<String, Integer> patternOccurrences, Map<String, ArrayList<String>> families) {
        int bestCount = families.get(bestPattern).size();
        int curCount = families.get(pattern).size();
        int bestOccurrences = patternOccurrences.get(bestPattern);
        int curOccurrences = patternOccurrences.get(pattern);

        return curCount > bestCount ||
                (curCount == bestCount &&
                        (curOccurrences < bestOccurrences ||
                                (curOccurrences == bestOccurrences
                                        && pattern.compareTo(bestPattern) < 0)));
    }

    /**
     * Builds a new pattern for the specified word based on the current guess. If
     * the character at a given position in the word matches the guess, that
     * position in the pattern is updated with the guessed character; otherwise, the
     * character from the current pattern is retained.
     *
     * @param word  the word for which to build the new pattern.
     * @param guess the character that was guessed.
     * @return the new pattern string for the word.
     */
    private String buildPattern(String word, char guess) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < word.length(); i++) {
            if (word.charAt(i) == guess) {
                sb.append(guess);
            } else {
                sb.append(currentPattern.charAt(i));
            }
        }
        return sb.toString();
    }

    /**
     * Counts the number of occurrences of the guessed character in the provided
     * pattern.
     *
     * @param pattern the pattern string in which to count occurrences.
     * @param guess   the character to count.
     * @return the number of times the guessed character appears in the pattern.
     */
    private int countOccurrences(String pattern, char guess) {
        int count = 0;
        for (int i = 0; i < pattern.length(); i++) {
            if (pattern.charAt(i) == guess) {
                count++;
            }
        }
        return count;
    }

    /**
     * Return the secret word this HangmanManager finally ended up picking for this
     * round. If there are multiple possible words left one is selected at random.
     * pre: numWordsCurrent() > 0
     *
     * @return the secret word the manager picked.
     */
    public String getSecretWord() {
        if (numWordsCurrent() <= 0) {
            throw new IllegalStateException("No words left in the active list.");
        }
        ArrayList<String> wordList = new ArrayList<String>(currentWords);
        int index = (int) (Math.random() * numWordsCurrent());
        return wordList.get(index);
    }
}