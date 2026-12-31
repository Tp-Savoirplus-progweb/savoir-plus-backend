package cm.savoirplus.auth.dto;

import java.util.List;

/** Chiffres sur les élèves pour le tableau de bord de l'admin. */
public record AdminStatisticsDto(long totalStudents, long newStudentsThisWeek, List<AdminUserDto> latestStudents) {}
