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
    private int indentLevel = 0;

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
        //System.out.println("readWord produced: [" + wordString + "]");   <-- DEBUGGING
        if(keywords.containsKey(wordString)){
            return new Token(keywords.get(wordString), startLine, startCharacter);
        }else{
            return new Token(Token.TokenTypes.IDENTIFIER, startLine, startCharacter, wordString);
        }
    }

    private Token readString() throws SyntaxErrorException{
        int startLine = line;
        int startCharacter = character;
        StringBuilder string = new StringBuilder();

        textManager.getCharacter();
        while(!textManager.isAtEnd()){
            char currentCharacter = textManager.peekCharacter();

            if(currentCharacter == '"'){
                textManager.getCharacter();
                return new Token(Token.TokenTypes.STRINGLITERAL, startLine, startCharacter, string.toString());
            }else{
                string.append(textManager.getCharacter());
            }
        }
        throw new SyntaxErrorException("Unterminated string literal!", startLine, startCharacter);
    }

    private Token readNumber(){
        int startLine = line;
        int startCharacter = character;
        boolean hasDecimal = false;

        StringBuilder number = new StringBuilder();
        while(!textManager.isAtEnd()){
            char currentCharacter = textManager.peekCharacter();

            if(Character.isDigit(currentCharacter)){
                number.append(textManager.getCharacter());
            }else if(currentCharacter == '.' && !hasDecimal && Character.isDigit(textManager.peekCharacter(1))){
                //Easy handling for the decimal in a SharQL DECIMALNUMBER, also understanding decimals after a decimal
                number.append(textManager.getCharacter());
                hasDecimal = true;
            }else{break;}
        }
        String numberString = number.toString();
        return new Token(Token.TokenTypes.NUMBER, startLine, startCharacter, numberString);
    }

    private Token readPunctuation() throws SyntaxErrorException{
        int startLine = line;
        int startCharacter = character;

        char currentCharacter = textManager.peekCharacter();

        switch(currentCharacter){
            case '(':
                textManager.getCharacter();
                return new Token(Token.TokenTypes.OPENPAREN, startLine, startCharacter);
            case ')':
                textManager.getCharacter();
                return new Token(Token.TokenTypes.CLOSEPAREN, startLine, startCharacter);
            case ',':
                textManager.getCharacter();
                return new Token(Token.TokenTypes.COMMA, startLine, startCharacter);
            case '=':
                textManager.getCharacter();
                return new Token(Token.TokenTypes.EQUAL, startLine, startCharacter);
            case '[':
                textManager.getCharacter();
                return new Token(Token.TokenTypes.LEFTBRACE, startLine, startCharacter);
            case ']':
                textManager.getCharacter();
                return new Token(Token.TokenTypes.RIGHTBRACE, startLine, startCharacter);
            case '.':
                textManager.getCharacter();
                return new Token(Token.TokenTypes.DOT, startLine, startCharacter);

            case '<':
                textManager.getCharacter();
                if(!textManager.isAtEnd() && textManager.peekCharacter() == '='){
                    textManager.getCharacter();
                    return new Token(Token.TokenTypes.LESSTHANEQUAL, startLine, startCharacter);
                }else{
                    return  new Token(Token.TokenTypes.LESSTHAN, startLine, startCharacter);
                }

            case '>':
                textManager.getCharacter();
                if(!textManager.isAtEnd() && textManager.peekCharacter() == '='){
                    textManager.getCharacter();
                    return new Token(Token.TokenTypes.GREATERTHANEQUAL, startLine, startCharacter);
                }else{
                    return  new Token(Token.TokenTypes.GREATERTHAN, startLine, startCharacter);
                }

            case '!':
                textManager.getCharacter();
                if(!textManager.isAtEnd() && textManager.peekCharacter() == '='){
                    textManager.getCharacter();
                    return new Token(Token.TokenTypes.NOTEQUAL, startLine, startCharacter);
                }
        }
        throw new SyntaxErrorException("Invalid punctuation", startLine, startCharacter);
    }

    /**
     * Reads the input text and converts it into a list of tokens.
     * Spaces are ignored and newline characters produce (you guessed it) NEWLINE tokens.
     *
     * @return A list of tokens representing the input text.
     */
    public List<Token> Lex() throws SyntaxErrorException{

        while(!textManager.isAtEnd()){

            char currentCharacter = textManager.peekCharacter();

            if(character ==0 && currentCharacter != '\n'){
                int spaces = 0;
                while(!textManager.isAtEnd()){
                    char whiteSpace = textManager.peekCharacter();
                    if(whiteSpace == ' '){
                        textManager.getCharacter();
                        spaces++;
                    }else if(whiteSpace == '\t'){
                        textManager.getCharacter();
                        spaces += 4;
                    }else{
                        break;
                    }
                }
                if(spaces % 4 != 0){
                    throw new SyntaxErrorException("Invalid indentation", line, character);
                }
                int newIndentLevel = spaces / 4;
                while(newIndentLevel > indentLevel){
                    tokens.add(new Token(Token.TokenTypes.INDENT, line, character));
                    indentLevel++;
                }

                while(newIndentLevel < indentLevel){
                    tokens.add(new Token(Token.TokenTypes.DEDENT, line, character));
                    indentLevel--;
                }
                if(spaces > 0){
                    continue;
                }
            }

            if(Character.isLetter(currentCharacter)){
                tokens.add(readWord());

            }else if(Character.isDigit(currentCharacter)){
                tokens.add(readNumber());

            }else if(currentCharacter == ' '){
                textManager.getCharacter();

            }else if(currentCharacter == '\n'){
                int startLine = line;
                int startCharacter = character;
                textManager.getCharacter();
                tokens.add(new Token(Token.TokenTypes.NEWLINE, startLine, startCharacter));

            }else if(currentCharacter == '"'){
                tokens.add(readString());

            }else{
                tokens.add(readPunctuation());
            }
        }
        while (indentLevel > 0) {
            tokens.add(new Token(Token.TokenTypes.DEDENT, line, character));
            indentLevel--;
        }
        tokens.add(new Token(Token.TokenTypes.NEWLINE, line, character));
        return tokens;
    }
}