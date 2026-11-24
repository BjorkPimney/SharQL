package SharQL.Interpreter;
import AST.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Optional;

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

    private int compareTwoDataItems(InterpreterDataType a, InterpreterDataType b){
        if(a instanceof WholeNumberIDT &&  b instanceof WholeNumberIDT){
            int left = ((WholeNumberIDT) a).WholeNumber;
            int right = ((WholeNumberIDT) b).WholeNumber;
            return Integer.compare(left, right);
        }
        if(a instanceof DecimalNumberIDT &&  b instanceof DecimalNumberIDT){
            double left = ((DecimalNumberIDT) a).DecimalNumber;
            double right = ((DecimalNumberIDT) b).DecimalNumber;
            return Double.compare(left, right);
        }
        if(a instanceof StringIDT &&  b instanceof StringIDT){
            String left = ((StringIDT) a).StringID;
            String right = ((StringIDT) b).StringID;
            return left.compareTo(right);
        }
        if(a instanceof TableReferenceIDT &&  b instanceof TableReferenceIDT){
            InterpreterDataType[] left = ((TableReferenceIDT) a).row;
            InterpreterDataType[] right = ((TableReferenceIDT) b).row;
            return (left == right) ? 0 : -1;
        }
        if(a instanceof TableReferencesIDT &&  b instanceof TableReferencesIDT){
            ArrayList<TableReferenceIDT> left = ((TableReferencesIDT) a).tableReferences;
            ArrayList<TableReferenceIDT> right = ((TableReferencesIDT) b).tableReferences;
            if(left.size() != right.size()){
                return -1;
            }
            for(int i = 0; i < left.size(); i++){
                if(compareTwoDataItems(left.get(i), right.get(i)) != 0){
                    return -1;
                }
            }
            return 0;
        }

        throw new RuntimeException("Cannot compare " + a + " with " + b + "!");
    }

    private InterpreterDataType makeIDT(SchemaEntry entry, Optional<String> number, Optional<String> str, Optional<String> word){
        switch(entry.type){
            case WHOLENUMBER -> {
                if (number.isEmpty()) {
                    throw new RuntimeException("Expected a number!");
                }
                return new WholeNumberIDT(Integer.parseInt(number.get()));
            }
            case DECIMALNUMBER -> {
                if (number.isEmpty()) {
                    throw new RuntimeException("Expected a number!");
                }
                return new DecimalNumberIDT(Double.parseDouble(number.get()));
            }
            case STRING -> {
                if (str.isEmpty()) {
                    throw new RuntimeException("Expected a string!");
                }
                return new StringIDT(str.get());
            }
            case ENUM -> {
                if (word.isEmpty()) {
                    throw new RuntimeException("Expected an ENUM!");
                }
                if (!entry.enumValues.contains(word.get())) {
                    throw new RuntimeException("Invalid enum value!");
                }
                return new StringIDT(word.get());
            }
            case REFERENCE, LIST ->{
                throw new RuntimeException("makeIDT does not build references.");
            }
        }
        throw new RuntimeException("Unknown type for a column presented! : " + entry.name);
    }

    private boolean checkRow(InterpreterDataType[] row, Schema schema, LinkedList<compare> comparisons){
        for(compare c : comparisons){
            int index = schema.getIndex(c.left);
            SchemaEntry entry = schema.getEntry(index);

            if(row[index] instanceof TableReferenceIDT && !(c.thecompareOp == compareOp.equal || c.thecompareOp == compareOp.notequal)){
                throw new RuntimeException("References can strictly use = or != : " + c.left);
            }
            InterpreterDataType rightSide;
            if(c.findOne.isPresent()){
                if(entry.type != ColumnType.REFERENCE){
                throw new RuntimeException("findOne can only be compared to a reference column: " + c.left);
                }

                String targetName = entry.targetTable;
                Table targetTable = tables.get(targetName);
                InterpreterDataType[] foundRow = findOne(targetTable, c.findOne.get());
                rightSide = new TableReferenceIDT(targetTable, foundRow);
            }else {
                rightSide = makeIDT(entry, c.NUMBER, c.STRINGLITERAL, c.IDENTIFIER);
            }
            int result = compareTwoDataItems(row[index], rightSide);
            boolean passed = switch(c.thecompareOp){
                case equal -> result == 0;
                case notequal -> result != 0;
                case lessthan -> result < 0;
                case greaterthan -> result > 0;
                case lessthanequal ->  result <= 0;
                case greaterthanequal ->  result >= 0; //Deleted a long if else if .... chain after remembering how versatile switch cases are.
            };
            if(!passed){
                return false;
            }
        }
        return true;
    }

    private InterpreterDataType[] findOne(Table table, findOne f){
        for(InterpreterDataType[] row : table.rows){
            if(checkRow(row, table.schema, f.compare)){
                return row;
            }
        }
        throw new RuntimeException("No row in " + table.name + " matches!");
    }

    private ArrayList<InterpreterDataType[]> findAll(Table table, LinkedList<compare> comparisons){
        ArrayList<InterpreterDataType[]> matches = new ArrayList<>();
        for(InterpreterDataType[] row : table.rows){
            if(checkRow(row, table.schema, comparisons)){
                matches.add(row);
            }
        }
        return matches;
    }

    private InterpreterDataType toIDT(SchemaEntry entry, value v){
        switch(entry.type){
            case REFERENCE -> {
                if(v.findOne.isEmpty()){
                    throw new RuntimeException("Column " + entry.name + " expects a findOne!");
                }
                Table tableDestination = tables.get(entry.targetTable);
                InterpreterDataType[] foundRow = findOne(tableDestination, v.findOne.get());
                return new TableReferenceIDT(tableDestination, foundRow);
            }
            case LIST -> {
                if(v.valueList.isEmpty()){
                    throw new RuntimeException("List " + entry.name + " expects a findOne!");
                }
                TableReferencesIDT list = new TableReferencesIDT();
                Table tableDestination = tables.get(entry.targetTable);
                for(findOne f : v.valueList.get().findOne){
                    InterpreterDataType[] foundRow = findOne(tableDestination, f);
                    list.addTableReference(new TableReferenceIDT(tableDestination, foundRow));
                }
                return list;
            }
            default -> {
                return makeIDT(entry, v.NUMBER, v.STRINGLITERAL, v.name);
            }
        }
    }

    private InterpreterDataType[] buildRow(Table table, values v){
        if(v.value.size() != table.schema.size()){
            throw  new RuntimeException("Values size mismatch! " + table.name + " : " + v.value.size());
        }
        InterpreterDataType[] row = new InterpreterDataType[table.schema.size()];
        for(int j = 0; j < table.schema.size(); j++){
            row[j] = toIDT(table.schema.getEntry(j), v.value.get(j));
        }
        return row;
    }

    private void insert(insert i){
        if(!tables.containsKey(i.name)){
            throw new RuntimeException("Table " + i.name + " does not exist!" );
        }
        Table table = tables.get(i.name);
        for(values v : i.values){
            table.rows.add(buildRow(table, v));
        }
    }

    private boolean rowsMatch(InterpreterDataType[] row1, InterpreterDataType[] row2){
        for(int i = 0; i < row1.length; i++){
            if(compareTwoDataItems(row1[i], row2[i]) != 0){
                return false;
            }
        }
        return true;
    }

    private void delete(delete d){
        if(!tables.containsKey(d.name)){
            throw new RuntimeException("Table " + d.name + " does not exist!" );
        }
        Table table = tables.get(d.name);
        for(findOne f : d.findOne){
            InterpreterDataType[] row = findOne(table, f);
            table.rows.remove(row);
        }
        for(values v : d.values){
            InterpreterDataType[] target = buildRow(table, v);
            InterpreterDataType[] match = null;
            for(InterpreterDataType[] row : table.rows){

                if(rowsMatch(row, target)){
                    match = row;
                    break;
                }
            }
            if(match == null){
                throw new RuntimeException("No row in " + table.name + " matches those values!");
            }
            table.rows.remove(match);
        }
    }

    private String displayValue(InterpreterDataType d){
        if(d instanceof WholeNumberIDT){
            return String.valueOf(((WholeNumberIDT) d).WholeNumber);
        }
        if(d instanceof DecimalNumberIDT){
            return String.valueOf(((DecimalNumberIDT) d).DecimalNumber);
        }
        if(d instanceof StringIDT){
            return ((StringIDT) d).StringID;
        }
        if(d instanceof TableReferenceIDT){
            return "<ref>";
        }
        if(d instanceof TableReferencesIDT){
            return "[" + ((TableReferencesIDT) d).tableReferences.size() + " refs]";
        }
        throw new RuntimeException("Cannot display " + d);
    }

    private InterpreterDataType resolveField(Table currentTable, InterpreterDataType[] row, String head, LinkedList<String> remainder){
        int index = currentTable.schema.getIndex(head);
        InterpreterDataType item = row[index];
        if(remainder.isEmpty()){
            return item;
        }
        if(!(item instanceof TableReferenceIDT)){
            throw new RuntimeException(head + " is not a reference, can't use '.' on it!");
        }
        TableReferenceIDT ref = (TableReferenceIDT) item;
        LinkedList<String> rest = new LinkedList<>(remainder);
        String nextHead = rest.removeFirst();
        return resolveField(ref.table, ref.row, nextHead, rest);
    }

    private void printRow(Table table, InterpreterDataType[] row, Optional<return_> ret){
        StringBuilder sb = new StringBuilder();
        if(ret.isEmpty()){
            for(InterpreterDataType item : row){
                sb.append(displayValue(item) + " | ");
            }
        }else{
            for(returnName rn : ret.get().returnName){
                InterpreterDataType value = resolveField(table, row, rn.name, rn.field);
                sb.append(displayValue(value) + " | ");
            }
        }
        System.out.println(sb.toString());
    }

    private void from(from f){
        if(!tables.containsKey(f.name)){
            throw new RuntimeException("The table name " + f.name + " is not present!");
        }
        Table table = tables.get(f.name);
        ArrayList<InterpreterDataType[]> rows;
        if(f.where.isPresent()){
            rows = findAll(table, f.where.get().compare);
        }else{
            rows = table.rows;
        }
        for(InterpreterDataType[] row : rows){
            printRow(table, row, f.return_);
        }
    }

    public void run(sharQL program){
        for(statement s : program.statement){
            if(s.create.isPresent()){
                createTable(s.create.get());
            }else if(s.insert.isPresent()){
                insert(s.insert.get());
            }else if(s.delete.isPresent()){
                delete(s.delete.get());
            }else if(s.from.isPresent()){
                from(s.from.get());
            }else{
                throw new RuntimeException("Statement type not implemented yet!");
            }
        }
    }
}
