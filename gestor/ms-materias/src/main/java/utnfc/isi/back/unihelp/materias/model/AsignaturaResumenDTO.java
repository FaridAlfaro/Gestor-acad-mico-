// src/main/java/edu/unihelp/materias/api/dto/AsignaturaResumenDTO.java
package utnfc.isi.back.unihelp.materias.model;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class AsignaturaResumenDTO {
  private String codigo;
  private String nombre;
  private Integer creditos;
  private Integer cuatrimestre;
  private int totalComisiones;      // opcional
  private Set<String> turnos;       // M/T/N, opcional
}