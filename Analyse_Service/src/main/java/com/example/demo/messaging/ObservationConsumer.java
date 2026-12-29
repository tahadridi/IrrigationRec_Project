package com.example.demo.messaging;

import java.time.LocalDateTime;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import com.example.demo.config.RabbitConfig;
import com.example.demo.entities.ObservationCache;
import com.example.demo.repositories.ObservationCacheRepository;
import com.example.demo.services.AnalyseService;

@Component
public class ObservationConsumer {

	private final ObservationCacheRepository cacheRepository;
	private final AnalyseService analyseService;
	private LocalDateTime dernierCalcul = LocalDateTime.MIN;

	public ObservationConsumer(ObservationCacheRepository cacheRepository, AnalyseService analyseService) {
		this.cacheRepository = cacheRepository;
		this.analyseService = analyseService;
	}

	@RabbitListener(queues = RabbitConfig.QUEUE)
	public void recevoir(ObservationEvent event) {
		ObservationCache cache = cacheRepository.findByCapteurId(event.capteurId());
		if (cache == null) {
			cache = new ObservationCache();
			cache.setCapteurId(event.capteurId());
		}
		cache.setHumiditeSol(event.humiditeSol());
		cache.setTemperatureSol(event.temperatureSol());
		cache.setDateObservation(event.dateObservation() != null ? event.dateObservation() : LocalDateTime.now());
		cache.setTemperatureAir(event.temperatureAir());
		cache.setHumiditeAir(event.humiditeAir());
		cache.setPrecipitations(event.precipitations());
		cache.setEt0(event.et0());
		cacheRepository.save(cache);

		if (LocalDateTime.now().isAfter(dernierCalcul.plusSeconds(60))) {
			dernierCalcul = LocalDateTime.now();
			analyseService.genererRecommandation();
		}
	}
}
