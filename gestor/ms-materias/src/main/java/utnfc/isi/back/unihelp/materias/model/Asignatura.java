package utnfc.isi.back.unihelp.materias.model;
import lombok.*; import java.util.List;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class Asignatura {
  private String codigo;          // ISI-101
  private String nombre;          // Algoritmos I
  private Integer creditos;       // 5..6
  private Integer cuatrimestre;   // 1..2
  private List<Comision> comisiones;
}
