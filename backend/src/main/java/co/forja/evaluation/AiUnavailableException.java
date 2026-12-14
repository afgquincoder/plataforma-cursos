package co.forja.evaluation;

import org.springframework.http.HttpStatus;

import co.forja.shared.ApiException;

public class AiUnavailableException extends ApiException {

    public AiUnavailableException(String message) {
        super(HttpStatus.SERVICE_UNAVAILABLE, message);
    }
}
