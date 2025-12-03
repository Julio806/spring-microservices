package com.Microservice.Student.Controller;

import com.Microservice.Student.Entity.Student;
import com.Microservice.Student.persistence.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración para StudentController.
 * Se usan MockMvc para simular las peticiones HTTP y un repositorio en memoria para persistencia temporal.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional // ✅ Asegura que cada prueba no afecte la base de datos real y se revierta al final
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc; // Simula peticiones HTTP a los endpoints

    @Autowired
    private StudentRepository studentRepository; // Repositorio para manejar datos de prueba

    /**
     * Configuración antes de cada prueba:
     * - Limpia la base de datos.
     * - Inserta dos estudiantes de ejemplo.
     */
    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();

        studentRepository.save(
                Student.builder()
                        .nombre("Julio")
                        .apellidoP("Martinez")
                        .apellidoM("Jimenez")
                        .cursoId(1L)
                        .build()
        );

        studentRepository.save(
                Student.builder()
                        .nombre("Angel")
                        .apellidoP("Lopez")
                        .apellidoM("Diaz")
                        .cursoId(1L)
                        .build()
        );
    }

    /**
     * Test para obtener todos los estudiantes.
     * ⚠ Nota: Cambiado de /api/students a /api/students/all para coincidir con el controller.
     */
    @Test
    void testGetAllStudents() throws Exception {
        mockMvc.perform(get("/api/students/all") // ✅ Endpoint corregido
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$[0].nombre", is("Julio")));
    }

    /**
     * Test para obtener un estudiante por ID.
     * Se guarda un estudiante primero para asegurar que exista un ID válido.
     */
    @Test
    void testGetStudentById() throws Exception {
        Student estudiante = studentRepository.save(
                Student.builder()
                        .nombre("Julio")
                        .apellidoP("Martinez")
                        .apellidoM("Jimenez")
                        .cursoId(1L)
                        .build()
        );

        Long id = estudiante.getId();

        mockMvc.perform(get("/api/students/" + id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Julio")))
                .andExpect(jsonPath("$.apellidoP", is("Martinez")));
    }

    /**
     * Test para crear un nuevo estudiante usando POST.
     */
    @Test
    void testCreateStudent() throws Exception {
        String newStudentJson = """
            {
                "nombre": "Andres",
                "apellidoP": "López",
                "apellidoM": "Martinez",
                "cursoId": 2
            }
        """;

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newStudentJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre", is("Andres")))
                .andExpect(jsonPath("$.apellidoP", is("López")));
    }

    /**
     * Test para eliminar un estudiante usando DELETE.
     * Primero se crea un estudiante para asegurar que exista un ID válido.
     */
    @Test
    void testDeleteStudent() throws Exception {
        Student estudiante = studentRepository.save(
                Student.builder()
                        .nombre("Angel")
                        .apellidoP("Lopez")
                        .apellidoM("Diaz")
                        .cursoId(1L)
                        .build()
        );

        Long id = estudiante.getId();

        mockMvc.perform(delete("/api/students/" + id))
                .andExpect(status().isNoContent());
    }
}