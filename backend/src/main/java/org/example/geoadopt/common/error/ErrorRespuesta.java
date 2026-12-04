package org.example.geoadopt.common.error;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorRespuesta(String error, List<String> detalles) {
    public ErrorRespuesta(String error) {
        this(error, List.of());
    }
}
