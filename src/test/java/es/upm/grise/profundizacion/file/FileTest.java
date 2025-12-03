
package es.upm.grise.profundizacion.file;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import es.upm.grise.profundizacion.exceptions.EmptyBytesArrayException;
import es.upm.grise.profundizacion.exceptions.InvalidContentException;
import es.upm.grise.profundizacion.exceptions.WrongFileTypeException;

class FileTest {

    private File file;

    @BeforeEach
    void setUp() {
        file = new File();
    }

    // --- Tests para addProperty ---

    @Test
    void addPropertyDebeLanzarInvalidContentExceptionSiContenidoEsNull() {
        file.setType(FileType.PROPERTY); // Tipo válido
        assertThrows(InvalidContentException.class, () -> file.addProperty(null));
    }

    @Test
    void addPropertyDebeLanzarWrongFileTypeExceptionSiTipoEsIMAGE() {
        file.setType(FileType.IMAGE);
        char[] contenido = {'a', 'b'};
        assertThrows(WrongFileTypeException.class, () -> file.addProperty(contenido));
    }

    @Test
    void addPropertyDebeAgregarContenidoCorrectamente() throws Exception {
        file.setType(FileType.PROPERTY);
        char[] contenido = {'a', 'b', 'c'};
        file.addProperty(contenido);

        List<Character> result = file.getContent();
        assertEquals(3, result.size());
        assertTrue(result.contains('a'));
        assertTrue(result.contains('b'));
        assertTrue(result.contains('c'));
    }

    // --- Tests para getCRC32 ---

    @Test
    void getCRC32DebeDevolverCeroSiContenidoEstaVacio() throws EmptyBytesArrayException {
        long crc = file.getCRC32();
        assertEquals(0L, crc);
    }

    @Test
    void getCRC32DebeDevolverValorMockeadoSiHayContenido() throws Exception {
        file.setType(FileType.PROPERTY);
        char[] contenido = {'a', 'b'};
        file.addProperty(contenido);

        try (MockedConstruction<FileUtils> mocked = mockConstruction(FileUtils.class,
                (mock, context) -> when(mock.calculateCRC32(any(byte[].class))).thenReturn(12345L))) {

            long crc = file.getCRC32();
            assertEquals(12345L, crc);
        }
    }
}
