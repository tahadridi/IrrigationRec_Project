package com.example.demo.messaging;

import java.time.LocalDateTime;

public record ObservationEvent(
		Long capteurId,
		Double humiditeSol,
		Double temperatureSol,
		LocalDateTime dateObservation,
		Double temperatureAir,
		Double humiditeAir,
		Double precipitations,
		Double et0
) {
}
