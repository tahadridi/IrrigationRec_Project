package com.example.demo.dtos;

import java.time.LocalDateTime;
import com.example.demo.entities.ModeleAgricole;

public record ModeleDto(
		Long id,
		String nomCulture,
		String stadeCroissance,
		Double coefficientCultural,
		String typeSol,
		Double capaciteRetenueEau,
		String version,
		LocalDateTime dateApprentissage,
		Double precision
) {
	public static ModeleDto toDto(ModeleAgricole modele) {
		return new ModeleDto(
			modele.getId(),
			modele.getNomCulture(),
			modele.getStadeCroissance(),
			modele.getCoefficientCultural(),
			modele.getTypeSol(),
			modele.getCapaciteRetenueEau(),
			modele.getVersion(),
			modele.getDateApprentissage(),
			modele.getPrecision()
		);
	}

	public ModeleAgricole toEntity() {
		ModeleAgricole modele = new ModeleAgricole();
		modele.setId(this.id);
		modele.setNomCulture(this.nomCulture);
		modele.setStadeCroissance(this.stadeCroissance);
		modele.setCoefficientCultural(this.coefficientCultural);
		modele.setTypeSol(this.typeSol);
		modele.setCapaciteRetenueEau(this.capaciteRetenueEau);
		modele.setVersion(this.version);
		modele.setDateApprentissage(this.dateApprentissage);
		modele.setPrecision(this.precision);
		return modele;
	}
}
