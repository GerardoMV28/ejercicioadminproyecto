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
import com.mx.cbtis.gestor.modelo.Tareas;
import com.mx.cbtis.gestor.repository.TareasRepository;

@ExtendWith(MockitoExtension.class)
public class TareasControllerTest {

	private MockMvc mockMvc;

	@Mock
	private TareasRepository tareasRepository;

	@InjectMocks
	private TareasController tareasController;

	private ObjectMapper objectMapper;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(tareasController).build();
		objectMapper = new ObjectMapper();
	}

	@Test
	@DisplayName("UT-15: Buscar tarea por ID existente")
	void testBuscarTarea_Existe() throws Exception {
		Tareas tarea = new Tareas(1, "Crear BD", "Diseñar tablas", "2026-03-01", "Backlog", "Pendiente", 10);
		when(tareasRepository.findById(1)).thenReturn(Optional.of(tarea));

		mockMvc.perform(get("/buscarTarea").param("id_tarea", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_tarea").value(1))
				.andExpect(jsonPath("$.nombre").value("Crear BD"))
				.andExpect(jsonPath("$.id_proyecto").value(10));
	}

	@Test
	@DisplayName("UT-16: Buscar tarea por ID inexistente")
	void testBuscarTarea_NoExiste() throws Exception {
		when(tareasRepository.findById(999)).thenReturn(Optional.empty());

		mockMvc.perform(get("/buscarTarea").param("id_tarea", "999"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_tarea").doesNotExist());
	}

	@Test
	@DisplayName("UT-17: Obtener tareas filtradas por ID de Proyecto")
	void testGetTarea_PorProyecto() throws Exception {
		Tareas param = new Tareas();
		param.setId_proyecto(10);

		Tareas t1 = new Tareas(1, "Tarea A", "Desc A", "2026-03-01", "Por hacer", "Pendiente", 10);
		Tareas t2 = new Tareas(2, "Tarea B", "Desc B", "2026-03-05", "En proceso", "En curso", 10);
		when(tareasRepository.findByIdProyecto(10)).thenReturn(Arrays.asList(t1, t2));

		mockMvc.perform(post("/getTarea")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(param)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].nombre").value("Tarea A"))
				.andExpect(jsonPath("$[1].nombre").value("Tarea B"));
	}

	@Test
	@DisplayName("UT-18: Agregar nueva tarea")
	void testAddTareas() throws Exception {
		Tareas nueva = new Tareas(null, "Pruebas Unitarias", "Escribir tests JUnit", "2026-04-01", "En curso", "danger", 10);
		when(tareasRepository.save(any(Tareas.class))).thenReturn(nueva);

		mockMvc.perform(post("/addTareas")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(nueva)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-19: Actualizar tarea existente")
	void testUpdateTareas() throws Exception {
		Tareas mod = new Tareas(1, "Pruebas Unitarias", "Actualizadas", "2026-04-01", "Terminado", "success", 10);
		when(tareasRepository.save(any(Tareas.class))).thenReturn(mod);

		mockMvc.perform(post("/updateTareas")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(mod)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-20: Eliminar tarea")
	void testDeleteTareas() throws Exception {
		Tareas aEliminar = new Tareas();
		aEliminar.setId_tarea(1);
		doNothing().when(tareasRepository).delete(any(Tareas.class));

		mockMvc.perform(delete("/deleteTareas")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(aEliminar)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-21: Listar todas las tareas")
	void testBuscarTareas_Lista() throws Exception {
		Tareas t1 = new Tareas(1, "T1", "D1", "2026-01-01", "L1", "E1", 5);
		when(tareasRepository.findAll()).thenReturn(Arrays.asList(t1));

		mockMvc.perform(post("/buscarTareas"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].nombre").value("T1"));
	}
}
