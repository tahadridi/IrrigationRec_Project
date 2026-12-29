package com.example.demo.controllers;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
import com.example.demo.dtos.RecommandationDto;
import com.example.demo.entities.ObservationCache;
import com.example.demo.services.AnalyseService;

@RestController
@RequestMapping("/api/analyse")
public class RecommandationController {

	private final AnalyseService analyseService;

	public RecommandationController(AnalyseService analyseService) {
		this.analyseService = analyseService;
	}

	@GetMapping("/recommandations")
	public List<RecommandationDto> historique() {
		return analyseService.historique();
	}

	@PostMapping("/recommandations/generer")
	public RecommandationDto generer() {
		return analyseService.genererRecommandation();
	}

	@GetMapping("/modeles/comparer")
	public List<RecommandationDto> comparer() {
		return analyseService.comparerModeles();
	}

	@GetMapping("/observations")
	public List<ObservationCache> observations() {
		return analyseService.dernieresObservationsCache();
	}

	@GetMapping("/etat")
	public Map<String, Object> etat() {
		return Map.of("observationsEnCache", analyseService.dernieresObservationsCache().size());
	}
}
