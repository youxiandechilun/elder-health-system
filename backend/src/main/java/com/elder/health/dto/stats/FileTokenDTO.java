package com.elder.health.dto.stats;

import lombok.Data;

@Data
public class FileTokenDTO {
    private String token;
    private String fileName;
    private Long fileSize;
    private String downloadUrl;
}