package edu.modelos.cine.web;

import edu.modelos.cine.dominio.Cartelera;
import edu.modelos.cine.dominio.CineAndes;
import edu.modelos.cine.dominio.builder.Compra;
import edu.modelos.cine.dominio.observer.ResumenVentas;
import edu.modelos.cine.web.dto.CompraResponse;
import edu.modelos.cine.web.dto.CrearCompraRequest;
import edu.modelos.cine.web.dto.FuncionResponse;
import edu.modelos.cine.web.dto.ResumenResponse;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Capa web: solo recibe HTTP, llama al dominio y devuelve DTOs. No tiene reglas de negocio.
@RestController
@RequestMapping("/api")
public class CineAndesController {

    private final CineAndes cine;
    private final Cartelera cartelera;
    private final ResumenVentas resumen;

    public CineAndesController(CineAndes cine, Cartelera cartelera, ResumenVentas resumen) {
        this.cine = cine;
        this.cartelera = cartelera;
        this.resumen = resumen;
    }

    // GET /api/funciones            -> todas, ordenadas por hora
    // GET /api/funciones?dia=2026-12-02 -> solo las de ese dia
    @GetMapping("/funciones")
    public List<FuncionResponse> funciones(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dia) {
        return (dia == null ? cartelera.listarFunciones() : cartelera.listarFunciones(dia))
                .stream()
                .map(FuncionResponse::desde)
                .toList();
    }

    @GetMapping("/funciones/{id}")
    public FuncionResponse funcion(@PathVariable String id) {
        return FuncionResponse.desde(cartelera.funcion(id));
    }

    // POST /api/compras -> 201 con la compra en estado "pendiente"
    @PostMapping("/compras")
    public ResponseEntity<CompraResponse> crear(@RequestBody CrearCompraRequest request) {
        if (request.sillas() == null) {
            throw new IllegalArgumentException("Debes seleccionar al menos una silla");
        }
        List<String> combos = request.combos() == null ? List.of() : request.combos();
        Compra compra = cine.crearCompra(
                request.idFuncion(), request.sillas(), combos, request.tipoCliente(), request.edad());
        return ResponseEntity.status(HttpStatus.CREATED).body(CompraResponse.desde(compra));
    }

    @GetMapping("/compras/{id}")
    public CompraResponse compra(@PathVariable String id) {
        return CompraResponse.desde(cine.compra(id));
    }

    // pendiente -> confirmada
    @PostMapping("/compras/{id}/confirmar")
    public CompraResponse confirmar(@PathVariable String id) {
        return CompraResponse.desde(cine.confirmar(id));
    }

    // confirmada -> pagada (una sola vez)
    @PostMapping("/compras/{id}/pagar")
    public CompraResponse pagar(@PathVariable String id) {
        return CompraResponse.desde(cine.pagar(id));
    }

    // pendiente o confirmada -> cancelada (libera las sillas)
    @PostMapping("/compras/{id}/cancelar")
    public CompraResponse cancelar(@PathVariable String id) {
        return CompraResponse.desde(cine.cancelar(id));
    }

    // confirmada -> utilizada
    @PostMapping("/compras/{id}/usar")
    public CompraResponse usar(@PathVariable String id) {
        return CompraResponse.desde(cine.usar(id));
    }

    @GetMapping("/resumen")
    public ResumenResponse resumen() {
        return ResumenResponse.desde(resumen);
    }
}
