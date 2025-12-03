package com.Microservice.Curso.Service;

import com.Microservice.Curso.Entity.Curso;
import com.Microservice.Curso.Http.response.StudentByCursoResponse;
import com.Microservice.Curso.client.StudentsClient;
import com.Microservice.Curso.dto.StudentDTO;
import com.Microservice.Curso.persistence.CursoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CursoServiceTest {

    @Mock
    private CursoRepository cursoRepository;

    @Mock
    private StudentsClient studentsClient;

    @InjectMocks
    private CursoService cursoService;

    private final Curso c1 = new Curso(1L, "Matemáticas", "Juan Pérez");
    private final Curso c2 = new Curso(2L, "Historia", "Laura Gómez");

    @Test
    void testFindAll() {
        when(cursoRepository.findAll()).thenReturn(Arrays.asList(c1, c2));

        List<Curso> result = cursoService.findAll();

        assertEquals(2, result.size());
        verify(cursoRepository, times(1)).findAll();
    }

    @Test
    void testFindById() {
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(c1));

        Curso result = cursoService.finById(1L);

        assertNotNull(result);
        assertEquals("Matemáticas", result.getNombre());
        verify(cursoRepository, times(1)).findById(1L);
    }

    @Test
    void testSave() {
        when(cursoRepository.save(c1)).thenReturn(c1);

        cursoService.save(c1);

        verify(cursoRepository, times(1)).save(c1);
    }

    @Test
    void testDelete() {
        doNothing().when(cursoRepository).deleteById(1L);

        cursoService.delete(1L);

        verify(cursoRepository, times(1)).deleteById(1L);
    }

    @Test
    void testFindStudentsByIdCurso() {
        // Simula el curso
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(c1));

        // Crea StudentDTOs usando setters
        StudentDTO s1 = new StudentDTO();
        s1.setId(1L);
        s1.setNombre("Bryams");
        s1.setApellidoP("Santizo");
        s1.setApellidoM("Alfaro");

        StudentDTO s2 = new StudentDTO();
        s2.setId(2L);
        s2.setNombre("Carlos");
        s2.setApellidoP("Perez");
        s2.setApellidoM("Gomez");

        when(studentsClient.findAllStudentByCurso(1L)).thenReturn(Arrays.asList(s1, s2));

        StudentByCursoResponse response = cursoService.findStudentsByIdCurso(1L);

        assertEquals("Matemáticas", response.getCursoname());
        assertEquals("Juan Pérez", response.getDocente());
        assertEquals(2, response.getStudentDTOList().size());

        verify(cursoRepository, times(1)).findById(1L);
        verify(studentsClient, times(1)).findAllStudentByCurso(1L);
    }
}
