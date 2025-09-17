package co.edu.uniandes.dse.parcial1.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.validation.constraints.NotNull;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class MercanciaEntity extends BaseEntity{
   @NotNull
   private String nombre;
   private Integer codigoBarras;
   private LocalDateTime fechaRecepcion;
   private Integer cantidadDisponible;

   @PodamExclude
   @ManyToOne
   private UbicacionBodegaEntity ubicacionBodega;
}
