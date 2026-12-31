package cm.savoirplus.auth.dto;

import java.util.List;

/** Une page de la liste : page commence à 0. */
public record UserPageDto(List<AdminUserDto> items, long total, int page, int totalPages) {}
