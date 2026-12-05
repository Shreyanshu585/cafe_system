package com.shree.Service.Impl;

import com.shree.Config.Exception.ConflictException;
import com.shree.Config.Exception.ResourceNotFoundException;
import com.shree.DTO.ActiveSessionResponse;
import com.shree.DTO.SessionResponse;
import com.shree.Model.CafeTable;
import com.shree.Model.SessionStatus;
import com.shree.Model.TableSession;
import com.shree.Model.TableStatus;
import com.shree.Repository.TableRepository;
import com.shree.Repository.TableSessionRepository;
import com.shree.Service.TableSessionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;


@Service
@RequiredArgsConstructor
public class TableSessionServiceImpl implements TableSessionService {

  private final TableRepository tableRepository;
  private  final TableSessionRepository tableSessionRepository;

    @Override
    @Transactional
    public SessionResponse startSession(Long tableId, String customerEmail) {

        CafeTable cafeTable = tableRepository.findById(tableId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Table not found"));

        // Check whether this table already has an active session
        var existingSession = tableSessionRepository
                .findByCafeTable_IdAndStatus(
                        tableId, SessionStatus.ACTIVE);

        if (existingSession.isPresent()) {

            TableSession session = existingSession.get();

            // Allow the same customer to reuse their session
            if (session.getCustomerEmail().equals(customerEmail)) {
                return toDto(session);
            }

            throw new ConflictException(
                    "Table is already occupied by another customer");
        }

        // Create a new session
        TableSession session = TableSession.builder()
                .cafeTable(cafeTable)
                .customerEmail(customerEmail)
                .sessionToken(java.util.UUID.randomUUID().toString())
                .status(SessionStatus.ACTIVE)
                .build();

        TableSession savedSession = tableSessionRepository.save(session);

        cafeTable.setStatus(TableStatus.OCCUPIED);
        tableRepository.save(cafeTable);

        return toDto(savedSession);
    }


    @Override
    public SessionResponse getActiveSession(
            Long tableId, String customerEmail) {

        TableSession session = tableSessionRepository
                .findByCafeTable_IdAndCustomerEmailAndStatus(
                        tableId,
                        customerEmail,
                        SessionStatus.ACTIVE)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Your active session was not found"));

        return toDto(session);
    }

//    @Override
//    public SessionResponse getSessionByToken(String sessionToken) {
//        TableSession session = tableSessionRepository
//                .findBySessionToken(sessionToken)
//                .orElseThrow(() ->
//                        new RuntimeException("Invalid session token"));
//
//        return toDto(session);
//    }

    @Override
    @Transactional
    public SessionResponse closeSession(Long sessionId) {
        TableSession session = tableSessionRepository
                .findByIdAndStatus(sessionId, SessionStatus.ACTIVE)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Active session not found"));

        session.setStatus(SessionStatus.CLOSED);
        session.setClosedAt(java.time.LocalDateTime.now());
        CafeTable cafeTable = session.getCafeTable();
        cafeTable.setStatus(TableStatus.AVAILABLE);
        tableSessionRepository.save(session);
        tableRepository.save(cafeTable);
        return toDto(session);
    }


    @Override
    public List<ActiveSessionResponse> getAllActiveSessions() {

        return tableSessionRepository
                .findAllByStatus(SessionStatus.ACTIVE)
                .stream()
                .map(session -> ActiveSessionResponse.builder()
                        .sessionId(session.getId())
                        .tableId(session.getCafeTable().getId())
                        .tableNumber(session.getCafeTable().getTableNumber())
                        .customerEmail(session.getCustomerEmail())
                        .status(session.getStatus())
                        .createdAt(session.getCreatedAt())
                        .build())
                .toList();
    }


    private SessionResponse toDto(TableSession session) {

        return SessionResponse.builder()
                .sessionId(session.getId())
                .tableId(session.getCafeTable().getId())
                .tableNumber(session.getCafeTable().getTableNumber())
                .sessionToken(session.getSessionToken())
                .status(session.getStatus())
                .createdAt(session.getCreatedAt())
                .closedAt(session.getClosedAt())
                .build();
    }
}
