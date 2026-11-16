package SharQL.Interpreter;
import AST.*;
import java.util.HashMap;

public class Interpreter {
    private HashMap<String, Table> tables = new HashMap<>();
    private SchemaEntry toSchemaEntry(field f){
        if(f.type.enum_){
            return new SchemaEntry(f.name, ColumnType.ENUM, f.type.enumValue, null);
        }else if(f.type.list){
            return new SchemaEntry(f.name, ColumnType.LIST, null, f.type.tableName.getFirst());
        }else if(f.type.thestring_ORwholeNumberORdecimalNumber.isPresent()){
            switch(f.type.thestring_ORwholeNumberORdecimalNumber.get()){
                case string_ -> {
                    return new SchemaEntry(f.name, ColumnType.STRING, null, null);
                }
                case wholeNumber -> {
                    return new SchemaEntry(f.name, ColumnType.WHOLENUMBER, null, null);
                }
                case decimalNumber -> {
                    return new SchemaEntry(f.name, ColumnType.DECIMALNUMBER, null, null);
                }
            }
        }else{
            return new SchemaEntry(f.name, ColumnType.REFERENCE, null, f.type.tableName.getFirst());
        }
        throw new RuntimeException("Unknown type for a column presented! : " + f.name);
    }
    private void createTable(create c){
        if(tables.containsKey(c.name)){
            throw new RuntimeException("Table already exists! : " + c.name);
        }
        Schema schema = new Schema();
        for(field f : c.field){
            SchemaEntry entry = toSchemaEntry(f);
            boolean isReference = entry.type == ColumnType.REFERENCE || entry.type == ColumnType.LIST;
            boolean targetExists = c.name.equals(entry.targetTable) || tables.containsKey(entry.targetTable);
            if(isReference && !targetExists){
                throw new RuntimeException("Column: " + f.name + " references an unknown table! : " + entry.targetTable);
            }
            schema.addColumn(entry);
        }
        tables.put(c.name, new Table(c.name, schema));
    }

    public void run(sharQL program){
        for(statement s : program.statement){
            if(s.create.isPresent()){
                createTable(s.create.get());
            }else{
                throw new RuntimeException("Statement type not implemented yet! (Create is the only supported method at the moment!)");
            }
        }
        for(Table t : tables.values()){
            System.out.println(t);
        }
    }
}
