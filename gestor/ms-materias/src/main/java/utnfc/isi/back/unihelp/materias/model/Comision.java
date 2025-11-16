package utnfc.isi.back.unihelp.materias.model;
import lombok.*; import java.util.List;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class Comision {
  private String id;                // 1K1, 1K2, 2K1, ...
  private String codigoAsignatura;  // vínculo a la asignatura
  private String turno;             // M (mañana) | T (tarde) | N (noche)
  private List<Slot> slots;         // franjas de cursado
}
