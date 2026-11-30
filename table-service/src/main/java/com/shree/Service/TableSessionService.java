package com.shree.Service;

import com.shree.DTO.SessionResponse;

public interface TableSessionService {
    SessionResponse startSession(Long tableId , String customerEmail);

    SessionResponse getActiveSession(Long tableId , String customerEmail);

//    SessionResponse getSessionByToken(String sessionToken);

    SessionResponse closeSession(Long sessionId);

}
