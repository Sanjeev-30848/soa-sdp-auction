package com.klef.ms.sdp.dto;

import lombok.Data;

@Data
public class ProductResponse {
    private Long id;
    private Long rid;
    private String name;
    private String description;
    private Double baseprice;
    private String imageUrl;
}
