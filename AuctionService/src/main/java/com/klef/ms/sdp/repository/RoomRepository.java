package com.klef.ms.sdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.ms.sdp.entity.Room;

@Repository
public interface RoomRepository extends JpaRepository<Room , Long> 
{
	
	
	boolean existsById(Long id);
	
}
