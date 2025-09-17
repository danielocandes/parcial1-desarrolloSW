package co.edu.uniandes.dse.parcial1.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.parcial1.entities.MercanciaEntity;
import co.edu.uniandes.dse.parcial1.entities.UbicacionBodegaEntity;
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
    void testCrearMercancia() {
        MercanciaEntity nuevoMercancia = factory.manufacturePojo(MercanciaEntity.class);
        MercanciaEntity resultado = mercanciaService.createMercancia(nuevoMercancia);
        assertNotNull(resultado);

        MercanciaEntity mercancia = entityManager.find(MercanciaEntity.class, resultado.getId());
        assertEquals(resultado.getId(), mercancia.getId());
        assertEquals(resultado.getTipo(), mercancia.getTipo());
        assertEquals(resultado.getNombre(), mercancia.getNombre());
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
        MercanciaEntity mercanciaEncontrado = mercanciaService.getMercancia(mercancia.getId());
        assertNotNull(mercanciaEncontrado);
        assertEquals(mercancia.getId(), mercanciaEncontrado.getId());
        assertEquals(mercancia.getNombre(), mercanciaEncontrado.getNombre());
        assertEquals(mercancia.getTipo(), mercanciaEncontrado.getTipo());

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
