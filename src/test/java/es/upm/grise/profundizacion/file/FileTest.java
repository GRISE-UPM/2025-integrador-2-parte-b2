package es.upm.grise.profundizacion.file;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.upm.grise.profundizacion.exceptions.EmptyBytesArrayException;
import es.upm.grise.profundizacion.exceptions.InvalidContentException;
import es.upm.grise.profundizacion.exceptions.WrongFileTypeException;

public class FileTest {

    /*
     * Tests de addProperty()
     */

    // 1. newcontent == null → InvalidContentException
    @Test
    void addProperty_nullContent_throwsInvalidContentException() {

        File file = new File();

        assertThrows(InvalidContentException.class, () -> file.addProperty(null));
    }

    // 2. type == IMAGE → WrongFileTypeException
    @Test
    void addProperty_imageType_throwsWrongFileTypeException() {

        File file = new File();
        file.setType(FileType.IMAGE);

        char[] newContent = { 'a', 'b', 'c' };

        assertThrows(WrongFileTypeException.class, () -> file.addProperty(newContent));
    }

    // 3. Contenido válido se añade a la lista interna (usando Mockito para verificar)
    @Test
    void addProperty_validContent_addsCharactersToContent_usingMockitoSpy() throws Exception {

        File file = new File();

        // Espiamos la lista interna usando reflexión
        Field contentField = File.class.getDeclaredField("content");
        contentField.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<Character> spyContent = spy(new ArrayList<Character>());
        contentField.set(file, spyContent);

        char[] newContent = { 'x', 'y', 'z' };

        file.addProperty(newContent);

        // Verificamos que se han añadido los caracteres correctos
        verify(spyContent).add('x');
        verify(spyContent).add('y');
        verify(spyContent).add('z');
        assertEquals(3, spyContent.size());
    }

    // 4. addProperty con contenido válido realmente deja ese contenido accesible vía getContent()
    @Test
    void addProperty_validContent_contentIsStoredInOrder()
            throws InvalidContentException, WrongFileTypeException {

        File file = new File();
        char[] newContent = { 'H', 'i' };

        file.addProperty(newContent);

        List<Character> content = file.getContent();
        assertEquals(2, content.size());
        assertEquals(Character.valueOf('H'), content.get(0));
        assertEquals(Character.valueOf('i'), content.get(1));
    }

    /*
     * Tests de getCRC32()
     */

    // 5. Si el contenido está vacío, el método devuelve 0L
    @Test
    void getCRC32_emptyContent_returnsZero() throws EmptyBytesArrayException {

        File file = new File();

        long crc = file.getCRC32();

        assertEquals(0L, crc);
    }

    // 6. getCRC32() con contenido no vacío devuelve el CRC32 esperado
    @Test
    void getCRC32_nonEmptyContent_returnsExpectedCRC32()
            throws InvalidContentException, WrongFileTypeException, EmptyBytesArrayException {

        File file = new File();

        // Añadimos contenido: dos caracteres
        char[] newContent = { 'A', 'B' };
        file.addProperty(newContent);

        // Construimos el array de bytes EXACTAMENTE igual que en File.getCRC32()
        byte[] expectedBytes = new byte[newContent.length * 2];
        for (int i = 0; i < newContent.length; i++) {
            char c = newContent[i];
            expectedBytes[i * 2]     = (byte) ((c >>> 8) & 0xFF);
            expectedBytes[i * 2 + 1] = (byte) (c & 0xFF);
        }

        // Usamos FileUtils para calcular el CRC esperado (misma implementación que producción)
        long expectedCrc = new FileUtils().calculateCRC32(expectedBytes);

        long actualCrc = file.getCRC32();

        assertEquals(expectedCrc, actualCrc);
    }
}
