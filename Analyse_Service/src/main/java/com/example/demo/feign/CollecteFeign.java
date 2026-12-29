package com.example.demo.feign;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.demo.dtos.MeteoDto;
import com.example.demo.dtos.ObservationDto;

@FeignClient(name = "collecte-service")
public interface CollecteFeign {

	@GetMapping("/api/collecte/observations/dernieres")
	List<ObservationDto> derniereObservations();

	@GetMapping("/api/collecte/meteo")
	MeteoDto derniereMeteo();
}
