package cm.savoirplus.auth.controller;

import cm.savoirplus.auth.dto.AdminUserDto;
import cm.savoirplus.auth.dto.UserPageDto;
import cm.savoirplus.auth.dto.UserStatusRequest;
import cm.savoirplus.auth.service.AdminUserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Routes réservées aux admins (voir SecurityConfig). */
@RestController
@RequestMapping("/auth/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    /** GET /auth/admin/users — liste des élèves, avec filtres et pagination. */
    @GetMapping
    public ResponseEntity<UserPageDto> list(@RequestParam(required = false) String search,
                                            @RequestParam(required = false) Integer classId,
                                            @RequestParam(required = false) Boolean active,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(adminUserService.listStudents(search, classId, active, page, size));
    }

    /** PATCH /auth/admin/users/{id}/status — désactive ou réactive un élève. */
    @PatchMapping("/{id}/status")
    public ResponseEntity<AdminUserDto> changeStatus(@PathVariable Integer id,
                                                     @Valid @RequestBody UserStatusRequest request) {
        return ResponseEntity.ok(adminUserService.changeStatus(id, request.active()));
    }
}
