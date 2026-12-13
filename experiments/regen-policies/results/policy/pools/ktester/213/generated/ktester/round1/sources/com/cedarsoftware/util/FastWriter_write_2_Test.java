package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.io.IOException;
import java.io.StringWriter;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class FastWriter_write_2_Test {

    // small size to trigger all paths easily
    private static final int BUFFER_SIZE = 8;

    private StringWriter stringWriter;

    private FastWriter fastWriter;

    @BeforeEach
    void setupBeforeEach() {
        stringWriter = new StringWriter();
        fastWriter = new FastWriter(stringWriter, BUFFER_SIZE);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (fastWriter != null) {
            fastWriter.close();
        }
    }

    @Test
    void writeStringEmptyLengthDoesNothing() throws IOException {
        // len == 0
        fastWriter.write("any", 0, 0);
        // force any pending data out
        fastWriter.flush();
        assertEquals("", stringWriter.toString(), "Writing an empty slice should not modify the underlying writer");
    }

    @Test
    void writeStringFitsEntirelyInBuffer() throws IOException {
        // length 3 < BUFFER_SIZE (8)
        String src = "abc";
        fastWriter.write(src, 0, src.length());
        // Not flushed yet – buffer not full
        assertEquals("", stringWriter.toString(), "Data should stay in the internal buffer until it is full or flushed");
        fastWriter.flush();
        assertEquals(src, stringWriter.toString(), "After flush the whole string must be written");
    }

    @Test
    void writeStringExactlyFillsBufferCausesFlush() throws IOException {
        // BUFFER_SIZE = 8, write exactly 8 chars
        String src = "12345678";
        fastWriter.write(src, 0, src.length());
        // The implementation flushes when the buffer becomes full
        assertEquals(src, stringWriter.toString(), "When the buffer becomes full it should be flushed automatically");
    }

    @Test
    void writeStringMediumPath_BufferFillThenPartial() throws IOException {
        // Write a string longer than the buffer but not a multiple of it.
        // Buffer size = 8, we write 12 chars -> first 8 fill and flush, remaining 4 stay in buffer.
        // 12 chars
        String src = "ABCDEFGHIJKL";
        fastWriter.write(src, 0, src.length());
        // After the call the first 8 chars must already be in the underlying writer
        assertEquals("ABCDEFGH", stringWriter.toString(), "First full buffer should be flushed during the call");
        // The remaining 4 chars are still buffered
        fastWriter.flush();
        assertEquals(src, stringWriter.toString(), "After explicit flush the remaining characters must be written");
    }

    @Test
    void writeStringLargeMultipleBuffers() throws IOException {
        // Create a string that spans several full buffers plus a remainder.
        // Buffer size = 8, use 3 full buffers (24 chars) + 5 remainder = 29 chars.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 29; i++) {
            sb.append((char) ('a' + (i % 26)));
        }
        String src = sb.toString();
        fastWriter.write(src, 0, src.length());
        // After the call the underlying writer should contain all full‑buffer chunks
        // (24 characters). The last 5 characters are still buffered.
        assertEquals(src.substring(0, 24), stringWriter.toString(), "All complete buffer chunks must have been written directly");
        // Flush the remainder and verify the whole string appears
        fastWriter.flush();
        assertEquals(src, stringWriter.toString(), "After flush the trailing fragment must be written");
    }

    @Test
    void writeStringWithNonZeroOffset() throws IOException {
        String src = "HelloWorld";
        // Write only "World" (offset 5, length 5)
        fastWriter.write(src, 5, 5);
        fastWriter.flush();
        assertEquals("World", stringWriter.toString(), "Offset and length must be honoured");
    }

    @Test
    void writeStringWhenWriterClosedThrows() throws IOException {
        // closes underlying writer and marks FastWriter as closed
        fastWriter.close();
        assertThrows(IOException.class, () -> fastWriter.write("test", 0, 4), "Writing after close should throw IOException");
    }

    @Test
    void writeStringWithInvalidOffsetOrLengthThrows() {
        String src = "abc";
        // off negative
        assertThrows(StringIndexOutOfBoundsException.class, () -> fastWriter.write(src, -1, 2));
        // len negative
        assertThrows(StringIndexOutOfBoundsException.class, () -> fastWriter.write(src, 0, -2));
        // off+len exceeds string length
        assertThrows(StringIndexOutOfBoundsException.class, () -> fastWriter.write(src, 1, 5));
    }

    @Test
    void writeStringWhenInternalWriterIsNullThrows() throws Exception {
        // Use reflection to set the private field 'out' to null.
        Field outField = FastWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(fastWriter, null);
        IOException ex = assertThrows(IOException.class, () -> fastWriter.write("any", 0, 3));
        assertEquals("FastWriter stream is closed.", ex.getMessage(), "When the internal Writer `out` is null the method must abort with the correct message");
    }

    @Test
    void writeStringNullArgumentThrowsNPE() {
        // Cast null to String to avoid ambiguity with the char[] overload
        assertThrows(NullPointerException.class, () -> fastWriter.write((String) null, 0, 5), "Passing a null String should result in NullPointerException");
    }

    @Test
    void subsequentWritesMaintainBufferState() throws Exception {
        // First write – does not fill the buffer, so nothing is flushed yet.
        fastWriter.write("1234", 0, 4);
        assertEquals("", stringWriter.toString(), "After first partial write the underlying writer must still be empty");
        // Verify internal buffer state via reflection.
        Field nextCharField = FastWriter.class.getDeclaredField("nextChar");
        nextCharField.setAccessible(true);
        assertEquals(4, nextCharField.getInt(fastWriter), "After writing 4 chars nextChar should be 4");
        // Second write – completes the buffer, causing an automatic flush.
        fastWriter.write("5678", 0, 4);
        assertEquals("12345678", stringWriter.toString(), "When the buffer becomes full it must be flushed automatically");
        // After flush the buffer should be cleared (nextChar == 0)
        assertEquals(0, nextCharField.getInt(fastWriter), "Buffer should be cleared after automatic flush");
    }
}
