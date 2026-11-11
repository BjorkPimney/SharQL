package SharQL.Interpreter;

public abstract class InterpreterDataType {

    public abstract void assign(InterpreterDataType data);

    public abstract InterpreterDataType copy();

    @Override
    public abstract String toString();
}
