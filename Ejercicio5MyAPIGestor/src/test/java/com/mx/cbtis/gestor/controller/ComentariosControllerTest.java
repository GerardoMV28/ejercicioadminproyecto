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
import com.mx.cbtis.gestor.modelo.Comentarios;
import com.mx.cbtis.gestor.repository.ComentariosRepository;

@ExtendWith(MockitoExtension.class)
public class ComentariosControllerTest {

	private MockMvc mockMvc;

	@Mock
	private ComentariosRepository comentariosRepository;

	@InjectMocks
	private ComentariosController comentariosController;

	private ObjectMapper objectMapper;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(comentariosController).build();
		objectMapper = new ObjectMapper();
	}

	@Test
	@DisplayName("UT-22: Buscar comentario por ID existente")
	void testBuscarComentario_Existe() throws Exception {
		Comentarios com = new Comentarios(1, "131", 199, "Buen avance", "2026-03-01 10:00:00");
		when(comentariosRepository.findById(1)).thenReturn(Optional.of(com));

		mockMvc.perform(get("/buscarComentario").param("id", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_comentario").value(1))
				.andExpect(jsonPath("$.texto_comentario").value("Buen avance"));
	}

	@Test
	@DisplayName("UT-23: Buscar comentario por ID inexistente")
	void testBuscarComentario_NoExiste() throws Exception {
		when(comentariosRepository.findById(999)).thenReturn(Optional.empty());

		mockMvc.perform(get("/buscarComentario").param("id", "999"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_comentario").doesNotExist());
	}

	@Test
	@DisplayName("UT-24: Obtener comentarios filtrados por Tarea")
	void testGetComentario_PorTarea() throws Exception {
		Comentarios param = new Comentarios();
		param.setId_tarea(199);

		Comentarios c1 = new Comentarios(1, "131", 199, "Comentario 1", "2026-03-01 10:00:00");
		when(comentariosRepository.findByTarea(199)).thenReturn(Arrays.asList(c1));

		mockMvc.perform(post("/getComentario")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(param)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].texto_comentario").value("Comentario 1"));
	}

	@Test
	@DisplayName("UT-25: Agregar comentario")
	void testAddComentario() throws Exception {
		Comentarios nuevo = new Comentarios(null, "172", 199, "Listo para revisión", "2026-03-02 12:00:00");
		when(comentariosRepository.save(any(Comentarios.class))).thenReturn(nuevo);

		mockMvc.perform(post("/addComentario")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(nuevo)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-26: Actualizar comentario")
	void testUpdateComentario() throws Exception {
		Comentarios mod = new Comentarios(1, "172", 199, "Texto corregido", "2026-03-02 12:30:00");
		when(comentariosRepository.save(any(Comentarios.class))).thenReturn(mod);

		mockMvc.perform(post("/updateComentario")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(mod)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-27: Eliminar comentario")
	void testDeleteComentario() throws Exception {
		Comentarios aEliminar = new Comentarios();
		aEliminar.setId_comentario(1);
		doNothing().when(comentariosRepository).delete(any(Comentarios.class));

		mockMvc.perform(delete("/deleteComentario")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(aEliminar)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-28: Listar todos los comentarios")
	void testBuscarComentarios_Lista() throws Exception {
		Comentarios c1 = new Comentarios(1, "131", 199, "Texto A", "2026-01-01 10:00:00");
		when(comentariosRepository.findAll()).thenReturn(Arrays.asList(c1));

		mockMvc.perform(post("/buscarComentarios"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].texto_comentario").value("Texto A"));
	}
}
