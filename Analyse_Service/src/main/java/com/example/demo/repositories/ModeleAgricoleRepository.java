package com.example.demo.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.demo.entities.ModeleAgricole;

@Repository
public interface ModeleAgricoleRepository extends JpaRepository<ModeleAgricole, Long> {
	ModeleAgricole findFirstByOrderByVersionDesc();
	List<ModeleAgricole> findAllByOrderByVersionAsc();
}
