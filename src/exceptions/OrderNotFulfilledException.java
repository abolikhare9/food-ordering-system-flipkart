package exceptions;

public class OrderNotFulfilledException extends RuntimeException {
    public OrderNotFulfilledException(String message) { super(message); }
}
