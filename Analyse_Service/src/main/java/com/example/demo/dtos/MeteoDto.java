package com.example.demo.dtos;

import java.time.LocalDateTime;

public record MeteoDto(
		Long id,
		Double temperature,
		Double humiditeAir,
		Double precipitations,
		Double et0,
		LocalDateTime dateReleve,
		String provenance
) {
}
