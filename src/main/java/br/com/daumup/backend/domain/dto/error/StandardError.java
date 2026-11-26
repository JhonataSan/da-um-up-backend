package br.com.daumup.backend.domain.dto.error;

import java.time.Instant;
import java.util.List;

public record StandardError(
    Instant timestamp,
    Integer status,
    String error,
    String message,
    String path,
    List<String> fieldErrors
) {}