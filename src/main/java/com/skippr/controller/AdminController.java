package com.skippr.controller;

import com.skippr.dto.*;
import com.skippr.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin-api")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ─── Blocks ────────────────────────────────────────────────────────────────

    @PostMapping("/block")
    public ResponseEntity<ApiResponse> createBlock(@Valid @RequestBody BlockRequest request) {
        return ResponseEntity.ok(adminService.createBlock(request));
    }

    @GetMapping("/blocks")
    public ResponseEntity<ApiResponse> getBlocks() {
        return ResponseEntity.ok(ApiResponse.success("Blocks fetched", adminService.getAllBlocks()));
    }

    // ─── Flats ─────────────────────────────────────────────────────────────────

    @PostMapping("/flat")
    public ResponseEntity<ApiResponse> createFlat(@Valid @RequestBody FlatRequest request) {
        return ResponseEntity.ok(adminService.createFlat(request));
    }

    @GetMapping("/flats")
    public ResponseEntity<ApiResponse> getFlats() {
        return ResponseEntity.ok(ApiResponse.success("Flats fetched", adminService.getAllFlats()));
    }

    // ─── Bookings ──────────────────────────────────────────────────────────────

    @GetMapping("/bookings")
    public ResponseEntity<ApiResponse> getBookings() {
        return ResponseEntity.ok(ApiResponse.success("Bookings fetched", adminService.getAllBookings()));
    }

    @PatchMapping("/bookings/{bookingId}/approve")
    public ResponseEntity<ApiResponse> approveBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(adminService.approveBooking(bookingId));
    }

    @PatchMapping("/bookings/{bookingId}/reject")
    public ResponseEntity<ApiResponse> rejectBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(adminService.rejectBooking(bookingId));
    }

    @PatchMapping("/bookings/{bookingId}/reject-others")
    public ResponseEntity<ApiResponse> rejectOtherBookings(@PathVariable Long bookingId) {
        return ResponseEntity.ok(adminService.rejectOtherBookings(bookingId));
    }

    // ─── Users ─────────────────────────────────────────────────────────────────

    @GetMapping("/users")
    public ResponseEntity<ApiResponse> getUsers() {
        return ResponseEntity.ok(ApiResponse.success("Users fetched", adminService.getAllUsers()));
    }

    @PatchMapping("/users/{userId}/approve")
    public ResponseEntity<ApiResponse> approveUser(@PathVariable Long userId) {
        return ResponseEntity.ok(adminService.approveUser(userId));
    }

    @PatchMapping("/users/{userId}/reject")
    public ResponseEntity<ApiResponse> rejectUser(@PathVariable Long userId) {
        return ResponseEntity.ok(adminService.rejectUser(userId));
    }

    @PutMapping("/users/{userId}")
    public ResponseEntity<ApiResponse> updateUser(@PathVariable Long userId,
                                                   @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(adminService.updateUser(userId, request));
    }

    // ─── Help Queries ──────────────────────────────────────────────────────────

    @GetMapping("/help-queries")
    public ResponseEntity<ApiResponse> getHelpQueries() {
        return ResponseEntity.ok(ApiResponse.success("Queries fetched", adminService.getAllHelpQueries()));
    }

    @PatchMapping("/help-queries/{queryId}/resolve")
    public ResponseEntity<ApiResponse> resolveHelpQuery(@PathVariable Long queryId,
                                                         @RequestBody ResolveQueryRequest request) {
        return ResponseEntity.ok(adminService.resolveHelpQuery(queryId, request));
    }
}
