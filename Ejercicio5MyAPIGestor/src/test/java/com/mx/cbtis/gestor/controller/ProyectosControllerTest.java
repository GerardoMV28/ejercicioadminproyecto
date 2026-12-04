package com.mx.cbtis.gestor.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mx.cbtis.gestor.modelo.Proyectos;
import com.mx.cbtis.gestor.repository.ProtectosRepository;

@ExtendWith(MockitoExtension.class)
public class ProyectosControllerTest {

	private MockMvc mockMvc;

	@Mock
	private ProtectosRepository proyectosRepository;

	@InjectMocks
	private ProyectosController proyectosController;

	private ObjectMapper objectMapper;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(proyectosController).build();
		objectMapper = new ObjectMapper();
	}

	@Test
	@DisplayName("UT-09: Buscar proyecto por ID existente")
	void testBuscarProyecto_Existe() throws Exception {
		Proyectos proyecto = new Proyectos(1, "Sistema ERP", "Gestion empresarial", "2026-01-01", "2026-12-31", "En proceso", "bg.png");
		when(proyectosRepository.findById(1)).thenReturn(Optional.of(proyecto));

		mockMvc.perform(get("/buscarProyecto").param("id_proyecto", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_proyecto").value(1))
				.andExpect(jsonPath("$.nombre").value("Sistema ERP"))
				.andExpect(jsonPath("$.estado_proyecto").value("En proceso"));
	}

	@Test
	@DisplayName("UT-10: Buscar proyecto por ID inexistente")
	void testBuscarProyecto_NoExiste() throws Exception {
		when(proyectosRepository.findById(999)).thenReturn(Optional.empty());

		mockMvc.perform(get("/buscarProyecto").param("id_proyecto", "999"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_proyecto").doesNotExist());
	}

	@Test
	@DisplayName("UT-11: Agregar nuevo proyecto")
	void testAddProyecto() throws Exception {
		Proyectos nuevo = new Proyectos(null, "App Móvil", "Desarrollo Android", "2026-02-01", "2026-06-30", "Planeación", "icon.png");
		when(proyectosRepository.save(any(Proyectos.class))).thenReturn(nuevo);

		mockMvc.perform(post("/addProyecto")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(nuevo)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-12: Actualizar proyecto existente")
	void testUpdateProyecto() throws Exception {
		Proyectos modificado = new Proyectos(1, "Sistema ERP v2", "Actualizacion general", "2026-01-01", "2026-12-31", "Terminado", "bg.png");
		when(proyectosRepository.save(any(Proyectos.class))).thenReturn(modificado);

		mockMvc.perform(post("/updateProyecto")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(modificado)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-13: Eliminar proyecto")
	void testDeleteProyecto() throws Exception {
		Proyectos aEliminar = new Proyectos();
		aEliminar.setId_proyecto(1);
		doNothing().when(proyectosRepository).delete(any(Proyectos.class));

		mockMvc.perform(delete("/deleteProyecto")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(aEliminar)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-14: Listar todos los proyectos")
	void testBuscarProyectos_Lista() throws Exception {
		Proyectos p1 = new Proyectos(1, "Proyecto 1", "Desc 1", "2026-01-01", "2026-06-01", "Activo", "f1.png");
		Proyectos p2 = new Proyectos(2, "Proyecto 2", "Desc 2", "2026-02-01", "2026-07-01", "Activo", "f2.png");
		when(proyectosRepository.findAll()).thenReturn(Arrays.asList(p1, p2));

		mockMvc.perform(post("/buscarProyectos"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].nombre").value("Proyecto 1"))
				.andExpect(jsonPath("$[1].nombre").value("Proyecto 2"));
	}
}
