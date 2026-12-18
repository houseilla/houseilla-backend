package com.houseilla.houseillabackend.controller;

import com.houseilla.houseillabackend.model.AdvertisementDetailDTO;
import com.houseilla.houseillabackend.service.WishlistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    private String resolveAuthenticatedEmail(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
            return null;
        }
        String principal = String.valueOf(authentication.getPrincipal()).trim();
        if (principal.isEmpty() || "anonymousUser".equalsIgnoreCase(principal)) {
            return null;
        }
        return principal;
    }

    @GetMapping
    public ResponseEntity<?> getMyWishlist(Authentication authentication) {
        String email = resolveAuthenticatedEmail(authentication);
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in to view your wishlist."));
        }
        List<AdvertisementDetailDTO> items = wishlistService.getWishlistedProperties(email);
        return ResponseEntity.ok(items);
    }

    @GetMapping("/ids")
    public ResponseEntity<?> getMyWishlistIds(Authentication authentication) {
        String email = resolveAuthenticatedEmail(authentication);
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in to load wishlist IDs."));
        }
        return ResponseEntity.ok(wishlistService.getWishlistedIds(email));
    }

    @PostMapping("/{advertisementId}/toggle")
    public ResponseEntity<?> toggleWishlistItem(
            @PathVariable Long advertisementId,
            Authentication authentication) {
        String email = resolveAuthenticatedEmail(authentication);
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in to save properties to your wishlist."));
        }
        try {
            boolean wishlisted = wishlistService.toggleWishlist(email, advertisementId);
            return ResponseEntity.ok(Map.of(
                    "advertisementId", advertisementId,
                    "wishlisted", wishlisted
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{advertisementId}")
    public ResponseEntity<?> removeWishlistItem(
            @PathVariable Long advertisementId,
            Authentication authentication) {
        String email = resolveAuthenticatedEmail(authentication);
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in to update your wishlist."));
        }
        wishlistService.removeFromWishlist(email, advertisementId);
        return ResponseEntity.noContent().build();
    }
}
