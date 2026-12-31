package cm.savoirplus.auth.exception;

import org.springframework.http.HttpStatus;

/** Exception métier : traduit en statut HTTP dans le GlobalExceptionHandler. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() { return status; }
}
