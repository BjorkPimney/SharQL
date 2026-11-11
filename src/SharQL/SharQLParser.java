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
            throw new SyntaxErrorException("Expected open parenthesis after findOne!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        Optional<compare> firstComparison = compare();

        if(firstComparison.isEmpty()){
            throw new SyntaxErrorException("Expected first comparison!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        retain.compare.add(firstComparison.get());

        while(tokenManager.matchAndRemove(Token.TokenTypes.COMMA).isPresent()){
            Optional<compare> secondComparison = compare();

            if(secondComparison.isEmpty()){
                throw new SyntaxErrorException("Expected second comparison!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
            }
            retain.compare.add(secondComparison.get());
        }

        if(tokenManager.matchAndRemove(Token.TokenTypes.CLOSEPAREN).isEmpty()){
            throw new SyntaxErrorException("Expected closed parenthesis after findOne!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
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
            throw new SyntaxErrorException("Expected identifier!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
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
            throw new SyntaxErrorException("Expected comparison operand!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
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

        Optional<findOne> find = findOne();
        if(find.isPresent()){
            retain.findOne = find;
            return Optional.of(retain);
        }

        throw new SyntaxErrorException("Expected identifier!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
    }

    /**
     * Parses a single value, which could be a number, string literal, findOne, value list, or an identifier.
     *
     * @return An Optional containing the parsed value, or if the next token is not valid -> empty.
     * @throws SyntaxErrorException If a syntax error is encountered while parsing.
     */
    private Optional<value> value() throws SyntaxErrorException {
        value retain = new value();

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

        Optional<findOne> find = findOne();
        if(find.isPresent()){
            retain.findOne = find;
            return Optional.of(retain);
        }

        Optional<valueList> list = valueList();
        if(list.isPresent()){
            retain.valueList = list;
            return Optional.of(retain);
        }

        Optional<Token> identifier = tokenManager.matchAndRemove(Token.TokenTypes.IDENTIFIER);
        if(identifier.isPresent()){
            retain.name =  Optional.of(identifier.get().Value.orElseThrow());
            return Optional.of(retain);
        }
        return Optional.empty();
    }

    /**
     * Parses a list of findOne expression.
     *
     * @return An Optional contianing the parsed value list, or empty if the next token is not an open brace.
     * @throws SyntaxErrorException If a closing brace is missing or an invalid comma is found.
     */
    private Optional<valueList> valueList() throws SyntaxErrorException {
        if(tokenManager.matchAndRemove(Token.TokenTypes.LEFTBRACE).isEmpty()){
            return Optional.empty();
        }
        valueList retain = new valueList();

        Optional<findOne> first = findOne();

        if(first.isPresent()){
            retain.findOne.add(first.get());
            while(tokenManager.matchAndRemove(Token.TokenTypes.COMMA).isPresent()){
                Optional<findOne> second = findOne();
                if(second.isEmpty()){
                    throw new SyntaxErrorException("Expected second comparison!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
                }
                retain.findOne.add(second.get());
            }
        }

        if(tokenManager.matchAndRemove(Token.TokenTypes.RIGHTBRACE).isEmpty()){
            throw new SyntaxErrorException("Expected right brace!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }
        return Optional.of(retain);
    }

    /**
     * Parses a row containing one or more values separated by commas.
     *
     * @return An Optional containing the parsed row, or empty if empty.
     * @throws SyntaxErrorException If a comma is not followed by another value, which is obviously invalid.
     */
    private Optional<values> values() throws SyntaxErrorException {
        Optional<value> first  = value();
        if(first.isEmpty()){
            return Optional.empty();
        }
        values retain = new values();
        retain.value.add(first.get());

        while(tokenManager.matchAndRemove(Token.TokenTypes.COMMA).isPresent()){
            Optional<value> second  = value();
            if(second.isEmpty()){
                throw new SyntaxErrorException("Expected second comparison!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
            }
            retain.value.add(second.get());
        }
        return Optional.of(retain);
    }

    /**
     * Parses an insert statement containing a table name and one or more indented rows of values.
     *
     * @return An Optional containing the parsed insert, or empty if INSERT is not the next token.
     * @throws SyntaxErrorException If the: tableName, NEWLINE, INDENTATION, row values, or a DEDENT is missing or invalid.
     */
    private Optional<insert> insert() throws SyntaxErrorException {
        if(tokenManager.matchAndRemove(Token.TokenTypes.INSERT).isEmpty()){
            return Optional.empty();
        }

        Optional<Token> tableName = tokenManager.matchAndRemove(Token.TokenTypes.IDENTIFIER);
        if(tableName.isEmpty()){
            throw new  SyntaxErrorException("Expected table name!", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }

        insert retain  = new insert(tableName.get().Value.orElseThrow());

        if(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isEmpty()){
            throw new SyntaxErrorException("Expected new line after the table name!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        if(tokenManager.matchAndRemove(Token.TokenTypes.INDENT).isEmpty()){
            throw new SyntaxErrorException("Expected indent before values!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        Optional<values> first = values();
        if(first.isEmpty()){
            throw new SyntaxErrorException("Expected at least one full row of values!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }
        retain.values.add(first.get());

        if(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isEmpty()){
            throw new SyntaxErrorException("Expected new line after values!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        while(true){
            Optional<values> second = values();
            if(second.isEmpty()){
                break;
            }
            retain.values.add(second.get());
            if(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isEmpty()){
                throw new SyntaxErrorException("Expected new line after values!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
            }
        }

        while(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isPresent()){
            //Consume all newline characters. This empty while is funky and I learned an interesting way to do this.
        }
        if(tokenManager.matchAndRemove(Token.TokenTypes.DEDENT).isEmpty()){
            throw new SyntaxErrorException("Expected end of the indented block for insert!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }
        return Optional.of(retain);
    }

    /**
     * Parses a delete statement containing a tableName and an indented block of values or findOne expressions.
     *
     * @return An Optional containing the parsed delete statement, or empty if DELETE is not the next token.
     * @throws SyntaxErrorException If the: tableName, NEWLINE, INDENTATION, row values, or a DEDENT is missing or invalid.
     */
    private Optional<delete> delete() throws SyntaxErrorException {
        if(tokenManager.matchAndRemove(Token.TokenTypes.DELETE).isEmpty()){
            return Optional.empty();
        }
        Optional<Token> tableName = tokenManager.matchAndRemove(Token.TokenTypes.IDENTIFIER);

        if(tableName.isEmpty()){
            throw new SyntaxErrorException("Expected table name after delete!", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }

        delete retain = new delete(tableName.get().Value.orElseThrow());

        if(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isEmpty()){
            throw new SyntaxErrorException("Expected new line after delete!", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }

        if(tokenManager.matchAndRemove(Token.TokenTypes.INDENT).isEmpty()){
            throw new SyntaxErrorException("Expected indent before contents to be deleted!", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }

        boolean characterFound = false;
        while(true){
            Optional<findOne> state = findOne();

            if(state.isPresent()){
                retain.findOne.add(state.get());
                characterFound = true;
            }else{
                Optional<values> firstRow = values();
                if(firstRow.isPresent()){
                    retain.values.add(firstRow.get());
                    characterFound = true;
                }else if(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isPresent()){
                    continue;
                }else{
                    break;
                }
            }
            if(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isEmpty()){
                throw new SyntaxErrorException("Expected newline after delete!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
            }
        }
        if(!characterFound){
            throw new SyntaxErrorException("Expected values or findONe in delete block!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        while(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isPresent()){
            //Consume all newline characters. This empty while is funky and I learned an interesting way to do this.
        }

        if(tokenManager.matchAndRemove(Token.TokenTypes.DEDENT).isEmpty()){
            throw new SyntaxErrorException("Expected end of indented delete block!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }
        return Optional.of(retain);
    }

    private Optional<type> type() throws SyntaxErrorException {

        //Enum checking loop since a type can be more than one thing.
        if(tokenManager.matchAndRemove(Token.TokenTypes.ENUM).isPresent()){
            type retain = new type(true, false);


            if(tokenManager.matchAndRemove(Token.TokenTypes.OPENPAREN).isEmpty()) {
                throw new SyntaxErrorException("Expected open parentheses!", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
            }

            do {
                Optional<Token> nextEnumName = tokenManager.matchAndRemove(Token.TokenTypes.IDENTIFIER);
                if (nextEnumName.isEmpty()) {
                    throw new SyntaxErrorException("Expected enumeration value!", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
                }
                retain.enumValue.add(nextEnumName.get().Value.orElseThrow());
            } while (tokenManager.matchAndRemove(Token.TokenTypes.COMMA).isPresent());

            if(tokenManager.matchAndRemove(Token.TokenTypes.CLOSEPAREN).isEmpty()){
                throw new SyntaxErrorException("Expected closing parentheses!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
            }
            return Optional.of(retain);
        }



        // String/WholeNumber/DecimalNumber checking statements
        if(tokenManager.matchAndRemove(Token.TokenTypes.STRING).isPresent()){
            type retain = new type(false, false);
            retain.thestring_ORwholeNumberORdecimalNumber = Optional.of(string_ORwholeNumberORdecimalNumber.string_);
            return Optional.of(retain);
        }
        if(tokenManager.matchAndRemove(Token.TokenTypes.WHOLENUMBER).isPresent()){
            type retain = new type(false, false);
            retain.thestring_ORwholeNumberORdecimalNumber = Optional.of(string_ORwholeNumberORdecimalNumber.wholeNumber);
            return Optional.of(retain);
        }
        if(tokenManager.matchAndRemove(Token.TokenTypes.DECIMALNUMBER).isPresent()){
            type retain = new type(false, false);
            retain.thestring_ORwholeNumberORdecimalNumber = Optional.of(string_ORwholeNumberORdecimalNumber.decimalNumber);
            return Optional.of(retain);
        }


        // Checking if the syntax is correct with a proper <Identifier>
        if(tokenManager.matchAndRemove(Token.TokenTypes.LIST).isPresent()){
            type retain = new type(false, true);

            if(tokenManager.matchAndRemove(Token.TokenTypes.LESSTHAN).isEmpty()){
                throw new SyntaxErrorException("Expected '<>' syntax!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
            }

            Optional<Token> listTable = tokenManager.matchAndRemove(Token.TokenTypes.IDENTIFIER);

            if(listTable.isEmpty()){
                throw new SyntaxErrorException("Expected identifier in between '<>' !", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
            }
            retain.tableName.add(listTable.get().Value.orElseThrow());

            if(tokenManager.matchAndRemove(Token.TokenTypes.GREATERTHAN).isEmpty()){
                throw new SyntaxErrorException("Expected '<>' syntax!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
            }
            return Optional.of(retain);
        }



        Optional<Token> tableName = tokenManager.matchAndRemove(Token.TokenTypes.IDENTIFIER);
        if(tableName.isPresent()){
            type retain = new type(false, false);
            retain.tableName.add(tableName.get().Value.orElseThrow());
            return Optional.of(retain);
        }

        return Optional.empty();
    }

    private Optional<field> field() throws SyntaxErrorException {
        Optional<type> fieldType = type();

        if(fieldType.isEmpty()){
            return Optional.empty();
        }

        Optional<Token> fieldName = tokenManager.matchAndRemove(Token.TokenTypes.IDENTIFIER);
        if(fieldName.isEmpty()){
            throw new SyntaxErrorException("Expected field name!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }
        return Optional.of(new field(fieldType.get(), fieldName.get().Value.orElseThrow()));
    }

    private Optional<create> create() throws SyntaxErrorException {
        if(tokenManager.matchAndRemove(Token.TokenTypes.CREATE).isEmpty()){
            return Optional.empty();
        }

        if(tokenManager.matchAndRemove(Token.TokenTypes.TABLE).isEmpty()){
            throw new SyntaxErrorException("Expected TABLE after create!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        Optional<Token> tableName = tokenManager.matchAndRemove(Token.TokenTypes.IDENTIFIER);
        if(tableName.isEmpty()){
            throw new SyntaxErrorException("Expected table name after TABLE!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        create retain = new create(tableName.get().Value.orElseThrow());

        if(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isEmpty()){
            throw new SyntaxErrorException("Expected new line after table name!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }
        if(tokenManager.matchAndRemove(Token.TokenTypes.INDENT).isEmpty()){
            throw new SyntaxErrorException("Expected indent before fields!",  tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        Optional<field> first = field();
        if(first.isEmpty()){
            throw new SyntaxErrorException("Expected at least one field!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }
        retain.field.add(first.get());

        if(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isEmpty()){
            throw new SyntaxErrorException("Expected new line after field!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        while(true){
            Optional<field> second = field();
            if(second.isEmpty()){
                break;
            }
            retain.field.add(second.get());
            if(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isEmpty()){
                throw new SyntaxErrorException("Expected newline after field!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
            }
        }

        while(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isPresent()){
            //Slick while loop to eat all NEWLINE characters.
        }

        if(tokenManager.matchAndRemove(Token.TokenTypes.DEDENT).isEmpty()){
            throw new SyntaxErrorException("Expected end of indented create block!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        return Optional.of(retain);
    }

    private Optional<where> where() throws SyntaxErrorException {
        if(tokenManager.matchAndRemove(Token.TokenTypes.WHERE).isEmpty()){
            return Optional.empty();
        }

        where retain = new where();

        Optional<compare> firstComparison = compare();

        if(firstComparison.isEmpty()){
            throw new SyntaxErrorException("Expected first comparison!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        retain.compare.add(firstComparison.get());

        while(tokenManager.matchAndRemove(Token.TokenTypes.COMMA).isPresent()){
            Optional<compare> secondComparison = compare();

            if(secondComparison.isEmpty()){
                throw new SyntaxErrorException("Expected second comparison!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
            }
            retain.compare.add(secondComparison.get());
        }

        return Optional.of(retain);
    }

    private Optional<returnName> returnName() throws SyntaxErrorException {
        Optional<Token> first = tokenManager.matchAndRemove(Token.TokenTypes.IDENTIFIER);

        if(first.isEmpty()){
            throw new SyntaxErrorException("Expected name after return!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }
        returnName retain = new returnName(first.get().Value.orElseThrow());

        while(tokenManager.matchAndRemove(Token.TokenTypes.DOT).isPresent()){
            Optional<Token> second = tokenManager.matchAndRemove(Token.TokenTypes.IDENTIFIER);

            if(second.isEmpty()){
                throw new SyntaxErrorException("Expected name after '.' !", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
            }
            retain.field.add(second.get().Value.orElseThrow());
        }

        return Optional.of(retain);
    }

    private Optional<return_> returnStatement() throws SyntaxErrorException {
        if(tokenManager.matchAndRemove(Token.TokenTypes.RETURN).isEmpty()){
            return Optional.empty();
        }

        return_ retain = new return_();
        Optional<returnName> firstReturn = returnName();

        if(firstReturn.isEmpty()){
            throw new SyntaxErrorException("Expected first return!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }
        retain.returnName.add(firstReturn.get());

        while(tokenManager.matchAndRemove(Token.TokenTypes.COMMA).isPresent()){
            Optional<returnName> secondReturn = returnName();

            if(secondReturn.isEmpty()){
                throw new SyntaxErrorException("Expected return name after comma!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
            }
            retain.returnName.add(secondReturn.get());
        }
        return Optional.of(retain);
    }

    private Optional<from> from() throws SyntaxErrorException {
        if (tokenManager.matchAndRemove(Token.TokenTypes.FROM).isEmpty()) {
            return Optional.empty();
        }
        Optional<Token> tableName = tokenManager.matchAndRemove(Token.TokenTypes.IDENTIFIER);
        if(tableName.isEmpty()){
            throw new SyntaxErrorException("Expected table name after from!", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
        from retain = new from(tableName.get().Value.orElseThrow());

        if(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isEmpty()){
            throw new SyntaxErrorException("Expected new line after from!", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }

        if(tokenManager.matchAndRemove(Token.TokenTypes.INDENT).isEmpty()){
            throw new SyntaxErrorException("Expected indent before contents to be requested!", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }

        retain.where = where();

        tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE);
        retain.return_ = returnStatement();

        while(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isPresent()){
            //Consume all newline characters. This new technique was used in sharQL.
        }

        if(tokenManager.matchAndRemove(Token.TokenTypes.DEDENT).isEmpty()){
            throw new SyntaxErrorException("Expected end of the indented block!", tokenManager.getCurrentLine(),  tokenManager.getCurrentColumnNumber());
        }

        return Optional.of(retain);
    }

    /**
     * Parses a single statement by attempting to parse an insert or delete instruction.
     *
     * @return An Optional containing the parsed statement, or empty if insert or delete is NOT the next token.
     * @throws SyntaxErrorException If there's invalid syntax in the statement.
     */
    private Optional<statement>  statement() throws SyntaxErrorException {
        statement retain = new statement();

        Optional<create> createStatement = create();
        if(createStatement.isPresent()){
            retain.create = createStatement;
            return Optional.of(retain);
        }

        Optional<insert> insertStatement = insert();
        if(insertStatement.isPresent()){
            retain.insert = insertStatement;
            return Optional.of(retain);
        }

        Optional<delete> deleteStatement = delete();
        if(deleteStatement.isPresent()){
            retain.delete = deleteStatement;
            return Optional.of(retain);
        }

        Optional<from> fromStatement = from();
        if(fromStatement.isPresent()){
            retain.from = fromStatement;
            return Optional.of(retain);
        }

        return Optional.empty();
    }

    /**
     * Parses a SharQL program containing one or more statements, skipping all NEWLINES / blank space in between the statements.
     *
     * @return An Optional containing the parsed SharQL program/instructions, or empty if there's nothing to parse.
     * @throws SyntaxErrorException If there's invalid syntax in the statement.
     */
    public Optional<sharQL> sharQL() throws SyntaxErrorException {
        sharQL retain = new sharQL();

        while(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isPresent()){
            //Consume all newline characters. This empty while is funky and I learned an interesting way to do this.
        }

        Optional<statement> first = statement();
        if(first.isEmpty()){
            return Optional.empty();
        }

        retain.statement.add(first.get());

        while(true) {

            while(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isPresent()){
                //Consume
            }

            Optional<statement> second = statement();
            if(second.isEmpty()){
                break;
            }
            retain.statement.add(second.get());
        }
        return Optional.of(retain);
    }

}
//This is a certified ANTI-AI Kyle Leahy program. #BloodSweatAndTears
//There's a time and place, but code generation is lame.