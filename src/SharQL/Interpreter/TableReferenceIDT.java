package SharQL.Interpreter;

public class TableReferenceIDT extends InterpreterDataType{
    public Table table;

    public InterpreterDataType[] row;

    public TableReferenceIDT(){}

    public TableReferenceIDT(Table t, InterpreterDataType[] r) {
        table = t;
        row = r;
    }

    @Override
    public void assign(InterpreterDataType data){
        if(data instanceof TableReferenceIDT){
            table = ((TableReferenceIDT)data).table;
            row = ((TableReferenceIDT)data).row;
        }else{
            throw new RuntimeException("TableReferenceIDT expected! Cannot assign " + data + " to TableReferenceIDT");
        }
    }

    @Override
    public InterpreterDataType copy(){
        return new TableReferenceIDT(this.table, this.row);
    }

    @Override
    public String toString(){
        if(this.table == null || this.row == null){
            return "TableReferenceIDT(empty)";
        }else {
            return "TableReferenceIDT(set)";
        }
    }
}
