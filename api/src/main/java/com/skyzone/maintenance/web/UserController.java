package com.skyzone.maintenance.web;

import com.skyzone.maintenance.dto.AuthDtos.UserResponse;
import com.skyzone.maintenance.repository.UserRepository;
import com.skyzone.maintenance.security.AuthPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public Map<String, List<UserResponse>> list(@AuthenticationPrincipal AuthPrincipal principal) {
        var users = userRepository.findByLocationIdOrderByNameAsc(principal.locationId())
                .stream().map(UserResponse::from).toList();
        return Map.of("users", users);
    }
}
