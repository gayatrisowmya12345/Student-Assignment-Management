package com.example.studenttracker.dto.assignment;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewRequest {
    @NotBlank
    private String remarks;

    private Integer score;
}
