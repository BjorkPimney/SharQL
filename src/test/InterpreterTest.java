package test;
import SharQL.*;
import SharQL.Interpreter.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class InterpreterTest {
    private void runCommand(String command) throws Exception{
        var tokens = new Lexer(command).Lex();
        var top = new SharQLParser(tokens).sharQL().orElseThrow();
        new Interpreter().run(top);
    }

    @Test
    public void createsAllTables() throws Exception{
        var code =
                "create table university\n" + "    string name\n" + "    string city\n" + "\n" +
                "create table college\n" + "    string name\n" + "    university underUniversity\n" + "\n" +
                "create table course\n" + "    string name\n" + "    wholeNumber credits\n" + "    college collegeUnder\n" + "\n" +
                "create table professor\n" + "    wholeNumber office\n" + "    string name\n" + "    decimalNumber salary\n" + "    list<course> course\n" + "\n" +
                "create table advisor\n" + "    string name\n" + "    enum(general, major) advisorType\n";
        runCommand(code);      // passes if nothing throws; read the printed schemas
    }

    @Test
    public void duplicateTableThrows() {
        var code = "create table dorm\n" + "    string name\n" + "\n" + "create table dorm\n" + "    string name\n";
        Assertions.assertThrows(RuntimeException.class, () -> runCommand(code));
    }

    @Test
    public void duplicateColumnThrows() {
        var code = "create table dorm\n" + "    string name\n" + "    string name\n";
        Assertions.assertThrows(RuntimeException.class, () -> runCommand(code));
    }

    @Test
    public void unknownReferenceThrows() {
        var code = "create table student\n" + "    dorm theirDorm\n";
        Assertions.assertThrows(RuntimeException.class, () -> runCommand(code));
    }

    @Test
    public void insertionTest(){
        var code = "create table student\n" + "    string fName\n" + "    string lName\n" + "\n" +
                   "insert student\n" + "    \"Kyle\", \"Leahy\"\n";
        Assertions.assertDoesNotThrow(() -> runCommand(code));
    }
}
