package SharQL.Interpreter;
import java.util.ArrayList;

public class Table {
    public String name;
    public Schema schema;
    public ArrayList<InterpreterDataType[]> rows = new ArrayList<>();
    public Table(String name, Schema schema) {
        this.name = name;
        this.schema = schema;
    }

    @Override
    public String toString() {
        return "Table: " + name + "\n" + schema;
    }

}
