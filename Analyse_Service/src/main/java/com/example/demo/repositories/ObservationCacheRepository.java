package com.example.demo.repositories;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.demo.entities.ObservationCache;

@Repository
public interface ObservationCacheRepository extends JpaRepository<ObservationCache, Long> {
	List<ObservationCache> findAll();
	ObservationCache findByCapteurId(Long capteurId);
	List<ObservationCache> findByDateObservationAfter(LocalDateTime date);
}
