package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.Writer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class FastWriter_write_Test {

    // forces a flush on the 3rd write
    private static final int SMALL_BUFFER = 2;

    @Mock
    private Writer // mocked underlying writer
    mockOut;

    // instance under test
    private FastWriter fastWriter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a FastWriter that wraps the mocked Writer with a tiny buffer.
        fastWriter = new FastWriter(mockOut, SMALL_BUFFER);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the writer is closed after each test to avoid side‑effects.
        try {
            fastWriter.close();
        } catch (IOException ignored) {
        }
    }

    /**
     * Helper to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void writeWhenBufferNotFull_ShouldStoreCharWithoutFlushing() {
        assertDoesNotThrow(() -> fastWriter.write('x'));
        // Because the buffer size is 2 and we have written only one character,
        // the underlying Writer must not have been interacted with yet.
        verifyNoInteractions(mockOut);
    }

    @Test
    void writeWhenBufferBecomesFull_ShouldFlushBuffer() throws IOException {
        // Fill the buffer to its capacity.
        // 1st char
        fastWriter.write('a');
        // 2nd char – buffer now full
        fastWriter.write('b');
        // The third write should trigger a flush of the first two characters.
        // 3rd char – causes flush before storing
        fastWriter.write('c');
        // Verify that the underlying writer received exactly one write call
        // with the first two characters that filled the buffer.
        verify(mockOut, times(1)).write(any(char[].class), eq(0), eq(SMALL_BUFFER));
        // No further writes should have been performed yet.
        verifyNoMoreInteractions(mockOut);
    }

    @Test
    void writeAfterClose_ShouldThrowIOException() throws IOException {
        // Close the FastWriter – this should set the internal 'out' to null.
        fastWriter.close();
        IOException ex = assertThrows(IOException.class, () -> fastWriter.write('z'));
        assertEquals("FastWriter stream is closed.", ex.getMessage());
    }

    @Test
    void writeWhenInternalWriterIsNull_ShouldThrowIOException() {
        // Simulate a closed writer by setting the internal 'out' to null.
        setPrivateField(fastWriter, "out", null);
        IOException ex = assertThrows(IOException.class, () -> fastWriter.write(65));
        assertEquals("FastWriter stream is closed.", ex.getMessage());
    }

    @Test
    void normalWriteSingleCharacter_ShouldAppendToBuffer() throws Exception {
        // Buffer is empty initially.
        // 'A'
        fastWriter.write(65);
        char[] buffer = (char[]) getPrivateField(fastWriter, "cb");
        int next = (int) getPrivateField(fastWriter, "nextChar");
        assertEquals('A', buffer[0], "First slot of buffer should contain 'A'");
        assertEquals(1, next, "nextChar should be incremented to 1");
        verifyNoInteractions(mockOut);
    }

    @Test
    void writeWhenBufferHasExactlyOneSlotLeft_ShouldStoreWithoutFlushing() throws Exception {
        // Position the cursor at the last free slot.
        char[] buffer = (char[]) getPrivateField(fastWriter, "cb");
        setPrivateField(fastWriter, "nextChar", buffer.length - 1);
        // 'B'
        fastWriter.write(66);
        int next = (int) getPrivateField(fastWriter, "nextChar");
        assertEquals(buffer.length, next, "nextChar should now equal buffer length");
        assertEquals('B', buffer[buffer.length - 1], "Last slot should contain 'B'");
        verifyNoInteractions(mockOut);
    }

    @Test
    void bufferFullWriteTriggersFlushAndStoresNewChar() throws Exception {
        // Fill the buffer completely.
        char[] buffer = (char[]) getPrivateField(fastWriter, "cb");
        setPrivateField(fastWriter, "nextChar", buffer.length);
        // The next write must cause a flush before storing the new char.
        // 'C'
        fastWriter.write(67);
        // Verify flush happened (one write to underlying writer).
        verify(mockOut, times(1)).write(eq(buffer), eq(0), eq(buffer.length));
        verifyNoMoreInteractions(mockOut);
        // After flushing, the new char should be at position 0 and nextChar == 1.
        int next = (int) getPrivateField(fastWriter, "nextChar");
        assertEquals(1, next, "nextChar should be 1 after flushing and storing new char");
        assertEquals('C', buffer[0], "First slot should now contain 'C'");
    }

    @ParameterizedTest(name = "writeHighUnicode_{0}")
    // 0x10FFFF
    @ValueSource(ints = { 1114111 })
    void writeWithHighUnicodeCodePoint_ShouldStoreTruncatedChar(int codePoint) throws Exception {
        fastWriter.write(codePoint);
        char[] buffer = (char[]) getPrivateField(fastWriter, "cb");
        assertEquals('\uFFFF', buffer[0], "Char should be truncated to lower 16 bits (\\uFFFF)");
        int next = (int) getPrivateField(fastWriter, "nextChar");
        assertEquals(1, next);
    }

    @ParameterizedTest(name = "writeWithNegativeInt_{0}")
    @ValueSource(ints = { -1 })
    void writeWithNegativeInteger_ShouldStoreTruncatedChar(int value) throws Exception {
        fastWriter.write(value);
        char[] buffer = (char[]) getPrivateField(fastWriter, "cb");
        assertEquals('\uFFFF', buffer[0], "Negative int should be cast to char resulting in \\uFFFF");
        int next = (int) getPrivateField(fastWriter, "nextChar");
        assertEquals(1, next);
    }

    @Test
    void writeAfterExplicitCloseViaReflection_ShouldThrowIOException() {
        // Manually nullify the internal writer (simulating close).
        setPrivateField(fastWriter, "out", null);
        IOException ex = assertThrows(IOException.class, () -> fastWriter.write(68));
        assertEquals("FastWriter stream is closed.", ex.getMessage());
    }

    @Test
    void writeWhenInternalBufferIsNull_ShouldThrowNullPointerException() {
        setPrivateField(fastWriter, "cb", null);
        assertThrows(NullPointerException.class, () -> fastWriter.write(65));
    }

    @Test
    void writeWithZeroLengthBuffer_ShouldThrowArrayIndexOutOfBoundsException() {
        setPrivateField(fastWriter, "cb", new char[0]);
        setPrivateField(fastWriter, "nextChar", 0);
        // The method will call flushBuffer (which does nothing for zero‑length)
        // and then attempt to store at index 0 → AIOOBE.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastWriter.write(65));
    }

    @Test
    void flushBufferIOExceptionPropagation_ShouldPropagateIOException() throws Exception {
        // Fill the buffer so a flush will be required.
        char[] buffer = (char[]) getPrivateField(fastWriter, "cb");
        setPrivateField(fastWriter, "nextChar", buffer.length);
        // Configure the mock writer to throw when FastWriter tries to write the buffer.
        doThrow(new IOException("boom")).when(mockOut).write(any(char[].class), anyInt(), anyInt());
        IOException ex = assertThrows(IOException.class, () -> fastWriter.write(65));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void writeWithNegativeNextChar_ShouldThrowArrayIndexOutOfBoundsException() throws Exception {
        // Set nextChar to a negative value.
        setPrivateField(fastWriter, "nextChar", -1);
        // Buffer is non‑null, so the method will skip the flush check and try to write at index -1.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastWriter.write(65));
    }
}
