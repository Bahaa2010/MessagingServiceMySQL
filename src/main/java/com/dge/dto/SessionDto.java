package com.dge.dto;

import lombok.Data;
import java.time.LocalDateTime;



@Data
public class SessionDto {

    private String id;

    private String userId;

    private String title;

    private Boolean isFavorite = false;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private Boolean isDeleted = false;
}
