package SharQL.Interpreter;

public class StringIDT extends InterpreterDataType {
    public String StringID;

    public StringIDT(){}

    public StringIDT(String StringID){
        this.StringID = StringID;
    }

    @Override
    public void assign(InterpreterDataType data) {
        if(data instanceof StringIDT){
            this.StringID = ((StringIDT)data).StringID;
        }else{
            throw new RuntimeException("StringIDT expected! Cannot assign " + data + " to StringID");
        }
    }

    @Override
    public InterpreterDataType copy() {
        return new StringIDT(this.StringID);
    }

    @Override
    public String toString(){
        return "StringIDT(" + StringID + ")";
    }
}
