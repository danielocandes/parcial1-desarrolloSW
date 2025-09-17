package co.edu.uniandes.dse.parcial1.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import co.edu.uniandes.dse.parcial1.entities.MercanciaEntity;

public interface MercanciaRepository extends JpaRepository<MercanciaEntity, Long> {
    List<MercanciaEntity> findByNombre(String name);
}
