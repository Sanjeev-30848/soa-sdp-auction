package com.klef.ms.sdp.dto;

import java.time.LocalDateTime;

import com.klef.ms.sdp.entity.RoomStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Data
@Builder
//  when ever we use builder ,  we must ensure there is AllArgsConstructor
@RequiredArgsConstructor
@AllArgsConstructor
//@NoArgsConstructor
public class RoomResponse {


    public Long id;
    public String name;
    public String description;
    public LocalDateTime createdAt;
    public Long createdBy;
    public String accessType;
    public RoomStatus status;

    public Integer durationSeconds;
    public Integer remainingSeconds;
    public Long currentProductId;
    public LocalDateTime startTime;
    public LocalDateTime endTime;
    
}
