package skyhold.exeption;

public class UncorrectPassword extends RuntimeException {
    public UncorrectPassword(String message) {
        super(message);
    }

}