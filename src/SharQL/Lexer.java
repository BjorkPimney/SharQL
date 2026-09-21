package SharQL;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lexer reads SharQL source code and converts it into a list of tokens.
 */
public class Lexer {
    int line = 0;
    int character = 0;
    /**
     * TextManager is responsible for keeping track of current position, current and next char.
     */
    private class TextManager {
        final String text;
        int position;

        /**
         * Create a TextManager for the text that was given.
         * @param text The text given to be processed.
         */
        public TextManager(String text) {
            this.text = text;
            this.position = 0;
        }

        /**
         * Determines whether the string has been fully read or not, by using the string's length.
         * @return True if the current position has reached the end of the string, or gone past it.
         */
        public boolean isAtEnd(){
            return position >= text.length();
        }

        /**
         *gets the current character and advances the position by 1.
         *
         * @return The current character.
         */
        public char getCharacter() {
            char currentCharacter = text.charAt(position++);

            if(currentCharacter == '\n'){
                line++;
                character = 0;
            }else{
                character++;
            }
            return currentCharacter;
        }

        /**
         * Simply looks at the current character without advancing
         *
         * @return The current character.
         */
        public char peekCharacter() {
            return text.charAt(position);
        }

        /**
         * Looks ahead a specified number of string positions without advancing it.
         *
         * @param distance The number of string positions to advance.
         *
         * @return The character at that string position.
         */
        public char peekCharacter(int distance) {
            return text.charAt(position + distance);
        }
    }

    private TextManager textManager;
    private List<Token> tokens;
    private Map<String, Token.TokenTypes> keywords;

    /**
     * Creates a Lexer for the given SharQL source code.
     *
     * @param text The SharQL source code to intake.
     */
    public Lexer(String text){
        this.textManager = new TextManager(text);
        this.tokens = new ArrayList<>();
        this.keywords = new HashMap<>();

        keywords.put("create", Token.TokenTypes.CREATE);
        keywords.put("table", Token.TokenTypes.TABLE);
        keywords.put("insert", Token.TokenTypes.INSERT);
        keywords.put("delete", Token.TokenTypes.DELETE);
        keywords.put("from", Token.TokenTypes.FROM);
        keywords.put("where", Token.TokenTypes.WHERE);
        keywords.put("return", Token.TokenTypes.RETURN);
        keywords.put("findOne", Token.TokenTypes.FINDONE);
        keywords.put("wholeNumber", Token.TokenTypes.WHOLENUMBER);
        keywords.put("decimalNumber", Token.TokenTypes.DECIMALNUMBER);
        keywords.put("string", Token.TokenTypes.STRING);
        keywords.put("enum", Token.TokenTypes.ENUM);
        keywords.put("list", Token.TokenTypes.LIST);
    }

    /**
     * As the name implies, it reads a 'word' from the current position of input.
     * A word can quite literally be any combination of numbers and letters, as long as it starts with a letter.
     *
     * @return A keyword token if the input is detected as a keyword.
     */
    private Token readWord(){
        int startLine = line;
        int startCharacter = character;

        StringBuilder word = new StringBuilder();

        while(!textManager.isAtEnd()){
            char currentCharacter = textManager.peekCharacter();

            if(Character.isLetterOrDigit(currentCharacter)){
                word.append(textManager.getCharacter());
            }else{break;}
        }

        String wordString = word.toString();

        if(keywords.containsKey(wordString)){
            return new Token(keywords.get(wordString), startLine, startCharacter);
        }else{
            return new Token(Token.TokenTypes.IDENTIFIER, startLine, startCharacter, wordString);
        }
    }

    /**
     * Reads the input text and converts it into a list of tokens.
     * Spaces are ignored and newline characters produce (you guessed it) NEWLINE tokens.
     *
     * @return A list of tokens representing the input text.
     */
    public List<Token> Lex(){

        while(!textManager.isAtEnd()){

            char currentCharacter = textManager.peekCharacter();

            if(Character.isLetter(currentCharacter)){
                tokens.add(readWord());

            }else if(currentCharacter == ' '){
                textManager.getCharacter();

            }else if(currentCharacter == '\n'){
                int startLine = line;
                int startCharacter = character;

                textManager.getCharacter();
                tokens.add(new Token(Token.TokenTypes.NEWLINE, startLine, startCharacter));
            }
        }
        return tokens;
    }
}