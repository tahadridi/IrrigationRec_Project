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
public class Recommandation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private LocalDateTime dateRecommandation;

	private Double deficitHydrique;

	private Double quantiteEau;

	private Boolean irrigationNecessaire;

	private String fiabilite;

	private String justification;

	private String versionModele;
}
