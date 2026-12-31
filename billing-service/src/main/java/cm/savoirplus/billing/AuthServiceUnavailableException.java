package cm.savoirplus.billing;

/** auth-service ne répond pas, ou répond par une erreur : on renverra 503. */
public class AuthServiceUnavailableException extends RuntimeException {
    public AuthServiceUnavailableException(String message) { super(message); }
}
