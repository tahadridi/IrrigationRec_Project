package com.example.demo.dtos;

import java.time.LocalDateTime;

public record ObservationDto(
		Long id,
		Long capteurId,
		Double humiditeSol,
		Double temperatureSol,
		LocalDateTime dateObservation
) {
}
