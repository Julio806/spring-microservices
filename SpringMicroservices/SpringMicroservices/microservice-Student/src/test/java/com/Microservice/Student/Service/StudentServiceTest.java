package com.Microservice.Student.Service;

import com.Microservice.Student.Entity.Student;
import com.Microservice.Student.persistence.StudentRepository;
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

/**
 * Clase de prueba unitaria para StudentService.
 *
 * Utiliza JUnit 5 para la ejecución de tests y Mockito para simular
 * el comportamiento de StudentRepository sin necesidad de conectarse
 * a una base de datos real.
 */
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    // Simulación del repositorio de estudiantes usando Mockito
    @Mock
    private StudentRepository studentRepository;

    // Inyección de la simulación en la clase que vamos a probar
    @InjectMocks
    private StudentService studentService;

    // Datos de prueba: estudiantes simulados
    private final Student s1 = new Student(1L, "Julio", "Martinez", "julio@email.com", 1L);
    private final Student s2 = new Student(2L, "Angel", "Lopez", "angel@email.com", 1L);

    /**
     * Test para verificar que findAll() retorna todos los estudiantes.
     * Se simula que el repositorio devuelve s1 y s2.
     */
    @Test
    void testFindAll() {
        // Configura el comportamiento simulado del repositorio
        when(studentRepository.findAll()).thenReturn(Arrays.asList(s1, s2));

        // Ejecuta el método a probar
        List<Student> result = studentService.findAll();

        // Comprueba que el resultado tiene 2 estudiantes
        assertEquals(2, result.size());
        // Comprueba que el primer estudiante se llama "Bryams"
        assertEquals("Julio", result.get(0).getNombre());
        // Verifica que findAll() del repositorio se llamó exactamente una vez
        verify(studentRepository, times(1)).findAll();
    }

    /**
     * Test para verificar que findById(id) retorna un estudiante específico.
     */
    @Test
    void testFindById() {
        // Configura la simulación para devolver s1 al buscar id=1
        when(studentRepository.findById(1L)).thenReturn(Optional.of(s1));

        // Ejecuta el método a probar
        Student result = studentService.findById(1L);

        // Comprueba que el resultado no es nulo y tiene el nombre correcto
        assertNotNull(result);
        assertEquals("Julio", result.getNombre());
        // Verifica que findById() se llamó exactamente una vez con id=1
        verify(studentRepository, times(1)).findById(1L);
    }

    /**
     * Test para verificar que save() guarda correctamente un estudiante.
     */
    @Test
    void testSave() {
        // Configura la simulación para devolver s1 al guardar
        when(studentRepository.save(s1)).thenReturn(s1);

        // Ejecuta el método a probar
        Student result = studentService.save(s1);

        // Comprueba que el nombre del estudiante guardado es correcto
        assertEquals("Julio", result.getNombre());
        // Verifica que save() se llamó exactamente una vez
        verify(studentRepository, times(1)).save(s1);
    }

    /**
     * Test para verificar que delete() elimina un estudiante por ID.
     */
    @Test
    void testDelete() {
        // Configura la simulación para que deleteById() no haga nada
        doNothing().when(studentRepository).deleteById(1L);

        // Ejecuta el método a probar
        studentService.delete(1L);

        // Verifica que deleteById() se llamó exactamente una vez con id=1
        verify(studentRepository, times(1)).deleteById(1L);
    }

    /**
     * Test para verificar que findAllByIdCurso() devuelve los estudiantes
     * de un curso específico.
     */
    @Test
    void testFindAllByIdCurso() {
        // Configura la simulación para devolver s1 y s2 cuando se busque el curso 1
        when(studentRepository.findAllByCursoId(1L)).thenReturn(Arrays.asList(s1, s2));

        // Ejecuta el método a probar
        List<Student> result = studentService.findAllByIdCurso(1L);

        // Comprueba que se devolvieron 2 estudiantes
        assertEquals(2, result.size());
        // Verifica que findAllByCursoId() se llamó exactamente una vez con id=1
        verify(studentRepository, times(1)).findAllByCursoId(1L);
    }
}