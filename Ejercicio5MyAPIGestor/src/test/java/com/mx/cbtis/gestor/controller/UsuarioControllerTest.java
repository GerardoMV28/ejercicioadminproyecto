package com.mx.cbtis.gestor.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
import com.mx.cbtis.gestor.modelo.Usuario;
import com.mx.cbtis.gestor.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
public class UsuarioControllerTest {

	private MockMvc mockMvc;

	@Mock
	private UsuarioRepository usuarioRepository;

	@InjectMocks
	private UsuarioController usuarioController;

	private ObjectMapper objectMapper;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(usuarioController).build();
		objectMapper = new ObjectMapper();
	}

	@Test
	@DisplayName("UT-01: Buscar usuario por ID existente")
	void testBuscarUsuario_Existe() throws Exception {
		Usuario mockUser = new Usuario(1, "Gerardo Manzano", "gerardo@test.com", "12345", "Admin", "#ffffff");
		when(usuarioRepository.findById(1)).thenReturn(Optional.of(mockUser));

		mockMvc.perform(get("/buscarUsuario").param("id", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_usuario").value(1))
				.andExpect(jsonPath("$.nombre").value("Gerardo Manzano"))
				.andExpect(jsonPath("$.correo_electronico").value("gerardo@test.com"));
	}

	@Test
	@DisplayName("UT-02: Buscar usuario por ID inexistente")
	void testBuscarUsuario_NoExiste() throws Exception {
		when(usuarioRepository.findById(999)).thenReturn(Optional.empty());

		mockMvc.perform(get("/buscarUsuario").param("id", "999"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_usuario").doesNotExist());
	}

	@Test
	@DisplayName("UT-03: Login exitoso con credenciales correctas")
	void testGetUsuarioLogin_Exitoso() throws Exception {
		Usuario loginParam = new Usuario();
		loginParam.setCorreo_electronico("gerardo@test.com");
		loginParam.setContrasena("12345");

		Usuario mockUser = new Usuario(1, "Gerardo Manzano", "gerardo@test.com", "12345", "Admin", "#ffffff");
		when(usuarioRepository.findByCorreoPass("gerardo@test.com", "12345")).thenReturn(Optional.of(mockUser));

		mockMvc.perform(post("/getUsuarioLogin")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(loginParam)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_usuario").value(1))
				.andExpect(jsonPath("$.nombre").value("Gerardo Manzano"));
	}

	@Test
	@DisplayName("UT-04: Login fallido retorna usuario con clave 000")
	void testGetUsuarioLogin_Fallido() throws Exception {
		Usuario loginParam = new Usuario();
		loginParam.setCorreo_electronico("desconocido@test.com");
		loginParam.setContrasena("incorrecta");

		when(usuarioRepository.findByCorreoPass("desconocido@test.com", "incorrecta")).thenReturn(Optional.empty());

		mockMvc.perform(post("/getUsuarioLogin")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(loginParam)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("000"));
	}

	@Test
	@DisplayName("UT-05: Agregar usuario nuevo correctamente")
	void testAddUsuario() throws Exception {
		Usuario nuevo = new Usuario(null, "Carlos López", "carlos@test.com", "abc", "Estudiante", "#00ff00");
		when(usuarioRepository.save(any(Usuario.class))).thenReturn(nuevo);

		mockMvc.perform(post("/addUsuario")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(nuevo)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-06: Actualizar usuario existente")
	void testUpdateUsuario() throws Exception {
		Usuario modificado = new Usuario(1, "Gerardo M.", "gerardo@test.com", "nuevaPass", "Admin", "#ffffff");
		when(usuarioRepository.save(any(Usuario.class))).thenReturn(modificado);

		mockMvc.perform(post("/updateUsuario")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(modificado)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-07: Eliminar usuario")
	void testDeleteUsuario() throws Exception {
		Usuario usuarioAEliminar = new Usuario();
		usuarioAEliminar.setId_usuario(1);
		doNothing().when(usuarioRepository).delete(any(Usuario.class));

		mockMvc.perform(delete("/deleteUsuario")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(usuarioAEliminar)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(1));
	}

	@Test
	@DisplayName("UT-08: Listar todos los usuarios")
	void testBuscarUsuarios_Lista() throws Exception {
		Usuario u1 = new Usuario(1, "Ana", "ana@test.com", "123", "Estudiante", "#ff0000");
		Usuario u2 = new Usuario(2, "Liliana", "lili@test.com", "456", "Estudiante", "#00ff00");
		when(usuarioRepository.findAll()).thenReturn(Arrays.asList(u1, u2));

		mockMvc.perform(post("/buscarUsuarios"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].nombre").value("Ana"))
				.andExpect(jsonPath("$[1].nombre").value("Liliana"));
	}
}
