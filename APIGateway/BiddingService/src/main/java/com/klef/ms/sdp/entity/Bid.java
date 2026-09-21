package com.klef.ms.sdp.entity;

import java.math.BigDecimal;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "bid_data")
@Entity
public class Bid {
	

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long bidId ;
	@Column(name="user_id",nullable=false )
	private Long userId ;
	@Column(nullable = false ,  name="room_id")
	private Long roomId ;
	@Column(name ="product_id",nullable=false )
	private Long productId ;
	@Column(nullable=false,precision = 12 , scale = 2)
	private BigDecimal amount ;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable=false,name="bid_status")
	private BidStatus status ;
	
	@Column(name="bid_time")
	@CreationTimestamp
	private LocalDateTime bidTime ;
	
}
