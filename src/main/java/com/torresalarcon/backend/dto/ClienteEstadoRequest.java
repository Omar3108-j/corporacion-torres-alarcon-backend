package com.torresalarcon.backend.dto;

import jakarta.validation.constraints.NotNull;

public record ClienteEstadoRequest(@NotNull Boolean activo) {}
