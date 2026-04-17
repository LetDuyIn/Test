package com.example.backend.dto.response;

import lombok.*;
import java.util.List;

@Getter 
@Setter 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor

public class ProfileResponse {
    private String fullName;
    private String studentCode;
    private String faculty;
    private String className;
    private String avatarUrl;

    private String role; 

    private Double trainingPoints;
    private Double contestPoints;
    private Double totalPoints;

    private List<String> recentActivities;
}
