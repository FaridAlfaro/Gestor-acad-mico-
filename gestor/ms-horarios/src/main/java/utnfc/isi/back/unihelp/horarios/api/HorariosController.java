package utnfc.isi.back.unihelp.horarios.api;

import lombok.RequiredArgsConstructor;
import utnfc.isi.back.unihelp.horarios.clients.MateriasApiClient;
import utnfc.isi.back.unihelp.horarios.core.PlanificadorHorarios;
import utnfc.isi.back.unihelp.horarios.core.PlanificadorHorarios.Preferencias;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/horarios")
@RequiredArgsConstructor
public class HorariosController {

  private final MateriasApiClient materias;
  private final PlanificadorHorarios planner;

  public record Req(java.util.List<String> codigos, Preferencias preferencias) {}

  @PostMapping("/sugerir")
  public ResponseEntity<?> sugerir(@RequestBody Req req) {
    var lista = materias.porCodigos(req.codigos());
    var prefs = (req.preferencias() == null) ? new Preferencias(null, null) : req.preferencias();
    var res = planner.planificar(lista, prefs);
    return ResponseEntity.ok(res);
  }
}
