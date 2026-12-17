package com.learning.taskapi.dto;

import java.util.Set;

public record AuthResponse(
    Long id,
    String email,
    Set<String> roles,
    String token,
    String tokenType
) {

}
