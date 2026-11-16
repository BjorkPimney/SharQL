package SharQL.Interpreter;
import java.util.ArrayList;
import java.util.HashMap;

public class Schema {
    private ArrayList<SchemaEntry> entries = new ArrayList<>();
    private HashMap<String, Integer> indexByName = new HashMap<>();

    public void addColumn(SchemaEntry entry){
        if(indexByName.containsKey(entry.name)){
            throw new RuntimeException("Duplicate column name found!");
        }else{
            indexByName.put(entry.name, entries.size());
            entries.add(entry);
        }
    }

    public int getIndex(String name){
        if(indexByName.containsKey(name)){
            return indexByName.get(name);
        }else{
            throw new RuntimeException("Column name not found!");
        }
    }

    public SchemaEntry getEntry(int index){
        return entries.get(index);
    }

    public int size(){
        return entries.size();
    }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();
        for(SchemaEntry entry : entries){
            sb.append(entry.toString()).append("\n");
        }
        return sb.toString();
    }

    public InterpreterDataType[] createEmptyRow(){
        InterpreterDataType[] row = new InterpreterDataType[entries.size()];

        for(int i = 0; i < entries.size(); i++){
            SchemaEntry entry = entries.get(i);
            switch(entry.type){
                case WHOLENUMBER -> row[i] = new WholeNumberIDT();
                case DECIMALNUMBER -> row[i] = new DecimalNumberIDT();
                case STRING, ENUM -> row[i] = new StringIDT();
                //case ENUM -> row[i] = new StringIDT();
                case REFERENCE -> row[i] = new TableReferenceIDT();
                case LIST -> row[i] = new TableReferencesIDT();
            }
        }
        return row;
    }

}