package com.example.demo.controllers;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.demo.dtos.ModeleDto;
import com.example.demo.services.AnalyseService;

@RestController
@RequestMapping("/api/analyse/modeles")
public class ModeleController {

	private final AnalyseService analyseService;

	public ModeleController(AnalyseService analyseService) {
		this.analyseService = analyseService;
	}

	@GetMapping
	public List<ModeleDto> consulter() {
		return analyseService.consulterModeles();
	}

	@PostMapping
	public ModeleDto ajouter(@RequestBody ModeleDto dto) {
		return analyseService.ajouterModele(dto);
	}
}
