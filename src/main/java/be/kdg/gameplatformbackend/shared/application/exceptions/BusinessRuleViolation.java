package be.kdg.gameplatformbackend.shared.application.exceptions;

public class BusinessRuleViolation extends RuntimeException {
    public BusinessRuleViolation(String message) {
        super(message);
    }
}
