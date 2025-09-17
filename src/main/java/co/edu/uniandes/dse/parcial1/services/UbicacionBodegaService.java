package co.edu.uniandes.dse.parcial1.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.parcial1.entities.UbicacionBodegaEntity;
import co.edu.uniandes.dse.parcial1.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.parcial1.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.parcial1.repositories.UbicacionBodegaRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UbicacionBodegaService {

    @Autowired
    private UbicacionBodegaRepository ubicacionBodegaRepository;

    @Transactional
    public List<UbicacionBodegaEntity> getUbicacionBodegas() {
        log.info("Inicia proceso de consultar todas las ubicaciones de bodega");
        return ubicacionBodegaRepository.findAll();
    }

    @Transactional
    public UbicacionBodegaEntity createUbicacionBodega(UbicacionBodegaEntity ubicacionBodega) throws IllegalOperationException {
        log.info("Inicia proceso de creación de la ubicacion bodega");
        if (ubicacionBodega.getNumeroEstante() < 0) throw new IllegalOperationException("El numero de estante no puede ser negativo");
        return ubicacionBodegaRepository.save(ubicacionBodega);
    }

    @Transactional
    public UbicacionBodegaEntity getUbicacionBodega(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar la ubicacion bodega con id = {}", id);
        return ubicacionBodegaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado la ubicacion bodega con el id = " + id));
    }

    @Transactional
    public void deleteUbicacionBodega(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de eliminar la ubicacion bodega con id = {}", id);
        UbicacionBodegaEntity ubicacionBodegaEntity = ubicacionBodegaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado la ubicacion bodega con el id = " + id));
        ubicacionBodegaRepository.delete(ubicacionBodegaEntity);
        log.info("Termina proceso de eliminar la ubicacion bodega con id = {}", id);
    }

    @Transactional
    public UbicacionBodegaEntity updateUbicacionBodega(Long id, UbicacionBodegaEntity ubicacionBodega) throws EntityNotFoundException {
        log.info("Inicia proceso de actualizar la ubicacion bodega con id = {}", id);
        if (!ubicacionBodegaRepository.existsById(id)) {
            throw new EntityNotFoundException("No se ha encontrado la ubicacion bodega con el id = " + id);
        }
        ubicacionBodega.setId(id);
        UbicacionBodegaEntity updated = ubicacionBodegaRepository.save(ubicacionBodega);
        log.info("Termina proceso de actualizar la ubicacion bodega con id = {}", id);
        return updated;
    }

}
