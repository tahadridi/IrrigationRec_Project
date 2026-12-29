package com.example.demo.entities;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class ObservationCache {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(unique = true)
	private Long capteurId;

	private Double humiditeSol;

	private Double temperatureSol;

	private LocalDateTime dateObservation;

	private Double temperatureAir;

	private Double humiditeAir;

	private Double precipitations;

	private Double et0;
}
