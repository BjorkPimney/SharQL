package SharQL.Interpreter;
import java.util.ArrayList;

public class TableReferencesIDT extends InterpreterDataType{
    public ArrayList<TableReferenceIDT> tableReferences = new ArrayList<>();

    public TableReferencesIDT(){}

    public TableReferencesIDT(ArrayList<TableReferenceIDT> tableReferences){
        this.tableReferences = tableReferences;
    }

    @Override
    public void assign(InterpreterDataType data){
        if(data instanceof TableReferencesIDT){
            tableReferences = new ArrayList<>(((TableReferencesIDT)data).tableReferences);
        }else{
            throw new RuntimeException("TableReferenceIDT data expected! Cannot assign " + data + " to TableReferencesIDT");
        }
    }

    @Override
    public InterpreterDataType copy(){
        return new TableReferencesIDT(new ArrayList<>(this.tableReferences));
    }

    @Override
    public String toString(){
        return "TableReferencesIDT(" + tableReferences + ")";
    }

    public void addTableReference(TableReferenceIDT tableReference){
        tableReferences.add(tableReference);
    }

}
