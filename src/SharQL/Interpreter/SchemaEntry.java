package SharQL.Interpreter;

import java.util.ArrayList;
import java.util.List;

public class SchemaEntry {
    String name;
    ColumnType type;
    ArrayList<String> enumValues;
    String targetTable;
    public SchemaEntry(String name, ColumnType type, List<String> enumValues, String targetTable) {
        this.name = name;
        this.type = type;
        this.targetTable = targetTable;
        if(enumValues == null) {
            this.enumValues = new ArrayList<>();
        }else{
            this.enumValues =  new ArrayList<>(enumValues);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(name).append(": ").append(type);

        if(type == ColumnType.ENUM){
            sb.append(" ").append(enumValues);
        }
        if(type == ColumnType.LIST || type == ColumnType.REFERENCE){
            sb.append(" ").append(targetTable);
        }

        return sb.toString();
    }
}