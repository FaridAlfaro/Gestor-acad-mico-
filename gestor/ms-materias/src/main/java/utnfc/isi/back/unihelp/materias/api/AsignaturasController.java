package utnfc.isi.back.unihelp.materias.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import utnfc.isi.back.unihelp.materias.data.AsignaturasStore;
import utnfc.isi.back.unihelp.materias.model.Asignatura;
import utnfc.isi.back.unihelp.materias.model.AsignaturaResumenDTO;
import utnfc.isi.back.unihelp.materias.model.Comision;

@RestController
@RequestMapping("/api/asignaturas")
@RequiredArgsConstructor
public class AsignaturasController {

    private final AsignaturasStore store;

    @GetMapping
    public List<Asignatura> listar(@RequestParam(required = false) String q,
            @RequestParam(required = false) Integer cuat,
            @RequestParam(required = false) String turno) {
        return store.findAll(q, cuat, turno);
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<Asignatura> porCodigo(@PathVariable String codigo) {
        return store.findByCodigo(codigo).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Asignatura> crear(@RequestBody Asignatura a) {
        if (a.getComisiones() == null) {
            a.setComisiones(new ArrayList<>());
        }
        store.save(a);
        return ResponseEntity.ok(a);
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<Asignatura> actualizar(@PathVariable String codigo, @RequestBody Asignatura a) {
        a.setCodigo(codigo);
        store.save(a);
        return ResponseEntity.ok(a);
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> borrar(@PathVariable String codigo) {
        return store.delete(codigo) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // AMB de Comisiones dentro de la Asignatura
    @GetMapping("/{codigo}/comisiones")
    public ResponseEntity<List<Comision>> comisiones(@PathVariable String codigo) {
        return store.findByCodigo(codigo).map(a -> ResponseEntity.ok(a.getComisiones())).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{codigo}/comisiones")
    public ResponseEntity<Comision> crearComision(@PathVariable String codigo, @RequestBody Comision c) {
        var asig = store.findByCodigo(codigo).orElse(null);
        if (asig == null) {
            return ResponseEntity.notFound().build();
        }
        if (c.getId() == null || c.getId().isBlank()) {
            c.setId(java.util.UUID.randomUUID().toString());
        }
        c.setCodigoAsignatura(codigo);
        asig.getComisiones().add(c);
        store.save(asig);
        return ResponseEntity.ok(c);
    }

    @GetMapping("/resumen")
    public List<AsignaturaResumenDTO> listarResumen(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer cuat,
            @RequestParam(required = false) String turno) {

        return store.findAll(q, cuat, turno).stream()
                .map(a -> AsignaturaResumenDTO.builder()
                .codigo(a.getCodigo())
                .nombre(a.getNombre())
                .creditos(a.getCreditos())
                .cuatrimestre(a.getCuatrimestre())
                .totalComisiones(a.getComisiones() == null ? 0 : a.getComisiones().size())
                .turnos(a.getComisiones() == null ? Set.of()
                        : a.getComisiones().stream()
                                .map(c -> c.getTurno())
                                .filter(t -> t != null && !t.isBlank())
                                .collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new)))
                .build())
                .toList();
    }
}
