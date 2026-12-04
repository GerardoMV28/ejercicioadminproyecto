package com.mx.cbtis.controller;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.ModelAndView;

import com.mx.cbtis.modelo.Comentarios;
import com.mx.cbtis.modelo.Proyectos;
import com.mx.cbtis.modelo.Tareas;
import com.mx.cbtis.modelo.Usuario;

@Controller
public class GestorController {

    private final RestTemplate restTemplate;
    private final String backendBaseUrl;

    @Autowired
    public GestorController(
            RestTemplate restTemplate,
            @Value("${api.backend.url:http://localhost:8081}") String backendBaseUrl) {
        this.restTemplate = restTemplate;
        this.backendBaseUrl = backendBaseUrl.endsWith("/")
                ? backendBaseUrl.substring(0, backendBaseUrl.length() - 1)
                : backendBaseUrl;
    }

    private String apiUrl(String path) {
        return backendBaseUrl + path;
    }

    private <T> List<T> toList(T[] items) {
        return items != null ? Arrays.asList(items) : Collections.emptyList();
    }

    @GetMapping("/")
    public String getHome() {
        return "home";
    }

    @GetMapping("/tutorial")
    public String getTutorial() {
        return "tutorial";
    }

    @GetMapping("/manual")
    public String getManual() {
        return "manual";
    }

    @GetMapping("/login")
    public String getLogin() {
        return "login";
    }

    @GetMapping("/register")
    public String getRegister(Model modelo) {
        Usuario usuario = new Usuario();
        modelo.addAttribute("usuario", usuario);
        return "register";
    }

    @PostMapping("/saveUsuario")
    public ModelAndView setSaveUsuario(@ModelAttribute Usuario usuario) {
        restTemplate.postForEntity(apiUrl("/addUsuario"), usuario, Integer.class);
        return new ModelAndView("redirect:/login");
    }

    @GetMapping("/inicio")
    public String getInicio(Model modelo) {
        Proyectos proyectos = new Proyectos();
        modelo.addAttribute("proyectos", proyectos);
        return "inicio";
    }

    @PostMapping("/saveProyecto")
    public ModelAndView setSaveProyecto(@ModelAttribute Proyectos proyecto) {
        restTemplate.postForEntity(apiUrl("/addProyecto"), proyecto, Integer.class);
        return new ModelAndView("redirect:/inicio");
    }

    @PostMapping("/consultarProyectos")
    public ResponseEntity<Object> consultarProyectos(Model modelo) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Proyectos[] response = restTemplate.postForObject(apiUrl("/buscarProyectos"), headers, Proyectos[].class);
        List<Proyectos> proyectos = toList(response);
        modelo.addAttribute("listaProyectos", proyectos);
        return new ResponseEntity<>(proyectos, HttpStatusCode.valueOf(200));
    }

    @PostMapping("/eliminarProyecto")
    public ModelAndView eliminarProyecto(@RequestBody Proyectos proyecto) {
        HttpEntity<Proyectos> request = new HttpEntity<>(proyecto);
        restTemplate.exchange(apiUrl("/deleteProyecto"), HttpMethod.DELETE, request, Integer.class);
        return new ModelAndView("redirect:/inicio");
    }

    @PostMapping("/actualizarProyecto")
    public ResponseEntity<Object> updateProyecto(@RequestBody Proyectos proyecto) {
        Map<String, Integer> params = new HashMap<>();
        params.put("id_proyecto", proyecto.getId_proyecto());
        Proyectos proyectos = restTemplate.getForObject(
                apiUrl("/buscarProyecto?id_proyecto={id_proyecto}"), Proyectos.class, params);
        return new ResponseEntity<>(proyectos, HttpStatusCode.valueOf(200));
    }

    @PostMapping("/verificarLogin")
    public ResponseEntity<Usuario> verificarUsuario(@RequestBody Usuario paramUser) {
        ResponseEntity<Usuario> response = restTemplate.postForEntity(
                apiUrl("/getUsuarioLogin"), paramUser, Usuario.class);
        return ResponseEntity.ok(response.getBody());
    }

    @PostMapping("/consultarUsuarios")
    public ResponseEntity<Object> consultarUsuarios(Model modelo) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Usuario[] response = restTemplate.postForObject(apiUrl("/buscarUsuarios"), headers, Usuario[].class);
        List<Usuario> usuarios = toList(response);
        modelo.addAttribute("listaUsuarios", usuarios);
        return new ResponseEntity<>(usuarios, HttpStatusCode.valueOf(200));
    }

    @PostMapping("/obtenerTareas")
    public ResponseEntity<List<Tareas>> obtenerTareas(@RequestBody Tareas idProyecto, Model modelo) {
        Tareas[] response = restTemplate.postForObject(apiUrl("/getTarea"), idProyecto, Tareas[].class);
        List<Tareas> listaTareas = toList(response);
        modelo.addAttribute("tareas", listaTareas);
        return ResponseEntity.ok(listaTareas);
    }

    @PostMapping("/obtenerComentarios")
    public ResponseEntity<List<Comentarios>> obtenerComentarios(@RequestBody Comentarios idComentario, Model modelo) {
        Comentarios[] response = restTemplate.postForObject(apiUrl("/getComentario"), idComentario, Comentarios[].class);
        List<Comentarios> listaComentarios = toList(response);
        modelo.addAttribute("comentarios", listaComentarios);
        return ResponseEntity.ok(listaComentarios);
    }

    @GetMapping("/proyecto")
    public String getProyecto(Model modelo) {
        modelo.addAttribute("tarea", new Tareas());
        modelo.addAttribute("comentarios", new Comentarios());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Usuario[] responseUsuario = restTemplate.postForObject(apiUrl("/buscarUsuarios"), headers, Usuario[].class);
        modelo.addAttribute("listaUsuarios", toList(responseUsuario));
        return "proyecto";
    }

    @GetMapping("/tarea")
    public String getTarea(Model modelo) {
        modelo.addAttribute("tareas", new Tareas());
        return "proyecto";
    }

    @PostMapping("/saveTarea")
    public ModelAndView setSaveTareas(@ModelAttribute Tareas tareas) {
        restTemplate.postForEntity(apiUrl("/addTareas"), tareas, Integer.class);
        ModelAndView mav = new ModelAndView("redirect:/proyecto");
        mav.addObject("id_proyecto", tareas.getId_proyecto());
        return mav;
    }

    @PostMapping("/saveComentario")
    public String setSaveComentario(@RequestBody Comentarios comentarios) {
        restTemplate.postForEntity(apiUrl("/addComentario"), comentarios, Integer.class);
        return "proyecto";
    }

    @PostMapping("/actualizarTarea")
    public ResponseEntity<Object> updateTarea(@RequestBody Tareas tarea) {
        Map<String, Integer> params = new HashMap<>();
        params.put("id_tarea", tarea.getId_tarea());
        Tareas tareas = restTemplate.getForObject(
                apiUrl("/buscarTarea?id_tarea={id_tarea}"), Tareas.class, params);
        return new ResponseEntity<>(tareas, HttpStatusCode.valueOf(200));
    }

    @PostMapping("/eliminarTarea")
    public ModelAndView eliminarTarea(@RequestBody Tareas tareas) {
        HttpEntity<Tareas> request = new HttpEntity<>(tareas);
        restTemplate.exchange(apiUrl("/deleteTareas"), HttpMethod.DELETE, request, Integer.class);
        return new ModelAndView("redirect:/proyecto");
    }

    @PostMapping("/verificarTarea")
    public ResponseEntity<Integer> verificarTarea(@RequestBody Tareas paramName) {
        ResponseEntity<Integer> response = restTemplate.postForEntity(
                apiUrl("/addTareas"), paramName, Integer.class);
        return ResponseEntity.ok(response.getBody());
    }

    @PostMapping("/cambiosTareas")
    public ResponseEntity<Integer> cambiosTareas(@RequestBody Tareas paramDatos) {
        ResponseEntity<Integer> response = restTemplate.postForEntity(
                apiUrl("/addTareas"), paramDatos, Integer.class);
        return ResponseEntity.ok(response.getBody());
    }

    @PostMapping("/consultarTareas")
    public ResponseEntity<Object> consultarTareas() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Tareas[] response = restTemplate.postForObject(apiUrl("/buscarTareas"), headers, Tareas[].class);
        return new ResponseEntity<>(toList(response), HttpStatusCode.valueOf(200));
    }

    @PostMapping("/consultarComentarios")
    public ResponseEntity<Object> consultarComentarios() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Comentarios[] response = restTemplate.postForObject(apiUrl("/buscarComentarios"), headers, Comentarios[].class);
        return new ResponseEntity<>(toList(response), HttpStatusCode.valueOf(200));
    }
}
