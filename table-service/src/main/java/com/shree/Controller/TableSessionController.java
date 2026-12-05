package com.shree.Controller;

import com.shree.DTO.ActiveSessionResponse;
import com.shree.DTO.SessionResponse;
import com.shree.Service.TableSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/table-sessions")
public class TableSessionController {
    private final TableSessionService tableSessionService;
    @PostMapping("/start/{tableId}")
    public ResponseEntity<SessionResponse> startSession(
            @PathVariable Long tableId,
            Authentication authentication) {

        String customerEmail = authentication.getName();

        return ResponseEntity.ok(
                tableSessionService.startSession(
                        tableId, customerEmail));
    }

    @GetMapping("/active/{tableId}")
    public ResponseEntity<SessionResponse> getActiveSession(
            @PathVariable Long tableId,
            Authentication authentication) {

        String customerEmail = authentication.getName();

        return ResponseEntity.ok(
                tableSessionService.getActiveSession(
                        tableId, customerEmail));
    }
    @GetMapping("/active")
    public ResponseEntity<List<ActiveSessionResponse>> getAllActiveSessions() {

        return ResponseEntity.ok(
                tableSessionService.getAllActiveSessions()
        );
    }


//    // Recover session using session token
//    @GetMapping("/token/{sessionToken}")
//    public ResponseEntity<SessionResponse> getSessionByToken(
//            @PathVariable String sessionToken) {
//
//        return ResponseEntity.ok(
//                tableSessionService.getSessionByToken(sessionToken));
//    }

    @PutMapping("/close/{sessionId}")
    public ResponseEntity<SessionResponse> closeSession(
            @PathVariable Long sessionId) {

        return ResponseEntity.ok(
                tableSessionService.closeSession(sessionId));
    }



}
