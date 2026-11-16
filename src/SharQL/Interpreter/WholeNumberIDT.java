package SharQL.Interpreter;

public class WholeNumberIDT extends InterpreterDataType {
    public int WholeNumber;

    public WholeNumberIDT() {}

    public WholeNumberIDT(int WholeNumber) {
        this.WholeNumber = WholeNumber;
    }

    @Override
    public void assign(InterpreterDataType data){
        if (data instanceof WholeNumberIDT) {
            this.WholeNumber = ((WholeNumberIDT) data).WholeNumber;
        }else{
            throw new RuntimeException("WholeNumberIDT expected! Cannot assign " + data + " to WholeNumber");
        }
    }

    @Override
    public String toString(){
        return "WholeNumberIDT(" + WholeNumber + ")";
    }

    @Override
    public InterpreterDataType copy(){
        return new WholeNumberIDT(this.WholeNumber);
    }
}
