package edu.org.ventas.controller;

import edu.org.usuario.controller.AutorizacionSesion;
import edu.org.ventas.dto.VentaRequest;
import edu.org.ventas.model.Venta;
import edu.org.ventas.service.VentaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Expone la consulta y el registro REST de ventas. */
@RestController
@RequestMapping("/api/v1/ventas")
public class VentaController {

    private final VentaService service;

    public VentaController(VentaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Venta> listar(HttpServletRequest request) {
        AutorizacionSesion.requerirRol(request, "CHEF", "MESERO");
        return service.listar();
    }

    @GetMapping("/{id}")
    public Venta obtener(@PathVariable long id, HttpServletRequest request) {
        AutorizacionSesion.requerirRol(request, "CHEF", "MESERO");
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Venta> crear(
            @Valid @RequestBody VentaRequest datos,
            HttpServletRequest request) {
        var usuario = AutorizacionSesion.requerirRol(request, "CHEF", "MESERO");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos, usuario.getUsername()));
    }
}
