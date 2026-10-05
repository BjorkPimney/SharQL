package SharQL;

import java.util.List;
import java.util.Optional;

/**
 * Manages the list of tokens that the Parser is ... parsing.
 */
public class TokenManager {
    private List<Token> tokens;

    /**
     * Creates a TokenManager using the supplied token list.
     *
     * @param tokens The tokens to parse.
     */
    public TokenManager(List<Token> tokens) {
        this.tokens = tokens;
    }

    /**
     * Removes and returns the first token if it matches the specified type.
     *
     * @param type The token type to be matched.
     * @return The matching token, or Optional.empty() if the first token is non-existent, or doesn't match.
     */
    public Optional<Token> matchAndRemove(Token.TokenTypes type) {
        if(tokens.isEmpty()){
            return Optional.empty();
        }
        if(tokens.get(0).Type == type) {
            return Optional.of(tokens.remove(0));
        }

        return Optional.empty();
    }

    /**
     * Returns a token at the specified position without removing it. Only ... a peek.
     *
     * @param index The position of the peeked token.
     * @return The token's index, or Optional.empty() if the index is outside the token list.
     */
    public Optional<Token> Peek(int index) {
        if(index < 0 || index >= tokens.size()){
            return Optional.empty();
        }
        return Optional.of(tokens.get(index));
    }

    /**
     * Checks whether the first two tokens match the given token types
     *
     * @param first The expected token type of the first token.
     * @param second The expected token type of the second token.
     * @return True if both tokens exist and match the given tokens.
     */
    public boolean nextTwoTokensMatch(Token.TokenTypes first, Token.TokenTypes second){
        if(tokens.size() < 2){//Check if there is even 2 tokens to check.
            return false;
        }
        return tokens.get(0).Type == first && tokens.get(1).Type == second;
    }

    /**
     * Gets the current line of the current token.
     *
     * @return The line number of the first token.
     */
    public int getCurrentLine(){
        return tokens.get(0).LineNumber; //These were defined in the token class so this is very easy
    }

    /**
     * Gets the current column number of the current token.
     *
     * @return The column number of the first token
     */
    public int getCurrentColumnNumber(){
        return tokens.get(0).ColumnNumber; //These were defined in the token class so this is very easy
    }

    /**
     * Requires at least one NEWLINE and removes all consecutive NEWLINE tokens
     *
     * @throws IllegalStateException If the next token is not a NEWLINE.
     */
    public void RequireNewLine() {
        if(tokens.isEmpty() || tokens.get(0).Type != Token.TokenTypes.NEWLINE){
            throw new IllegalStateException("Newline expected!");
        }
        while(!tokens.isEmpty() && tokens.get(0).Type == Token.TokenTypes.NEWLINE){
            tokens.remove(0);
        }
    }

}
