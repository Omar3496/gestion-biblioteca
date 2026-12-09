package org.idat.biblioteca.dto;

public record LoginResponse(
    String token,
    String tipo,
    String email,
    String rol
) {}
