package cm.savoirplus.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class TaxonomyDtos {

    private TaxonomyDtos() {
    }

    public record CountryRequest(
            @NotBlank @Size(min = 2, max = 2) String code,
            @NotBlank @Size(max = 80) String name,
            @Size(max = 80) String nameEn
    ) {
    }

    public record CountryResponse(
            Integer id,
            String code,
            String name,
            String nameEn,
            long systemsCount
    ) {
    }

    public record SystemRequest(
            @NotNull Integer countryId,
            @NotBlank @Size(max = 80) String name,
            @Size(max = 80) String nameEn
    ) {
    }

    public record SystemResponse(
            Integer id,
            Integer countryId,
            String countryName,
            String name,
            String nameEn,
            long cyclesCount
    ) {
    }

    public record CycleRequest(
            @NotNull Integer educationalSystemId,
            @NotBlank @Size(max = 80) String name,
            @Size(max = 80) String nameEn,
            Integer position
    ) {
    }

    public record CycleResponse(
            Integer id,
            Integer educationalSystemId,
            String educationalSystemName,
            String name,
            String nameEn,
            Integer position,
            long classesCount
    ) {
    }

    public record ClassRequest(
            @NotNull Integer cycleId,
            @NotBlank @Size(max = 40) String name,
            @Size(max = 40) String nameEn,
            Integer position
    ) {
    }

    public record ClassResponse(
            Integer id,
            Integer cycleId,
            String cycleName,
            String name,
            String nameEn,
            Integer position,
            long lessonsCount
    ) {
    }

    public record SubjectRequest(
            @NotBlank @Size(max = 80) String name,
            @Size(max = 80) String nameEn,
            @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Couleur hexadécimale invalide")
            String colorHex
    ) {
    }

    public record SubjectResponse(
            Integer id,
            String name,
            String nameEn,
            String colorHex,
            long lessonsCount
    ) {
    }

    public record ChapterRequest(
            @NotNull Integer classId,
            @NotNull Integer subjectId,
            @NotBlank @Size(max = 160) String title,
            Integer position
    ) {
    }

    public record ChapterResponse(
            Integer id,
            Integer classId,
            String className,
            Integer subjectId,
            String subjectName,
            String title,
            Integer position,
            long lessonsCount,
            long publishedCount,
            long draftCount
    ) {
    }
}

