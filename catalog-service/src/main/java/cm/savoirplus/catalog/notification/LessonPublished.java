package cm.savoirplus.catalog.notification;

/** Événement : une leçon vient de passer à l'état « publiée ». */
public record LessonPublished(Integer lessonId, Integer classId) {
}
