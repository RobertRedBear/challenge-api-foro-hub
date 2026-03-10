package com.felrob.api_foro_hub.controller;

import com.felrob.api_foro_hub.domain.topico.DatosRegistroTopico;
import com.felrob.api_foro_hub.domain.topico.DatosRespuestaTopico;
import com.felrob.api_foro_hub.domain.topico.Topico;
import com.felrob.api_foro_hub.domain.topico.TopicoRepository;
import com.felrob.api_foro_hub.domain.usuario.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    @Autowired
    private TopicoRepository topicoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping
    public ResponseEntity<List<DatosRespuestaTopico>> listadoTopicos() {
        var topicos = topicoRepository.findAll().stream().map(DatosRespuestaTopico::new).toList();
        return ResponseEntity.ok(topicos);
    }

    @PostMapping
    @Transactional
    public ResponseEntity<DatosRespuestaTopico> registrarTopico(@RequestBody @Valid DatosRegistroTopico datosRegistro,
            UriComponentsBuilder uriComponentsBuilder) {
        var autor = usuarioRepository.findById(datosRegistro.idUsuario())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + datosRegistro.idUsuario()));

        Topico topico = new Topico(datosRegistro.titulo(), datosRegistro.mensaje(), datosRegistro.nombreCurso(), autor);
        topicoRepository.save(topico);

        DatosRespuestaTopico datosRespuesta = new DatosRespuestaTopico(topico);

        URI url = uriComponentsBuilder.path("/topicos/{id}").buildAndExpand(topico.getId()).toUri();
        return ResponseEntity.created(url).body(datosRespuesta);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity eliminarTopico(@PathVariable Long id) {
        Topico topico = topicoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tópico no encontrado con ID: " + id));
        topicoRepository.delete(topico);
        return ResponseEntity.ok().build();
    }
}
