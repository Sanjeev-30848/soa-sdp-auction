//com.klef.ms.sdp.scheduler.AuctionTicker
//package com.klef.ms.sdp.scheduler;
//
//import java.time.LocalDateTime;
//import java.util.Comparator;
//import java.util.List;
//import java.util.Optional;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.klef.ms.sdp.client.BiddingClient;
//import com.klef.ms.sdp.client.ProductClient;
//import com.klef.ms.sdp.dto.ProductResponse;
//import com.klef.ms.sdp.dto.WinnerResponse;
//import com.klef.ms.sdp.dto.WinnerResponse;
//import com.klef.ms.sdp.entity.Room;
//import com.klef.ms.sdp.entity.RoomStatus;
//import com.klef.ms.sdp.repository.RoomRepository;
//
//@Component
//public class AuctionTicker {
//
//    private static final Logger log = LoggerFactory.getLogger(AuctionTicker.class);
//
//    @Autowired private RoomRepository roomRepo;
//    @Autowired private ProductClient productClient;
//    @Autowired private BiddingClient biddingClient;
//
//    @Scheduled(fixedDelay = 1000)
//    @Transactional
//    public void tick() {
//        LocalDateTime now = LocalDateTime.now();
//        List<Room> expired = roomRepo.findLiveRoomsEndingBefore(now);
//        if (expired.isEmpty()) return;
//
//        for (Room room : expired) {
//            try {
//                advance(room, now);
//            } catch (Exception e) {
//                log.error("Auction ticker failed for room {}", room.getId(), e);
//            }
//        }
//    }
//
//    private void advance(Room room, LocalDateTime now) {
//        Long currentProductId = room.getCurrentProductId();
//
//        // 1) Settle the current product (idempotent — getwinner returns the
//        //    WON result if it was already settled).
//        if (currentProductId != null) {
//            try {
//                WinnerResponse result = biddingClient.settleWinner(currentProductId);
//                log.info("Room {} product {} → {}",
//                        room.getId(), currentProductId,
//                        result == null ? "no result" : result.getStatus());
//            } catch (Exception e) {
//                // Don't block advancement — log and continue.
//                log.warn("Could not settle product {} in room {}",
//                        currentProductId, room.getId(), e);
//            }
//        }
//
//        // 2) Pick the next product that has no bid yet on it.
//        //    Because settled bids are marked WON, "no bid at all on this
//        //    product" is our signal that it hasn't been auctioned yet.
//        List<ProductResponse> products = productClient.getProductsForRoom(room.getId());
//        Optional<ProductResponse> next = (products == null ? List.<ProductResponse>of() : products)
//                .stream()
//                .filter(p -> p.getId() != null)
//                .filter(p -> !p.getId().equals(currentProductId))
//                .filter(p -> {
//                    try {
//                        List<com.klef.ms.sdp.dto.BidResponse> history =
//                                biddingClient.getProductBidHistory(p.getId());
//                        return history == null || history.isEmpty();
//                    } catch (Exception e) {
//                        return true;
//                    }
//                })
//                .min(Comparator.comparing(ProductResponse::getId));
//
//        if (next.isPresent()) {
//            int duration = room.getDurationSeconds();
//            room.setCurrentProductId(next.get().getId());
//            room.setRemainingSeconds(duration);
//            room.setStartTime(now);
//            room.setEndTime(now.plusSeconds(duration));
//            room.setStatus(RoomStatus.LIVE);
//            roomRepo.save(room);
//            log.info("Room {} advanced to product {}", room.getId(), next.get().getId());
//        } else {
//            room.setStatus(RoomStatus.COMPLETED);
//            room.setEndedAt(now);
//            room.setEndTime(now);
//            room.setRemainingSeconds(0);
//            roomRepo.save(room);
//            log.info("Room {} completed — no products left", room.getId());
//        }
//    }
//}