package com.klef.ms.sdp.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.klef.ms.sdp.entity.Room;

import jakarta.persistence.LockModeType;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    
    boolean existsById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r where r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") Long id);
    
    // ---> ADD THIS NEW METHOD <---
    @Query("select r from Room r where r.status = com.klef.ms.sdp.entity.RoomStatus.LIVE and r.endTime <= :now")
    List<Room> findLiveRoomsEndingBefore(@Param("now") LocalDateTime now);
}