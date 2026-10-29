// com.klef.ms.sdp.dto.WinnerResponse
package com.klef.ms.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WinnerResponse {
    private Long productId;
    private Long winnerUserId;   // null = unsold
    private Long finalAmount;  // null = unsold
    private String status;       // "WON" | "UNSOLD"
}