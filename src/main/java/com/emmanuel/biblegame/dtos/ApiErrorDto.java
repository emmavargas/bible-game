package com.emmanuel.biblegame.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiErrorDto {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private Map<String, String> details;
}
