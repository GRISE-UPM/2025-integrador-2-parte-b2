package es.upm.grise.profundizacion.file;

import static org.junit.jupiter.api.Assertions.*;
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

    // -------------------------------
    // Tests addProperty
    // -------------------------------

    @Test
    void testAddPropertyValidContent() throws Exception {
        file.setType(FileType.PROPERTY);
        char[] content = {'a', 'b', 'c'};

        file.addProperty(content);

        List<Character> stored = file.getContent();
        assertEquals(3, stored.size());
        assertEquals('a', stored.get(0));
        assertEquals('b', stored.get(1));
        assertEquals('c', stored.get(2));
    }

    @Test
    void testAddPropertyNullContentThrowsException() {
        file.setType(FileType.PROPERTY);
        assertThrows(InvalidContentException.class, () -> file.addProperty(null));
    }

    @Test
    void testAddPropertyWrongFileTypeThrowsException() {
        file.setType(FileType.IMAGE);
        char[] content = {'x', 'y'};
        assertThrows(WrongFileTypeException.class, () -> file.addProperty(content));
    }

    // -------------------------------
    // Tests getCRC32
    // -------------------------------

    @Test
    void testGetCRC32EmptyContentReturnsZero() throws Exception {
        long crc = file.getCRC32();
        assertEquals(0L, crc);
    }

    @Test
    void testGetCRC32WithContentCallsFileUtils() throws Exception {
        file.setType(FileType.PROPERTY);
        file.addProperty(new char[]{'A'}); // un carácter

        try (MockedConstruction<FileUtils> mocked = mockConstruction(FileUtils.class,
                (mock, context) -> when(mock.calculateCRC32(any())).thenReturn(12345L))) {

            long crc = file.getCRC32();
            assertEquals(12345L, crc);

            // Verificar que se llamó a calculateCRC32
            FileUtils utils = mocked.constructed().get(0);
            verify(utils).calculateCRC32(any());
        }
    }

    @Test
    void testGetCRC32PropagatesEmptyBytesArrayException() throws Exception {
        file.setType(FileType.PROPERTY);
        file.addProperty(new char[]{'A'});

        try (MockedConstruction<FileUtils> mocked = mockConstruction(FileUtils.class,
                (mock, context) -> when(mock.calculateCRC32(any())).thenThrow(new EmptyBytesArrayException()))) {

            assertThrows(EmptyBytesArrayException.class, () -> file.getCRC32());
        }
    }
}
