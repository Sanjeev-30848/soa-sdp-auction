package com.klef.ms.sdp.repository;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.klef.ms.sdp.entity.Bid;
import java.util.List;


@Repository
public interface BidRepository  extends JpaRepository<Bid, Long> {

	@Query("select MAX(b.amount) from Bid b where b.roomId =:roomId ")
	BigDecimal findMaxBidInRoom(@Param("roomId") Long roomID );
	
	@Query("select AVG(b.amount) from Bid b where b.roomId = ?1  ")
	BigDecimal findAvgBidInRoom( Long roomId);
	
//	@Query(" select b.userId from Bid b where b.productId = ?1 order by b.bidTime desc limit 1")
//	Long findWinner(Long productID);
	
		
	
}
