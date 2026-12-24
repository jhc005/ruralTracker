package com.ruraltracker.copia.infrastructure.input;

import com.ruraltracker.copia.application.dto.CopiaDTO;
import com.ruraltracker.copia.application.service.CopiaService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Solo en local: en la web, copiar la base de datos entera mezclaría los datos de todos. */
@RestController
@Profile("local")
@RequestMapping("/api/copias")
@RequiredArgsConstructor
public class CopiaController {

    private final CopiaService copiaService;

    @GetMapping
    public CopiaDTO.Response estado() {
        return copiaService.estado();
    }

    @PostMapping
    public ResponseEntity<byte[]> crear() {
        CopiaDTO.Archivo archivo = copiaService.crear();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "application/zip")
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(archivo.getNombre()).build().toString())
                .body(archivo.getContenido());
    }

    @PostMapping(path = "/restaurar", consumes = "application/zip")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restaurar(@RequestBody byte[] copia) {
        copiaService.restaurar(copia);
    }
}
