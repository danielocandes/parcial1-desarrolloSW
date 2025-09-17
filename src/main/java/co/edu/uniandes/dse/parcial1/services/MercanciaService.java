package co.edu.uniandes.dse.parcial1.services;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.parcial1.entities.MercanciaEntity;
import co.edu.uniandes.dse.parcial1.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.parcial1.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.parcial1.repositories.MercanciaRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MercanciaService {
    @Autowired
    private MercanciaRepository mercanciaRepository;

    @Transactional
    public List<MercanciaEntity> getMercancias() {
        log.info("Inicia proceso de consultar todas los items de mercancia");
        return mercanciaRepository.findAll();
    }

    @Transactional
    public MercanciaEntity createMercancia(MercanciaEntity mercancia) throws IllegalOperationException {
        log.info("Inicia proceso de creación del item de mercancia");
        Integer codigoUsado = mercancia.getCodigoBarras();
        Duration d = Duration.between(LocalDateTime.now(), mercancia.getFechaRecepcion());
        if (d.isNegative()){
            throw new IllegalOperationException("La fecha de recepcion del item no puede ser antes de la fecha actual");
        }

        for (MercanciaEntity m : getMercancias()){
            if (m.getCodigoBarras() == codigoUsado) throw new IllegalOperationException("Ya existe un item con ese mismo codigo de barras");
        }
        return mercanciaRepository.save(mercancia);
    }

    @Transactional
    public MercanciaEntity getMercancia(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar la mercancia con id = {}", id);
        return mercanciaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado la mercancia con el id = " + id));
    }

    @Transactional
    public void deleteMercancia(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de eliminar la mercancia con id = {}", id);
        MercanciaEntity mercanciaEntity = mercanciaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado la mercancia con el id = " + id));
        mercanciaRepository.delete(mercanciaEntity);
        log.info("Termina proceso de eliminar la mercancia con id = {}", id);
    }

    @Transactional
    public MercanciaEntity updateMercancia(Long id, MercanciaEntity mercancia) throws EntityNotFoundException {
        log.info("Inicia proceso de actualizar la mercancia con id = {}", id);
        if (!mercanciaRepository.existsById(id)) {
            throw new EntityNotFoundException("No se ha encontrado la mercancia con el id = " + id);
        }
        mercancia.setId(id);
        MercanciaEntity updated = mercanciaRepository.save(mercancia);
        log.info("Termina proceso de actualizar la mercancia con id = {}", id);
        return updated;
    }
}
