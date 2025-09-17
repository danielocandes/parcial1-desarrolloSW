package co.edu.uniandes.dse.parcial1.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.cglib.core.Local;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.parcial1.entities.MercanciaEntity;
import co.edu.uniandes.dse.parcial1.entities.UbicacionBodegaEntity;
import co.edu.uniandes.dse.parcial1.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.parcial1.exceptions.IllegalOperationException;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(MercanciaService.class)
public class MercanciaServiceTest {
    
    @Autowired
    private MercanciaService mercanciaService;

    @Autowired
    private EntityManager entityManager;
    private PodamFactory factory = new PodamFactoryImpl();
    private List<MercanciaEntity> mercanciaList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.createQuery("delete from MercanciaEntity").executeUpdate();
        entityManager.createQuery("delete from UbicacionBodegaEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            UbicacionBodegaEntity ubicacionBodega = factory.manufacturePojo(UbicacionBodegaEntity.class);
            ubicacionBodega.setItemsMercancia(new ArrayList<>());
            entityManager.persist(ubicacionBodega);

            MercanciaEntity mercancia = factory.manufacturePojo(MercanciaEntity.class);
            mercancia.setUbicacionBodega(ubicacionBodega);

            entityManager.persist(mercancia);
            mercanciaList.add(mercancia);
        }
    }

    @Test
    void testCrearMercancia() throws IllegalOperationException {
        MercanciaEntity nuevaMercancia = factory.manufacturePojo(MercanciaEntity.class);
        nuevaMercancia.setFechaRecepcion(LocalDateTime.MAX);
        MercanciaEntity resultado = mercanciaService.createMercancia(nuevaMercancia);
        assertNotNull(resultado);

        MercanciaEntity mercancia = entityManager.find(MercanciaEntity.class, resultado.getId());
        assertEquals(resultado.getId(), mercancia.getId());
        assertEquals(resultado.getCodigoBarras(), mercancia.getCodigoBarras());
        assertEquals(resultado.getNombre(), mercancia.getNombre());
        assertEquals(resultado.getFechaRecepcion(), mercancia.getFechaRecepcion());
    }

    @Test
    void testCrearMercanciaConFechaInvalida() {
        MercanciaEntity nuevaMercancia = factory.manufacturePojo(MercanciaEntity.class);
        nuevaMercancia.setFechaRecepcion(LocalDateTime.of(-999999999, 1, 1, 1, 1));
        LocalDateTime fecha = nuevaMercancia.getFechaRecepcion();
        assertThrows(IllegalOperationException.class, () -> {
            mercanciaService.createMercancia(nuevaMercancia);
        });
    }

    @Test
    void testGetMercancias() {
        List<MercanciaEntity> mercancias = mercanciaService.getMercancias();

        assertEquals(mercanciaList.size(), mercancias.size());
        for (MercanciaEntity mercancia : mercancias) {
            boolean found = false;
            for (MercanciaEntity storedMercancia : mercanciaList) {
                if (mercancia.getId().equals(storedMercancia.getId())) {
                    found = true;
                    break;
                }
            }
            assertEquals(true, found);
        }
    }

    @Test
    void testGetMercanciasEmpty() {
        clearData();
        List<MercanciaEntity> mercancias = mercanciaService.getMercancias();
        assertEquals(0, mercancias.size());
    }

    @Test
    void testGetMercancia() throws Exception {
        MercanciaEntity mercancia = mercanciaList.get(0);
        MercanciaEntity mercanciaEncontrada = mercanciaService.getMercancia(mercancia.getId());
        assertNotNull(mercanciaEncontrada);
        assertEquals(mercancia.getId(), mercanciaEncontrada.getId());
        assertEquals(mercancia.getCodigoBarras(), mercanciaEncontrada.getCodigoBarras());
        assertEquals(mercancia.getNombre(), mercanciaEncontrada.getNombre());
        assertEquals(mercancia.getFechaRecepcion(), mercanciaEncontrada.getFechaRecepcion());

    }

    @Test
    void testGetInvalidMercancia() {
        assertThrows(EntityNotFoundException.class, () -> mercanciaService.getMercancia(0L));
    }

    @Test
    void testUpdateMercancia() throws EntityNotFoundException, IllegalOperationException {
        MercanciaEntity entity = mercanciaList.get(0);
        MercanciaEntity pojoEntity = factory.manufacturePojo(MercanciaEntity.class);
        pojoEntity.setId(entity.getId());
        mercanciaService.updateMercancia(pojoEntity.getId(), pojoEntity);

        MercanciaEntity resp = entityManager.find(MercanciaEntity.class, entity.getId());
        assertEquals(pojoEntity.getId(), resp.getId());
        assertEquals(pojoEntity.getNombre(), resp.getNombre());
    }

    @Test
    void testUpdateMercanciaInvalid() {
        assertThrows(EntityNotFoundException.class, () -> {
            MercanciaEntity pojoEntity = factory.manufacturePojo(MercanciaEntity.class);
            pojoEntity.setId(0L);
            mercanciaService.updateMercancia(0L, pojoEntity);
        });
    }

    @Test
    void testDeleteMercancia() throws EntityNotFoundException, IllegalOperationException {
        MercanciaEntity entity = mercanciaList.get(1);
        mercanciaService.deleteMercancia(entity.getId());
        MercanciaEntity deleted = entityManager.find(MercanciaEntity.class, entity.getId());
        assertNull(deleted);
    }

    @Test
    void testDeleteInvalidMercancia() {
        assertThrows(EntityNotFoundException.class, () -> {
            mercanciaService.deleteMercancia(0L);
        });
    }
    
}
