package cm.savoirplus.learning.web;

import cm.savoirplus.learning.exception.BadRequestException;
import cm.savoirplus.learning.exception.UnauthorizedException;

public final class CurrentUserHeader {

    private CurrentUserHeader() {
    }

    public static Integer require(Integer userId) {
        if (userId == null) {
            throw new UnauthorizedException("Authentification requise");
        }
        return validate(userId);
    }

    public static Integer optional(Integer userId) {
        return userId == null ? null : validate(userId);
    }

    private static Integer validate(Integer userId) {
        if (userId <= 0) {
            throw new BadRequestException("En-tête X-User-Id invalide");
        }
        return userId;
    }
}
