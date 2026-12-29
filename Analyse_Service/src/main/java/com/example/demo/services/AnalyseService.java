package com.example.demo.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import com.example.demo.dtos.MeteoDto;
import com.example.demo.dtos.ModeleDto;
import com.example.demo.dtos.ObservationDto;
import com.example.demo.dtos.RecommandationDto;
import com.example.demo.entities.ModeleAgricole;
import com.example.demo.entities.ObservationCache;
import com.example.demo.entities.Recommandation;
import com.example.demo.feign.CollecteFeign;
import com.example.demo.repositories.ModeleAgricoleRepository;
import com.example.demo.repositories.ObservationCacheRepository;
import com.example.demo.repositories.RecommandationRepository;

@Service
public class AnalyseService {

	private static final int VALIDITE_HEURES = 2;
	private static final double SEUIL_CONFORT = 0.70;
	private static final double SEUIL_CRITIQUE = 0.40;

	private final CollecteFeign collecteFeign;
	private final ObservationCacheRepository cacheRepository;
	private final ModeleAgricoleRepository modeleRepository;
	private final RecommandationRepository recommandationRepository;

	public AnalyseService(CollecteFeign collecteFeign,
			ObservationCacheRepository cacheRepository,
			ModeleAgricoleRepository modeleRepository,
			RecommandationRepository recommandationRepository) {
		this.collecteFeign = collecteFeign;
		this.cacheRepository = cacheRepository;
		this.modeleRepository = modeleRepository;
		this.recommandationRepository = recommandationRepository;
	}

	public List<ModeleDto> consulterModeles() {
		return modeleRepository.findAllByOrderByVersionAsc().stream()
				.map(ModeleDto::toDto)
				.toList();
	}

	public ModeleDto ajouterModele(ModeleDto dto) {
		return ModeleDto.toDto(modeleRepository.save(dto.toEntity()));
	}

	public List<RecommandationDto> historique() {
		return recommandationRepository.findAllByOrderByDateRecommandationDesc().stream()
				.map(RecommandationDto::toDto)
				.toList();
	}

	public List<ObservationCache> dernieresObservationsCache() {
		return cacheRepository.findAll();
	}

	@CircuitBreaker(name = "collecteService", fallbackMethod = "collecterDonneesFallback")
	public DonneesBilan collecterDonnees() {
		List<ObservationDto> observations = collecteFeign.derniereObservations();
		MeteoDto meteo = collecteFeign.derniereMeteo();
		if (observations == null || observations.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Aucune observation disponible");
		}
		mettreEnCache(observations, meteo);
		return new DonneesBilan(observations, meteo, "ELEVEE");
	}

	public DonneesBilan collecterDonneesFallback(Throwable erreur) {
		List<ObservationCache> cache = cacheRepository.findByDateObservationAfter(
				LocalDateTime.now().minusHours(VALIDITE_HEURES));
		if (cache.isEmpty()) {
			return new DonneesBilan(List.of(), null, "INSUFFISANTE");
		}
		List<ObservationDto> observations = cache.stream()
				.map(c -> new ObservationDto(null, c.getCapteurId(), c.getHumiditeSol(),
						c.getTemperatureSol(), c.getDateObservation()))
				.toList();
		ObservationCache reference = cache.get(0);
		MeteoDto meteo = new MeteoDto(null, reference.getTemperatureAir(), reference.getHumiditeAir(),
				reference.getPrecipitations(), reference.getEt0(), reference.getDateObservation(),
				"Cache local");
		return new DonneesBilan(observations, meteo, "DEGRADEE");
	}

	public RecommandationDto genererRecommandation() {
		return genererPourModele(modeleRepository.findFirstByOrderByVersionDesc());
	}

	public List<RecommandationDto> comparerModeles() {
		List<ModeleAgricole> modeles = modeleRepository.findAllByOrderByVersionAsc();
		List<RecommandationDto> resultats = new ArrayList<>();
		for (ModeleAgricole modele : modeles) {
			resultats.add(genererPourModele(modele));
		}
		return resultats;
	}

	private RecommandationDto genererPourModele(ModeleAgricole modele) {
		DonneesBilan donnees = collecterDonnees();
		Recommandation recommandation = new Recommandation();
		recommandation.setDateRecommandation(LocalDateTime.now());
		recommandation.setVersionModele(modele != null ? modele.getVersion() : "defaut");

		if (donnees.fiabilite().equals("INSUFFISANTE") || donnees.observations().isEmpty()) {
			recommandation.setFiabilite("INSUFFISANTE");
			recommandation.setIrrigationNecessaire(false);
			recommandation.setDeficitHydrique(0.0);
			recommandation.setQuantiteEau(0.0);
			recommandation.setJustification("Collecte indisponible et aucune mesure récente (< "
					+ VALIDITE_HEURES + " h) : recommandation non fiable, irrigation non déclenchée.");
			return RecommandationDto.toDto(recommandationRepository.save(recommandation));
		}

		double humiditeMoyenne = donnees.observations().stream()
				.filter(o -> o.humiditeSol() != null)
				.mapToDouble(ObservationDto::humiditeSol)
				.average()
				.orElse(0.0);
		double capacite = modele != null && modele.getCapaciteRetenueEau() != null
				? modele.getCapaciteRetenueEau() : 200.0;
		double kc = modele != null && modele.getCoefficientCultural() != null
				? modele.getCoefficientCultural() : 1.0;
		double et0 = donnees.meteo() != null && donnees.meteo().et0() != null
				? donnees.meteo().et0() : 0.0;
		double pluie = donnees.meteo() != null && donnees.meteo().precipitations() != null
				? donnees.meteo().precipitations() : 0.0;

		double etc = et0 * kc;
		double peff = pluie * 0.8;
		double wActuelle = (humiditeMoyenne / 100.0) * capacite;
		double wApresBilan = wActuelle + peff - etc;
		double wCible = SEUIL_CONFORT * capacite;
		double wCritique = SEUIL_CRITIQUE * capacite;
		double deficit = Math.max(0.0, wCible - wApresBilan);
		boolean necessaire = wApresBilan < wCritique || deficit > 10.0;
		double quantite = necessaire ? round2(deficit) : 0.0;

		recommandation.setDeficitHydrique(round2(deficit));
		recommandation.setQuantiteEau(quantite);
		recommandation.setIrrigationNecessaire(necessaire);
		recommandation.setFiabilite(donnees.fiabilite());
		String origine = donnees.fiabilite().equals("DEGRADEE")
				? "Données en cache (Collecte indisponible, circuit breaker ouvert) ; "
				: "Données Collecte en direct ; ";
		recommandation.setJustification(origine
				+ "capteurs=" + donnees.observations().size()
				+ ", humidité moyenne=" + round2(humiditeMoyenne) + "%, "
				+ "ET0=" + round2(et0) + " mm/j, Kc=" + kc + ", ETc=" + round2(etc) + " mm/j, "
				+ "Peff=" + round2(peff) + " mm, "
				+ "W=" + round2(wActuelle) + " mm, seuil critique=" + round2(wCritique)
				+ " mm, seuil confort=" + round2(wCible) + " mm, déficit=" + round2(deficit)
				+ " mm, modèle=" + recommandation.getVersionModele() + ".");
		return RecommandationDto.toDto(recommandationRepository.save(recommandation));
	}

	private void mettreEnCache(List<ObservationDto> observations, MeteoDto meteo) {
		for (ObservationDto o : observations) {
			ObservationCache cache = cacheRepository.findByCapteurId(o.capteurId());
			if (cache == null) {
				cache = new ObservationCache();
				cache.setCapteurId(o.capteurId());
			}
			cache.setHumiditeSol(o.humiditeSol());
			cache.setTemperatureSol(o.temperatureSol());
			cache.setDateObservation(o.dateObservation() != null ? o.dateObservation() : LocalDateTime.now());
			if (meteo != null) {
				cache.setTemperatureAir(meteo.temperature());
				cache.setHumiditeAir(meteo.humiditeAir());
				cache.setPrecipitations(meteo.precipitations());
				cache.setEt0(meteo.et0());
			}
			cacheRepository.save(cache);
		}
	}

	private double round2(double valeur) {
		return Math.round(valeur * 100.0) / 100.0;
	}

	public record DonneesBilan(List<ObservationDto> observations, MeteoDto meteo, String fiabilite) {
	}
}
