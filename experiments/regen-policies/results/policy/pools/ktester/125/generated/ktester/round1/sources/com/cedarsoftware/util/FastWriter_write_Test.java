import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FastWriter_write_Test {

    // underlying writer used by FastWriter
    @Mock
    private Writer mockWriter;

    // instance under test
//     private FastWriter fastWriter;

    /**
     * Sub‑class used in a few tests to provoke a flush failure.
     */
//     class BadFastWriter extends FastWriter {

        BadFastWriter(Writer out, int size) {
            super(out, size);
        }

        // flushBuffer in FastWriter is protected; we deliberately do not use @Override
        // because the actual visibility may differ across versions.
        protected void flushBuffer() throws IOException {
            throw new IOException("forced flush failure");
        }
    }

    /**
     * Creates a fresh FastWriter before each test. The buffer size is deliberately small
     * (2 characters) so that we can trigger the internal flush logic by writing more
     * than two characters.
     */
    @BeforeEach
    void setupBeforeEach() {
        // FastWriter will use the mocked Writer; buffer size = 2 to make overflow easy.
//         fastWriter = new FastWriter(mockWriter, 2);
    }

    /**
     * Resets the mock after each test to avoid cross‑test interference.
     */
    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock so each test starts with a clean slate.
        reset(mockWriter);
    }

    /**
     * Sets a private field on the given object, bypassing Java access checks.
     *
     * @param target
     * 		the object whose field should be modified
     * @param name
     * 		the name of the private field
     * @param value
     * 		the new value to assign
     */
    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Retrieves the value of a private field.
     *
     * @param target
     * 		the object containing the field
     * @param name
     * 		the field name
     * @return the field value
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Convenience to obtain the length of the internal char buffer {@code cb}.
     */
//     private static int getBufferLength(FastWriter writer) throws Exception {
//         char[] buf = (char[]) getPrivateField(writer, "cb");
//         return buf.length;
//     }

    /**
     * Verify that a single character can be written without causing an IOException
     * and without invoking the underlying writer (the buffer has not yet overflowed).
     */
    @Test
    void writeSingleChar_DoesNotFlush() throws IOException {
        // given
        int ch = 'A';
        // when
        fastWriter.write(ch);
        // then
        // No interaction with the underlying writer yet because the buffer hasn't filled.
        verifyNoInteractions(mockWriter);
    }

    /**
     * When the internal buffer is exceeded, FastWriter should flush its buffer to the
     * underlying writer. With a buffer size of 2, writing three characters forces a flush.
     */
    @Test
    void writeBeyondBuffer_TriggersFlush() throws IOException {
        // given
        // 1st char, buffer not full
        fastWriter.write('A');
        // 2nd char, buffer now full
        fastWriter.write('B');
        // when – writing the 3rd character forces flush of the previous two chars
        fastWriter.write('C');
        // then – the underlying writer should have been called exactly once.
        verify(mockWriter, times(1)).write(any(char[].class), eq(0), anyInt());
    }

    /**
     * After the FastWriter has been closed, any subsequent write operation must throw
     * an IOException indicating that the stream is closed.
     */
    @Test
    void writeAfterClose_ThrowsIOException() throws IOException {
        // given
        fastWriter.close();
        // when / then
        assertThrows(IOException.class, () -> fastWriter.write('Z'));
    }

    /**
     * The constructor must reject non‑positive buffer sizes.
     */
//     @Test
//     void constructorWithNonPositiveBufferSize_ThrowsIllegalArgumentException() {
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> new FastWriter(mockWriter, 0));
//         assertThrows(IllegalArgumentException.class, () -> new FastWriter(mockWriter, -5));
//     }

    /**
     * Group: NullOutputStream
     * When the internal Writer {@code out} is null, {@code write(int)} must
     * throw an {@link IOException} with the exact message defined in the
     * implementation.
     */
    @Test
    void write_WhenOutIsNull_ThrowsIOException() throws Exception {
        // make the private field 'out' null via reflection
        setPrivateField(fastWriter, "out", null);
        IOException ex = assertThrows(IOException.class, () -> fastWriter.write(65));
        assertEquals("FastWriter stream is closed.", ex.getMessage());
    }

    /**
     * Group: BufferOverflow
     * Simulate a full buffer (nextChar == cb.length).  The method should first
     * flush the buffer (delegating to the underlying writer) and then store
     * the new character at position 0.
     */
    @Test
    void write_WhenBufferFull_FlushesAndStoresChar() throws Exception {
        // make buffer full
        setPrivateField(fastWriter, "nextChar", getBufferLength(fastWriter));
        // write a character; this should trigger flushBuffer()
        fastWriter.write('a');
        // verify a flush occurred
        verify(mockWriter, times(1)).write(any(char[].class), eq(0), anyInt());
        // after flushing, the new character must be at index 0 and nextChar == 1
        char[] buf = (char[]) getPrivateField(fastWriter, "cb");
        int next = (int) getPrivateField(fastWriter, "nextChar");
        assertEquals('a', buf[0]);
        assertEquals(1, next);
    }

    /**
     * Group: NormalWrite
     * With space left in the buffer, the character should be stored and the
     * pointer advanced without any interaction with the underlying writer.
     */
    @Test
    void write_WithSpace_StoresCharWithoutFlushing() throws Exception {
        fastWriter.write('0');
        // No flush should have happened
        verifyNoInteractions(mockWriter);
        // Validate buffer state
        char[] buf = (char[]) getPrivateField(fastWriter, "cb");
        int next = (int) getPrivateField(fastWriter, "nextChar");
        assertEquals('0', buf[0]);
        assertEquals(1, next);
    }

    /**
     * Group: UnicodeTruncation
     * Values larger than the char range must be truncated to the low 16 bits.
     */
    @ParameterizedTest
    @ValueSource(ints = { 65537, 131073 })
    void write_LargeInt_TruncatesToLow16Bits(int input) throws Exception {
        fastWriter.write(input);
        char[] buf = (char[]) getPrivateField(fastWriter, "cb");
        int next = (int) getPrivateField(fastWriter, "nextChar");
        // low 16 bits of both numbers are 1
        assertEquals('\u0001', buf[0]);
        assertEquals(1, next);
    }

    /**
     * Group: NegativeValue
     * Negative ints are cast to char, producing the two's‑complement value.
     */
    @ParameterizedTest
    @CsvSource({ "-1, '\\uFFFF'", "-65, '\\uFFBF'" })
    void write_NegativeInt_CastsToChar(int input, String expectedCharLiteral) throws Exception {
        fastWriter.write(input);
        char expected = expectedCharLiteral.charAt(0);
        char[] buf = (char[]) getPrivateField(fastWriter, "cb");
        int next = (int) getPrivateField(fastWriter, "nextChar");
        assertEquals(expected, buf[0]);
        assertEquals(1, next);
    }

    /**
     * Group: MultipleWrites
     * Write three characters sequentially without causing overflow.
     */
//     @Test
//     void write_ThreeSequentialChars_NoOverflow() throws Exception {
//         // Use a larger buffer to avoid overflow
//         fastWriter = new FastWriter(mockWriter, 5);
//         fastWriter.write('A');
//         fastWriter.write('B');
//         fastWriter.write('C');
//         verifyNoInteractions(mockWriter);
//         char[] buf = (char[]) getPrivateField(fastWriter, "cb");
//         int next = (int) getPrivateField(fastWriter, "nextChar");
//         assertEquals('A', buf[0]);
//         assertEquals('B', buf[1]);
//         assertEquals('C', buf[2]);
//         assertEquals(3, next);
//     }

    /**
     * Group: FlushBufferException
     * Sub‑class FastWriter to make {@code flushBuffer()} throw an IOException.
     * When the buffer is full, the exception must propagate.
     */
//     @Test
//     void write_WhenFlushBufferThrows_PropagatesIOException() throws Exception {
//         FastWriter badWriter = new BadFastWriter(mockWriter, 2);
//         // Fill the buffer to trigger flush on next write
//         setPrivateField(badWriter, "nextChar", getBufferLength(badWriter));
//         IOException ex = assertThrows(IOException.class, () -> badWriter.write('a'));
//         assertEquals("forced flush failure", ex.getMessage());
//     }

    /**
     * Group: JustBeforeOverflow
     * When {@code nextChar == cb.length - 1}, the character should be stored
     * without flushing; the next write would cause a flush.
     */
    @Test
    void write_JustBeforeOverflow_StoresCharNoFlush() throws Exception {
        int lastIdx = getBufferLength(fastWriter) - 1;
        setPrivateField(fastWriter, "nextChar", lastIdx);
        fastWriter.write('x');
        verifyNoInteractions(mockWriter);
        char[] buf = (char[]) getPrivateField(fastWriter, "cb");
        int next = (int) getPrivateField(fastWriter, "nextChar");
        assertEquals('x', buf[lastIdx]);
        assertEquals(lastIdx + 1, next);
    }

    /**
     * Group: NullBuffer
     * If the internal character buffer {@code cb} is null, any attempt to
     * access {@code cb.length} must result in a {@link NullPointerException}.
     */
    @Test
    void write_WhenBufferIsNull_ThrowsNullPointerException() throws Exception {
        setPrivateField(fastWriter, "cb", null);
        assertThrows(NullPointerException.class, () -> fastWriter.write('A'));
    }
}