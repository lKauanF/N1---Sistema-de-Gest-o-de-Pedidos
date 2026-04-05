package com.exemplo.ecommerce.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ErroResposta(
        LocalDateTime dataHora,
        int status,
        String erro,
        Object detalhes
) {

    public static ErroResposta of(int status, String erro, String detalhes) {
        return new ErroResposta(LocalDateTime.now(), status, erro, detalhes);
    }

    public static ErroResposta of(int status, String erro, Map<String, String> detalhes) {
        return new ErroResposta(LocalDateTime.now(), status, erro, detalhes);
    }
}
