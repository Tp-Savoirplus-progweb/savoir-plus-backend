package cm.savoirplus.learning.controller;

import cm.savoirplus.learning.dto.WatchLaterDtos.WatchLaterResponse;
import cm.savoirplus.learning.service.WatchLaterService;
import cm.savoirplus.learning.web.CurrentUserHeader;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/learning")
public class WatchLaterController {

    private final WatchLaterService watchLaterService;

    public WatchLaterController(WatchLaterService watchLaterService) {
        this.watchLaterService = watchLaterService;
    }

    @GetMapping("/watch-later")
    public List<WatchLaterResponse> list(
            @RequestHeader(value = "X-User-Id", required = false) Integer userId) {
        return watchLaterService.list(CurrentUserHeader.require(userId));
    }

    @PutMapping("/lessons/{lessonId}/watch-later")
    public WatchLaterResponse add(
            @PathVariable @Positive(message = "lessonId doit être positif") Integer lessonId,
            @RequestHeader(value = "X-User-Id", required = false) Integer userId) {
        return watchLaterService.add(CurrentUserHeader.require(userId), lessonId);
    }

    @DeleteMapping("/lessons/{lessonId}/watch-later")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(
            @PathVariable @Positive(message = "lessonId doit être positif") Integer lessonId,
            @RequestHeader(value = "X-User-Id", required = false) Integer userId) {
        watchLaterService.remove(CurrentUserHeader.require(userId), lessonId);
    }
}
