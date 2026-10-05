package SharQL;

import java.util.List;
import java.util.Optional;
import AST.*;

/**
 * Parses SharQL tokens into the provided AST structure.
 */
public class SharQLParser {
    private TokenManager tokenManager;

    /**
     * Creates a SharQL parser using the given list of tokens.
     *
     * @param tokens The tokens to parse.
     */
    public SharQLParser(List<Token> tokens) {
        this.tokenManager = new TokenManager(tokens);
    }

    /**
     * Prof. gave us this bit for the findOne test to work.
     *
     * @return The parsed findOne AST node.
     * @throws SyntaxErrorException If the input can't be parsed.
     */
    public findOne parser1Test() throws SyntaxErrorException {
        return findOne().orElseThrow();
    }

    /**
     * Parses a FINDONE expression and its associated comparisons.
     *
     * @return An Optional containing the parsed FINDONE node, or empty if the next token does not begin a FINDONE expression.
     * @throws SyntaxErrorException If a required piece of FINDONE is missing.
     */
    private Optional<findOne> findOne() throws SyntaxErrorException {
        if(tokenManager.matchAndRemove(Token.TokenTypes.FINDONE).isEmpty()){
            return Optional.empty();
        }

        findOne retain = new findOne();

        if(tokenManager.matchAndRemove(Token.TokenTypes.OPENPAREN).isEmpty()){
            throw new SyntaxErrorException("Expected open parenthesis after findOne", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        Optional<compare> firstComparison = compare();

        if(firstComparison.isEmpty()){
            throw new SyntaxErrorException("Expected first comparison", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        retain.compare.add(firstComparison.get());

        while(tokenManager.matchAndRemove(Token.TokenTypes.COMMA).isPresent()){
            Optional<compare> secondComparison = compare();

            if(secondComparison.isEmpty()){
                throw new SyntaxErrorException("Expected second comparison", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
            }
            retain.compare.add(secondComparison.get());
        }

        if(tokenManager.matchAndRemove(Token.TokenTypes.CLOSEPAREN).isEmpty()){
            throw new SyntaxErrorException("Expected closed parenthesis after findOne", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        return Optional.of(retain);
    }

    /**
     * Parses a comparison string of tokens that have an: identifier, comparison operand, and either a number, string literal, or identifier.
     *
     * @return An Optional containing the parsed comparison.
     * @throws SyntaxErrorException If a required piece of the comparison is missing.
     */
    private Optional<compare> compare() throws SyntaxErrorException {
        Optional<Token> left = tokenManager.matchAndRemove(Token.TokenTypes.IDENTIFIER);

        if(left.isEmpty()){
            throw new SyntaxErrorException("Expected identifier", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        String leftValue = left.get().Value.orElseThrow();

        compareOp operator;

        if(tokenManager.matchAndRemove(Token.TokenTypes.EQUAL).isPresent()){
            operator = compareOp.equal;
        }else if(tokenManager.matchAndRemove(Token.TokenTypes.NOTEQUAL).isPresent()){
            operator = compareOp.notequal;
        }else if(tokenManager.matchAndRemove(Token.TokenTypes.LESSTHAN).isPresent()){
            operator = compareOp.lessthan;
        }else if(tokenManager.matchAndRemove(Token.TokenTypes.GREATERTHAN).isPresent()){
            operator = compareOp.greaterthan;
        }else if(tokenManager.matchAndRemove(Token.TokenTypes.LESSTHANEQUAL).isPresent()){
            operator = compareOp.lessthanequal;
        }else if(tokenManager.matchAndRemove(Token.TokenTypes.GREATERTHANEQUAL).isPresent()){
            operator = compareOp.greaterthanequal;
        }else{
            throw new SyntaxErrorException("Expected comparison operand", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        compare retain = new compare(leftValue, operator);

        Optional<Token> number = tokenManager.matchAndRemove(Token.TokenTypes.NUMBER);
        if(number.isPresent()){
            retain.NUMBER = Optional.of(number.get().Value.orElseThrow());
            return Optional.of(retain);
        }

        Optional<Token> string = tokenManager.matchAndRemove(Token.TokenTypes.STRINGLITERAL);
        if(string.isPresent()){
            retain.STRINGLITERAL = Optional.of(string.get().Value.orElseThrow());
            return Optional.of(retain);
        }

        Optional<Token> identifier = tokenManager.matchAndRemove(Token.TokenTypes.IDENTIFIER);
        if(identifier.isPresent()){
            retain.IDENTIFIER = Optional.of(identifier.get().Value.orElseThrow());
            return Optional.of(retain);
        }

        throw new SyntaxErrorException("Expected identifier", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
    }
}
//This is a certified ANTI-AI Kyle Leahy program. #BloodSweatAndTears