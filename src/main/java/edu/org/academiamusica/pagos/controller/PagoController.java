package edu.org.academiamusica.pagos.controller;

import edu.org.usuario.controller.AutorizacionSesion;
import edu.org.academiamusica.pagos.dto.PagoRequest;
import edu.org.academiamusica.pagos.model.Pago;
import edu.org.academiamusica.pagos.service.PagoService;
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
public class PagoController {

    private final PagoService service;

    public PagoController(PagoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Pago> listar(HttpServletRequest request) {
        AutorizacionSesion.requerirRol(request, "CHEF", "MESERO");
        return service.listar();
    }

    @GetMapping("/{id}")
    public Pago obtener(@PathVariable long id, HttpServletRequest request) {
        AutorizacionSesion.requerirRol(request, "CHEF", "MESERO");
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Pago> crear(
            @Valid @RequestBody PagoRequest datos,
            HttpServletRequest request) {
        var usuario = AutorizacionSesion.requerirRol(request, "CHEF", "MESERO");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos, usuario.getUsername()));
    }
}
