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


//	@Query(" select b.userId from Bid b where b.productId = ?1 order by b.bidTime desc limit 1")
//	Long findWinner(Long productID);
	
	 @Query("select MAX(b.amount) from Bid b where b.roomId = :roomId")
	    BigDecimal findMaxBidInRoom(@Param("roomId") Long roomId);

	    @Query("select AVG(b.amount) from Bid b where b.roomId = ?1")
	    BigDecimal findAvgBidInRoom(Long roomId);

	    List<Bid> findByProductIdOrderByAmountDescBidTimeDesc(Long productId);

	    List<Bid> findByRoomIdOrderByBidTimeAsc(Long roomId);

	    List<Bid> findByRoomIdOrderByAmountDesc(Long roomId);
	
	    @Query("select b from Bid b where productId = :pid and b.status= :status "
	    		+ "Order by b.amount desc , b.bidTime desc ")
	    List<Bid> getAllBids(@Param("pid") Long pid , @Param("status") String status);
	    
}
