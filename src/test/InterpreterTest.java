package test;
import SharQL.*;
import SharQL.Interpreter.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;


public class InterpreterTest {
    private void runCommand(String command) throws Exception{
        var tokens = new Lexer(command).Lex();
        var top = new SharQLParser(tokens).sharQL().orElseThrow();
        new Interpreter().run(top);
    }

    private String runAndCapture(String command) throws Exception {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            runCommand(command);
        } finally {
            System.setOut(original);
        }
        return buffer.toString().replace("\r\n", "\n");   // Windows line endings
    }

    private final String campus =
            "create table building\n" + "    string name\n" + "    wholeNumber floors\n" + "\n" +
                    "create table room\n" + "    wholeNumber number\n" + "    building inBuilding\n" + "\n" +
                    "insert building\n" + "    \"Harlow Hall\", 4\n" + "\n" +
                    "insert building\n" + "    \"Merrick Hall\", 2\n" + "\n" +
                    "insert room\n" + "    101, findOne(name = \"Harlow Hall\")\n" + "\n" +
                    "insert room\n" + "    205, findOne(name = \"Merrick Hall\")\n" + "\n";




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

    @Test
    public void fromWithWhereAndTraversal() throws Exception {
        var code = campus +
                "from room\n" + "    where number = 101\n" + "    return number, inBuilding.name, inBuilding.floors\n";
        Assertions.assertEquals("101 | Harlow Hall | 4 | \n", runAndCapture(code));
    }

    @Test
    public void fromNoWherePrintsAllRows() throws Exception {
        var code = campus +
                "from room\n" + "    return number, inBuilding.name\n";
        Assertions.assertEquals("101 | Harlow Hall | \n205 | Merrick Hall | \n", runAndCapture(code));
    }

    @Test
    public void fromNoReturnPrintsEverything() throws Exception {
        var code = campus +
                "from building\n" + "    where floors > 3\n";
        Assertions.assertEquals("Harlow Hall | 4 | \n", runAndCapture(code));
    }
}
