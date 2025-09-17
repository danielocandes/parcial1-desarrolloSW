package co.edu.uniandes.dse.parcial1.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.parcial1.entities.MercanciaEntity;
import co.edu.uniandes.dse.parcial1.entities.UbicacionBodegaEntity;
import co.edu.uniandes.dse.parcial1.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.parcial1.repositories.MercanciaRepository;
import co.edu.uniandes.dse.parcial1.repositories.UbicacionBodegaRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MercanciaUbicacionBodegaService {

    @Autowired
    private MercanciaRepository mercanciaRepository;

    @Autowired
    private UbicacionBodegaRepository ubicacionBodegaRepository;

    
    @Transactional
    public UbicacionBodegaEntity addUbicacionBodega(Long mercanciaId, Long ubicacionBodegaId) throws EntityNotFoundException {
        log.info("Inicia proceso de asociar la ubicacion bodega con id = {} al mercancia con id = {}", ubicacionBodegaId, mercanciaId);

        Optional<UbicacionBodegaEntity> ubicacionBodegaEntity = ubicacionBodegaRepository.findById(ubicacionBodegaId);
        if (ubicacionBodegaEntity.isEmpty())
            throw new EntityNotFoundException("UbicacionBodega no encontrada con id: " + ubicacionBodegaId);

        Optional<MercanciaEntity> mercanciaEntity = mercanciaRepository.findById(mercanciaId);
        if (mercanciaEntity.isEmpty())
            throw new EntityNotFoundException("Mercancia no encontrada con id: " + mercanciaId);

        mercanciaEntity.get().setUbicacionBodega(ubicacionBodegaEntity.get());

        log.info("Termina proceso de asociar la ubicacion bodega con id = {} al mercancia con id = {}", ubicacionBodegaId, mercanciaId);
        return ubicacionBodegaEntity.get();
    }

    
    @Transactional
    public UbicacionBodegaEntity getUbicacionBodega(Long mercanciaId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar la ubicacion bodega asociada al mercancia con id = {}", mercanciaId);

        Optional<MercanciaEntity> mercanciaEntity = mercanciaRepository.findById(mercanciaId);
        if (mercanciaEntity.isEmpty())
            throw new EntityNotFoundException("Mercancia no encontrado con id: " + mercanciaId);

        log.info("Termina proceso de consultar la ubicacion bodega asociada al mercancia con id = {}", mercanciaId);
        return mercanciaEntity.get().getUbicacionBodega();
    }

    
    @Transactional
    public UbicacionBodegaEntity replaceUbicacionBodega(Long mercanciaId, Long ubicacionBodegaId) throws EntityNotFoundException {
        log.info("Inicia proceso de reemplazar la ubicacion bodega del mercancia con id = {}", mercanciaId);

        Optional<UbicacionBodegaEntity> ubicacionBodegaEntity = ubicacionBodegaRepository.findById(ubicacionBodegaId);
        if (ubicacionBodegaEntity.isEmpty())
            throw new EntityNotFoundException("UbicacionBodega no encontrada con id: " + ubicacionBodegaId);

        Optional<MercanciaEntity> mercanciaEntity = mercanciaRepository.findById(mercanciaId);
        if (mercanciaEntity.isEmpty())
            throw new EntityNotFoundException("Mercancia no encontrado con id: " + mercanciaId);

        mercanciaEntity.get().setUbicacionBodega(ubicacionBodegaEntity.get());

        log.info("Termina proceso de reemplazar la ubicacion bodega del mercancia con id = {}", mercanciaId);
        return ubicacionBodegaEntity.get();
    }
}
