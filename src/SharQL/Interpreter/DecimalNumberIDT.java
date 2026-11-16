package SharQL.Interpreter;

public class DecimalNumberIDT extends InterpreterDataType {
    public double DecimalNumber;

    public DecimalNumberIDT(){}

    public DecimalNumberIDT(double DecimalNumber){
        this.DecimalNumber = DecimalNumber;
    }

    @Override
    public void assign(InterpreterDataType data) {
        if(data instanceof DecimalNumberIDT){
            this.DecimalNumber = ((DecimalNumberIDT)data).DecimalNumber;
        }else{
            throw new RuntimeException("DecimalNumberIDT expected! Cannot assign " + data + " to DecimalNumber");
        }
    }

    @Override
    public InterpreterDataType copy() {
        return new DecimalNumberIDT(this.DecimalNumber);
    }

    @Override
    public String toString(){
        return "DecimalNumberIDT(" + DecimalNumber + ")";
    }
}