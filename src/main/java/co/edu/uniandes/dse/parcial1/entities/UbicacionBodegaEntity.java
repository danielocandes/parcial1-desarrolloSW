package co.edu.uniandes.dse.parcial1.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class UbicacionBodegaEntity extends BaseEntity{
   private Integer numeroEstante;
   private String codigoCanasta;
   private Integer pesoMaximoCanasta;

   @PodamExclude
   @OneToMany(mappedBy = "ubicacionBodega", cascade = CascadeType.ALL, orphanRemoval = true)
   private List<MercanciaEntity> itemsMercancia = new ArrayList<>();
}
