package cm.savoirplus.auth.dto;

import jakarta.validation.constraints.NotNull;

/** Activer (true) ou désactiver (false) un compte. */
public record UserStatusRequest(
        @NotNull(message = "Le champ active est requis.")
        Boolean active
) {}
