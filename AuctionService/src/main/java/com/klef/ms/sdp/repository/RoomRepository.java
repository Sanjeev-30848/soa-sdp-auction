package com.klef.ms.sdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.klef.ms.sdp.entity.Room;

@Repository
public interface RoomRepository extends JpaRepository<Room , Long> {
	
	
	boolean existsById(Long id);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select r from Room r where r.id = :id")
	java.util.Optional<Room> findByIdForUpdate(@Param("id") Long id);
	
}
