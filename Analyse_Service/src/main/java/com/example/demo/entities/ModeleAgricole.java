package com.example.demo.entities;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class ModeleAgricole {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String nomCulture;

	private String stadeCroissance;

	private Double coefficientCultural;

	private String typeSol;

	private Double capaciteRetenueEau;

	private String version;

	private LocalDateTime dateApprentissage;

	@Column(name = "precision_modele")
	private Double precision;
}
