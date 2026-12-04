package com.mx.cbtis.gestor.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class ModelosTest {

	@Test
	@DisplayName("UT-35: Verificación de Modelo Usuario (Getters y Setters)")
	void testUsuarioModelo() {
		Usuario u = new Usuario();
		u.setId_usuario(10);
		u.setNombre("Gerardo Manzano");
		u.setCorreo_electronico("gerardo@cbtis.edu.mx");
		u.setContrasena("pass123");
		u.setRol("Administrador");
		u.setImagen_usuario("#ffffff");

		assertEquals(10, u.getId_usuario());
		assertEquals("Gerardo Manzano", u.getNombre());
		assertEquals("gerardo@cbtis.edu.mx", u.getCorreo_electronico());
		assertEquals("pass123", u.getContrasena());
		assertEquals("Administrador", u.getRol());
		assertEquals("#ffffff", u.getImagen_usuario());

		Usuario u2 = new Usuario(20, "Ana", "ana@test.com", "456", "Dev", "#000");
		assertNotNull(u2);
		assertEquals(20, u2.getId_usuario());
	}

	@Test
	@DisplayName("UT-36: Verificación de Modelo Proyectos")
	void testProyectosModelo() {
		Proyectos p = new Proyectos();
		p.setId_proyecto(5);
		p.setNombre("API Gestor");
		p.setDescripcion("Sistema backend");
		p.setFecha_inicio("2026-01-01");
		p.setFecha_finalizacion("2026-06-30");
		p.setEstado_proyecto("En proceso");
		p.setFondo("fondo.png");

		assertEquals(5, p.getId_proyecto());
		assertEquals("API Gestor", p.getNombre());
		assertEquals("Sistema backend", p.getDescripcion());
		assertEquals("2026-01-01", p.getFecha_inicio());
		assertEquals("2026-06-30", p.getFecha_finalizacion());
		assertEquals("En proceso", p.getEstado_proyecto());
		assertEquals("fondo.png", p.getFondo());

		Proyectos p2 = new Proyectos(10, "P2", "D2", "F1", "F2", "Terminado", "f.png");
		assertNotNull(p2);
	}

	@Test
	@DisplayName("UT-37: Verificación de Modelo Tareas")
	void testTareasModelo() {
		Tareas t = new Tareas();
		t.setId_tarea(15);
		t.setNombre("Pruebas Unitarias");
		t.setDescripcion("Implementar JUnit");
		t.setFecha_vencimiento("2026-04-15");
		t.setLista("Backlog");
		t.setEstado("Pendiente");
		t.setId_proyecto(5);

		assertEquals(15, t.getId_tarea());
		assertEquals("Pruebas Unitarias", t.getNombre());
		assertEquals("Implementar JUnit", t.getDescripcion());
		assertEquals("2026-04-15", t.getFecha_vencimiento());
		assertEquals("Backlog", t.getLista());
		assertEquals("Pendiente", t.getEstado());
		assertEquals(5, t.getId_proyecto());

		Tareas t2 = new Tareas(20, "T2", "D2", "F", "L", "E", 10);
		assertNotNull(t2);
	}

	@Test
	@DisplayName("UT-38: Verificación de Modelo Comentarios")
	void testComentariosModelo() {
		Comentarios c = new Comentarios();
		c.setId_comentario(8);
		c.setId_usuario("131");
		c.setId_tarea(15);
		c.setTexto_comentario("Se completó la prueba");
		c.setFecha_hora("2026-04-15 11:00:00");

		assertEquals(8, c.getId_comentario());
		assertEquals("131", c.getId_usuario());
		assertEquals(15, c.getId_tarea());
		assertEquals("Se completó la prueba", c.getTexto_comentario());
		assertEquals("2026-04-15 11:00:00", c.getFecha_hora());

		Comentarios c2 = new Comentarios(9, "172", 15, "Texto", "2026-04-15");
		assertNotNull(c2);
	}

	@Test
	@DisplayName("UT-39: Verificación de Modelo Asignaciones")
	void testAsignacionesModelo() {
		Asignaciones a = new Asignaciones();
		a.setId_asignacion(3);
		a.setId_usuario(131);
		a.setId_tarea(15);
		a.setFecha_asignacion("2026-04-10");

		assertEquals(3, a.getId_asignacion());
		assertEquals(131, a.getId_usuario());
		assertEquals(15, a.getId_tarea());
		assertEquals("2026-04-10", a.getFecha_asignacion());

		Asignaciones a2 = new Asignaciones(4, 172, 16, "2026-04-11");
		assertNotNull(a2);
	}
}
