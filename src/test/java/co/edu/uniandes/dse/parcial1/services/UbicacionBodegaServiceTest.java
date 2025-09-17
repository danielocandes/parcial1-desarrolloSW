package co.edu.uniandes.dse.parcial1.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.parcial1.entities.UbicacionBodegaEntity;
import co.edu.uniandes.dse.parcial1.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.parcial1.exceptions.IllegalOperationException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(UbicacionBodegaService.class)
public class UbicacionBodegaServiceTest {

      @Autowired
    private UbicacionBodegaService ubicacionBodegaService;

    @PersistenceContext
    private EntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<UbicacionBodegaEntity> ubicacionBodegaList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.createQuery("delete from UbicacionBodegaEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            UbicacionBodegaEntity ubicacionBodega = factory.manufacturePojo(UbicacionBodegaEntity.class);
            entityManager.persist(ubicacionBodega);
            ubicacionBodegaList.add(ubicacionBodega);
        }
    }

    @Test
    void testCreateUbicacionBodega() throws IllegalOperationException {
        UbicacionBodegaEntity nuevaUbicacionBodega = factory.manufacturePojo(UbicacionBodegaEntity.class);

        UbicacionBodegaEntity creada = ubicacionBodegaService.createUbicacionBodega(nuevaUbicacionBodega);

        assertNotNull(creada);
        UbicacionBodegaEntity encontrada = entityManager.find(UbicacionBodegaEntity.class, creada.getId());

        assertEquals(creada.getId(), encontrada.getId());
    }
    
    @Test
    void testCreateUbicacionBodegaInvalido() {
        UbicacionBodegaEntity nuevaUbicacionBodega = factory.manufacturePojo(UbicacionBodegaEntity.class);
        nuevaUbicacionBodega.setNumeroEstante(-1);
        assertThrows(IllegalOperationException.class, () -> {
            UbicacionBodegaEntity creada = ubicacionBodegaService.createUbicacionBodega(nuevaUbicacionBodega);
        });
    }

    @Test
    void testGetUbicacionBodegaById() throws EntityNotFoundException {
        UbicacionBodegaEntity ubicacionBodega = ubicacionBodegaList.get(0);

        UbicacionBodegaEntity encontrada = ubicacionBodegaService.getUbicacionBodega(ubicacionBodega.getId());

        assertNotNull(encontrada);
        assertEquals(ubicacionBodega.getId(), encontrada.getId());
    }

    @Test
    void testGetUbicacionBodegaByIdInvalida() {
        assertThrows(EntityNotFoundException.class, () -> {
            ubicacionBodegaService.getUbicacionBodega(0L);
        });
    }

    @Test
    void testUpdateUbicacionBodega() throws EntityNotFoundException {
        UbicacionBodegaEntity original = ubicacionBodegaList.get(0);

        UbicacionBodegaEntity cambios = factory.manufacturePojo(UbicacionBodegaEntity.class);
        cambios.setId(original.getId());

        UbicacionBodegaEntity actualizada = ubicacionBodegaService.updateUbicacionBodega(original.getId(), cambios);
    }

    @Test
    void testUpdateUbicacionBodegaInvalida() {
        assertThrows(EntityNotFoundException.class, () -> {
            UbicacionBodegaEntity cambios = factory.manufacturePojo(UbicacionBodegaEntity.class);
            cambios.setId(0L);
            ubicacionBodegaService.updateUbicacionBodega(0L, cambios);
        });
    }

    @Test
    void testDeleteUbicacionBodega() throws EntityNotFoundException {
        UbicacionBodegaEntity ubicacionBodega = ubicacionBodegaList.get(1);

        ubicacionBodegaService.deleteUbicacionBodega(ubicacionBodega.getId());

        UbicacionBodegaEntity borrada = entityManager.find(UbicacionBodegaEntity.class, ubicacionBodega.getId());
        assertNull(borrada);
    }

    @Test
    void testDeleteUbicacionBodegaInvalida() {
        assertThrows(EntityNotFoundException.class, () -> {
            ubicacionBodegaService.deleteUbicacionBodega(0L);
        });
    }
    
}
