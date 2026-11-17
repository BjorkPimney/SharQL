package SharQL.Interpreter;
import java.util.ArrayList;
import java.util.Arrays;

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
        StringBuilder sb = new StringBuilder();

        sb.append("Table: " + name).append("\n");
        sb.append("Schema: \n" + schema.toString());

        for(InterpreterDataType[] row : rows){
            sb.append(Arrays.toString(row)).append("\n");
        }

        return sb.toString();
    }

}
