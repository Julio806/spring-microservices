package com.Microservice.Curso.Controller;

import com.Microservice.Curso.Entity.Curso;
import com.Microservice.Curso.persistence.CursoRepository;
import com.Microservice.Curso.MicroserviceCursoApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest(classes = MicroserviceCursoApplication.class)
@ActiveProfiles("test") // Usará application-test.yml
@AutoConfigureMockMvc(addFilters = false) // Desactiva seguridad para los tests
@Transactional // Hace rollback después de cada test
public class CursoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CursoRepository cursoRepository;

    private Curso curso1;

    @BeforeEach
    void setUp() {
        cursoRepository.deleteAll(); // Limpiamos la BD H2 antes de cada test

        curso1 = new Curso();
        curso1.setNombre("Matemáticas");
        curso1.setDocente("Profesor X");
        cursoRepository.save(curso1);
    }

    @Test
    void testGetAllCursos() throws Exception {
        mockMvc.perform(get("/cursos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre", is("Matemáticas")))
                .andExpect(jsonPath("$[0].docente", is("Profesor X")));
    }

    @Test
    void testGetCursoById() throws Exception {
        mockMvc.perform(get("/cursos/{id}", curso1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Matemáticas")))
                .andExpect(jsonPath("$.docente", is("Profesor X")));
    }

    @Test
    void testCreateCurso() throws Exception {
        String nuevoCursoJson = """
            {
                "nombre": "Física",
                "docente": "Profesor Y"
            }
        """;

        mockMvc.perform(post("/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoCursoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre", is("Física")))
                .andExpect(jsonPath("$.docente", is("Profesor Y")));
    }

    @Test
    void testUpdateCurso() throws Exception {
        String updateJson = """
            {
                "nombre": "Matemáticas Avanzadas",
                "docente": "Profesor Z"
            }
        """;

        mockMvc.perform(put("/cursos/{id}", curso1.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Matemáticas Avanzadas")))
                .andExpect(jsonPath("$.docente", is("Profesor Z")));
    }

    @Test
    void testDeleteCurso() throws Exception {
        mockMvc.perform(delete("/cursos/{id}", curso1.getId()))
                .andExpect(status().isNoContent());
    }
}
