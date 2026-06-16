package com.skippr.controller;

import com.skippr.dto.*;
import com.skippr.entity.User;
import com.skippr.repository.BlockRepository;
import com.skippr.repository.FlatRepository;
import com.skippr.repository.SlotRepository;
import com.skippr.repository.UserRepository;
import com.skippr.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/common-api")
@RequiredArgsConstructor
public class CommonController {

    private final AuthService authService;
    private final BlockRepository blockRepository;
    private final FlatRepository flatRepository;
    private final SlotRepository slotRepository;
    private final UserRepository userRepository;

    /** GET /common-api/blocks — public */
    @GetMapping("/blocks")
    public ResponseEntity<ApiResponse> getBlocks() {
        List<BlockDto> blocks = blockRepository.findAllByOrderByNameAsc()
                .stream().map(BlockDto::from).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Blocks fetched", blocks));
    }

    /** GET /common-api/flats/by-block/:blockId — public */
    @GetMapping("/flats/by-block/{blockId}")
    public ResponseEntity<ApiResponse> getFlatsByBlock(@PathVariable Long blockId) {
        List<FlatDto> flats = flatRepository.findByBlockId(blockId)
                .stream().map(FlatDto::from).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Flats fetched", flats));
    }

    /** GET /common-api/slots — public */
    @GetMapping("/slots")
    public ResponseEntity<ApiResponse> getAllSlots() {
        List<SlotDto> slots = slotRepository.findAll()
                .stream().map(SlotDto::from).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Slots fetched", slots));
    }

    /** POST /common-api/login — public */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@Valid @RequestBody LoginRequest request,
                                              HttpServletResponse response) {
        ApiResponse result = authService.login(request, response);
        return ResponseEntity.ok(result);
    }

    /** POST /common-api/logout — public */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(HttpServletResponse response) {
        authService.logout(response);
        return ResponseEntity.ok(ApiResponse.success("Logged out", null));
    }

    /** GET /common-api/check-auth — ADMIN, CUSTOMER */
    @GetMapping("/check-auth")
    public ResponseEntity<ApiResponse> checkAuth(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(ApiResponse.success("Authenticated", UserDto.from(user)));
    }
}
