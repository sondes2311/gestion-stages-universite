package com.universite.stages.presentation.rest;

import com.universite.stages.business.service.NotificationService;
import com.universite.stages.data.entity.Utilisateur;
import com.universite.stages.data.repository.UtilisateurRepository;
import com.universite.stages.presentation.dto.NotificationDTO;
import com.universite.stages.mapper.NotificationMapper;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT')")
public class NotificationRestController {

    private final NotificationService notificationService;

    private final NotificationMapper notificationMapper;

    private final UtilisateurRepository utilisateurRepository;


    // Get authenticated user ID
    private Long getCurrentUserId(
            Authentication authentication
    ) {

        Utilisateur user = utilisateurRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Utilisateur introuvable."
                        )
                );

        return user.getId();
    }


    // Get current user's notifications
    @GetMapping
    public ResponseEntity<List<NotificationDTO>> findAll(
            Authentication authentication
    ) {

        Long userId = getCurrentUserId(authentication);

        List<NotificationDTO> notifications =
                notificationService.findByUserId(userId)
                        .stream()
                        .map(notificationMapper::toDTO)
                        .toList();

        return ResponseEntity.ok(notifications);
    }


    // Count unread notifications
    @GetMapping("/unread/count")
    public ResponseEntity<Map<String, Long>> countUnread(
            Authentication authentication
    ) {

        Long userId = getCurrentUserId(authentication);

        long count = notificationService.countUnread(userId);

        return ResponseEntity.ok(
                Map.of("count", count)
        );
    }


    // Mark a notification as read
    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationDTO> markAsRead(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Long userId = getCurrentUserId(authentication);

        NotificationDTO notification =
                notificationMapper.toDTO(
                        notificationService.markAsRead(id, userId)
                );

        return ResponseEntity.ok(notification);
    }


    // Mark all notifications as read
    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(
            Authentication authentication
    ) {

        Long userId = getCurrentUserId(authentication);

        notificationService.markAllAsRead(userId);

        return ResponseEntity.noContent().build();
    }


    // Delete a notification
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Long userId = getCurrentUserId(authentication);

        notificationService.delete(id, userId);

        return ResponseEntity.noContent().build();
    }
}