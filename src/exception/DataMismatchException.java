package exception;

@SuppressWarnings("serial")
public class DataMismatchException extends Exception {
    public DataMismatchException(String msg) {
        super(msg);
    }
}
