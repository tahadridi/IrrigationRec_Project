package com.example.demo.dtos;

import java.time.LocalDateTime;
import com.example.demo.entities.Recommandation;

public record RecommandationDto(
		Long id,
		LocalDateTime dateRecommandation,
		Double deficitHydrique,
		Double quantiteEau,
		Boolean irrigationNecessaire,
		String fiabilite,
		String justification,
		String versionModele
) {
	public static RecommandationDto toDto(Recommandation recommandation) {
		return new RecommandationDto(
			recommandation.getId(),
			recommandation.getDateRecommandation(),
			recommandation.getDeficitHydrique(),
			recommandation.getQuantiteEau(),
			recommandation.getIrrigationNecessaire(),
			recommandation.getFiabilite(),
			recommandation.getJustification(),
			recommandation.getVersionModele()
		);
	}
}
