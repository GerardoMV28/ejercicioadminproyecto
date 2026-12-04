package com.mx.cbtis.gestor.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class ControllersNullBranchTest {

    @Test
    @DisplayName("Validar ramas nulas seguras en todos los controladores REST")
    void testNullGuardsReturnZero() {
        UsuarioController usuarioController = new UsuarioController();
        assertEquals(0, usuarioController.addUsuario(null));
        assertEquals(0, usuarioController.updateUsuario(null));
        assertEquals(0, usuarioController.deleteUsuario(null));

        ProyectosController proyectosController = new ProyectosController();
        assertEquals(0, proyectosController.addProyecto(null));
        assertEquals(0, proyectosController.updateProyecto(null));
        assertEquals(0, proyectosController.deleteProyecto(null));

        TareasController tareasController = new TareasController();
        assertEquals(0, tareasController.addTareas(null));
        assertEquals(0, tareasController.updateTareas(null));
        assertEquals(0, tareasController.deleteTareas(null));

        ComentariosController comentariosController = new ComentariosController();
        assertEquals(0, comentariosController.addComentario(null));
        assertEquals(0, comentariosController.updateComentario(null));
        assertEquals(0, comentariosController.deleteComentario(null));

        AsignacionesController asignacionesController = new AsignacionesController();
        assertEquals(0, asignacionesController.addAsignacion(null));
        assertEquals(0, asignacionesController.updateAsignacion(null));
        assertEquals(0, asignacionesController.deleteAsignacion(null));
    }
}
