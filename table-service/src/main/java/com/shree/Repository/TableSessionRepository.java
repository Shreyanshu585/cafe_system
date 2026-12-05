package com.shree.Repository;

import com.shree.Model.SessionStatus;
import com.shree.Model.TableSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface TableSessionRepository extends JpaRepository<TableSession,Long> {

    Optional<TableSession> findBySessionToken(String sessionToken);

    Optional<TableSession> findByCafeTable_IdAndStatus(
            Long tableId,
            SessionStatus status
    );

    boolean existsByCafeTable_IdAndStatus(
            Long tableId,
            SessionStatus status
    );
    Optional<TableSession> findByIdAndStatus(
            Long id, SessionStatus status);


    Optional<TableSession> findByCafeTable_IdAndCustomerEmailAndStatus(
            Long tableId,
            String customerEmail,
            SessionStatus status
    );
    List<TableSession> findAllByStatus(SessionStatus status);

}
