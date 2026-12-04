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
import com.mx.cbtis.gestor.modelo.Asignaciones;
import com.mx.cbtis.gestor.repository.AsignacionesRepository;

@ExtendWith(MockitoExtension.class)
public class AsignacionesControllerTest {

	private MockMvc mockMvc;

	@Mock
	private AsignacionesRepository asignacionesRepository;

	@InjectMocks
	private AsignacionesController asignacionesController;

	private ObjectMapper objectMapper;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(asignacionesController).build();
		objectMapper = new ObjectMapper();
	}

	@Test
	@DisplayName("UT-29: Buscar asignación por ID existente")
	void testBuscarAsignacion_Existe() throws Exception {
		Asignaciones asig = new Asignaciones(1, 131, 199, "2026-03-01");
		when(asignacionesRepository.findById(1)).thenReturn(Optional.of(asig));

		mockMvc.perform(get("/buscarAsignacion").param("id", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_asignacion").value(1))
				.andExpect(jsonPath("$.id_usuario").value(131))
				.andExpect(jsonPath("$.id_tarea").value(199));
	}

	@Test
	@DisplayName("UT-30: Buscar asignación por ID inexistente")
	void testBuscarAsignacion_NoExiste() throws Exception {
		when(asignacionesRepository.findById(999)).thenReturn(Optional.empty());

		mockMvc.perform(get("/buscarAsignacion").param("id", "999"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_asignacion").doesNotExist());
	}

	@Test
	@DisplayName("UT-31: Agregar asignación de tarea a usuario")
	void testAddAsignacion() throws Exception {
		Asignaciones nueva = new Asignaciones(null, 172, 200, "2026-03-05");
		when(asignacionesRepository.save(any(Asignaciones.class))).thenReturn(nueva);

		mockMvc.perform(post("/addAsignacion")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(nueva)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-32: Actualizar asignación existente")
	void testUpdateAsignacion() throws Exception {
		Asignaciones mod = new Asignaciones(1, 196, 200, "2026-03-06");
		when(asignacionesRepository.save(any(Asignaciones.class))).thenReturn(mod);

		mockMvc.perform(post("/updateAsignacion")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(mod)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-33: Eliminar asignación")
	void testDeleteAsignacion() throws Exception {
		Asignaciones aEliminar = new Asignaciones();
		aEliminar.setId_asignacion(1);
		doNothing().when(asignacionesRepository).delete(any(Asignaciones.class));

		mockMvc.perform(delete("/deleteAsignacion")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(aEliminar)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-34: Listar todas las asignaciones")
	void testBuscarAsignaciones_Lista() throws Exception {
		Asignaciones a1 = new Asignaciones(1, 131, 199, "2026-03-01");
		when(asignacionesRepository.findAll()).thenReturn(Arrays.asList(a1));

		mockMvc.perform(post("/buscarAsignaciones"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id_asignacion").value(1));
	}
}
