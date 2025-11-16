package utnfc.isi.back.unihelp.materias.api;

import lombok.RequiredArgsConstructor;
import utnfc.isi.back.unihelp.materias.data.AsignaturasStore;
import utnfc.isi.back.unihelp.materias.model.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comisiones")
@RequiredArgsConstructor
public class ComisionesController {
  private final AsignaturasStore store;

  @GetMapping("/{id}")
  public ResponseEntity<Comision> porId(@PathVariable String id) {
    return store.findComision(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @PutMapping("/{id}")
  public ResponseEntity<Comision> actualizar(@PathVariable String id, @RequestBody Comision c) {
    var actual = store.findComision(id).orElse(null);
    if (actual==null) return ResponseEntity.notFound().build();
    c.setId(id);
    var asig = store.findByCodigo(actual.getCodigoAsignatura()).orElse(null);
    if (asig==null) return ResponseEntity.notFound().build();
    asig.getComisiones().removeIf(x -> x.getId().equals(id));
    asig.getComisiones().add(c);
    store.save(asig);
    return ResponseEntity.ok(c);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> borrar(@PathVariable String id) {
    for (var a : store.findAll(null,null,null)) {
      if (a.getComisiones().removeIf(c -> c.getId().equals(id))) {
        store.save(a);
        return ResponseEntity.noContent().build();
      }
    }
    return ResponseEntity.notFound().build();
  }
}
