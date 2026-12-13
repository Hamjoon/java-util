package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.io.Writer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FastWriter_write_2_Test {

    // -----------------------------------------------------------------
    @Mock
    private Writer // mocked underlying writer
    mockWriter;

    // instance under test
    private FastWriter fastWriter;

    /**
     * Initialise a fresh {@link FastWriter} before each test.
     * The buffer size is deliberately kept small (4 chars) so that we can
     * force a buffer‑flush during the write operation.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The FastWriter constructor used in the original project is
        // FastWriter(Writer out, int bufferSize).  We rely on that signature.
        fastWriter = new FastWriter(mockWriter, 4);
    }

    /**
     * Reset the mock after each test to avoid cross‑test interference.
     */
    @AfterEach
    void teardownAfterEach() {
        // Clears any recorded interactions on the mock.
        clearInvocations(mockWriter);
    }

    @Test
    @DisplayName("write(String,off,len) flushes buffer when data exceeds buffer size")
    void write_ShouldFlushWhenBufferOverflows() throws IOException {
        // GIVEN
        // 7 characters, buffer size is 4 → overflow expected
        String data = "ABCDEFG";
        // WHEN
        fastWriter.write(data, 0, data.length());
        // THEN
        // The internal buffer should have overflowed at least once, causing a call to
        // Writer.write(char[],int,int).  We verify that the mock was invoked at least once.
        verify(mockWriter, atLeastOnce()).write(any(char[].class), eq(0), anyInt());
    }

    @Test
    @DisplayName("write(String,off,len) writes to underlying writer only on explicit flush")
    void write_ShouldDeferWriteUntilFlushWhenDataFitsBuffer() throws IOException {
        // GIVEN
        // Use a larger buffer so that the whole string fits without auto‑flush.
        fastWriter = new FastWriter(mockWriter, 20);
        // 10 characters < buffer size 20
        String data = "HelloWorld";
        // WHEN
        fastWriter.write(data, 0, data.length());
        // THEN
        // No interaction with the underlying writer yet because the buffer has not been flushed.
        verifyNoInteractions(mockWriter);
        // WHEN – explicit flush
        fastWriter.flush();
        // THEN – now the underlying writer should receive exactly the characters we wrote.
        ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
        verify(mockWriter).write(captor.capture(), eq(0), eq(data.length()));
        assertArrayEquals(data.toCharArray(), captor.getValue(), "Flushed characters must match the original string");
    }

    @Test
    @DisplayName("Null output stream → throws IOException")
    void write_NullOutputStream_ThrowsIOException() throws Exception {
        // Simulate a closed FastWriter by setting its private 'out' field to null.
        Field outField = FastWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(fastWriter, null);
        IOException ex = assertThrows(IOException.class, () -> fastWriter.write("any", 0, 3));
        assertEquals("FastWriter stream is closed.", ex.getMessage());
    }

    @Test
    @DisplayName("Simple write within buffer – no flush until explicit flush")
    void write_SimpleWriteWithinBuffer_NoFlushUntilExplicit() throws Exception {
        fastWriter = new FastWriter(mockWriter, 10);
        String src = "HelloWorld";
        // "Hello"
        fastWriter.write(src, 0, 5);
        // No interaction yet
        verifyNoInteractions(mockWriter);
        // Verify internal buffer state (nextChar == 5)
        Field nextCharField = FastWriter.class.getDeclaredField("nextChar");
        nextCharField.setAccessible(true);
        assertEquals(5, nextCharField.getInt(fastWriter));
        // Flush and verify the correct characters were written
        fastWriter.flush();
        ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
        verify(mockWriter).write(captor.capture(), eq(0), eq(5));
        assertArrayEquals("Hello".toCharArray(), captor.getValue());
    }

    @Test
    @DisplayName("Write that exactly fills buffer – triggers immediate flush")
    void write_ExactBufferFill_TriggersFlush() throws Exception {
        fastWriter = new FastWriter(mockWriter, 10);
        // 10 chars
        String src = "ABCDEFGHIJ";
        fastWriter.write(src, 0, 10);
        // The buffer should have been flushed once during the write.
        ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
        verify(mockWriter).write(captor.capture(), eq(0), eq(10));
        assertArrayEquals(src.toCharArray(), captor.getValue());
        // After flushing, nextChar must be reset to 0.
        Field nextCharField = FastWriter.class.getDeclaredField("nextChar");
        nextCharField.setAccessible(true);
        assertEquals(0, nextCharField.getInt(fastWriter));
    }

    @Test
    @DisplayName("Write larger than buffer – multiple flushes and final flush")
    void write_LargerThanBuffer_MultipleFlushes() throws Exception {
        fastWriter = new FastWriter(mockWriter, 5);
        // 26 chars
        String src = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        fastWriter.write(src, 0, src.length());
        // Explicit flush should write the remaining character.
        fastWriter.flush();
        // Capture all write calls
        ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
        verify(mockWriter, atLeastOnce()).write(captor.capture(), anyInt(), anyInt());
        // Reconstruct the concatenated output
        List<char[]> allChunks = captor.getAllValues();
        StringBuilder rebuilt = new StringBuilder();
        for (char[] chunk : allChunks) {
            rebuilt.append(chunk);
        }
        // The built string may contain trailing null characters from the buffer; trim to the expected length.
        assertEquals(src, rebuilt.substring(0, src.length()));
    }

    @Test
    @DisplayName("Write with zero length – no operation")
    void write_ZeroLength_NoOp() throws Exception {
        fastWriter = new FastWriter(mockWriter, 10);
        fastWriter.write("any", 1, 0);
        verifyNoInteractions(mockWriter);
        // Ensure buffer state unchanged (nextChar == 0)
        Field nextCharField = FastWriter.class.getDeclaredField("nextChar");
        nextCharField.setAccessible(true);
        assertEquals(0, nextCharField.getInt(fastWriter));
    }

    @Test
    @DisplayName("Write with non‑zero offset – correct slice is copied")
    void write_NonZeroOffset_CopiesCorrectSlice() throws Exception {
        fastWriter = new FastWriter(mockWriter, 10);
        String src = "0123456789";
        // expects "3456"
        fastWriter.write(src, 3, 4);
        // No flush yet
        verifyNoInteractions(mockWriter);
        // Flush and verify written characters
        fastWriter.flush();
        ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
        verify(mockWriter).write(captor.capture(), eq(0), eq(4));
        assertArrayEquals("3456".toCharArray(), captor.getValue());
    }

    @Test
    @DisplayName("Write when buffer already partially filled – causes flush on overflow")
    void write_PartiallyFilledBuffer_TriggersFlushOnOverflow() throws Exception {
        fastWriter = new FastWriter(mockWriter, 5);
        // Fill buffer partially with "AB"
        fastWriter.write("AB", 0, 2);
        // Buffer now has 2 chars, nextChar == 2
        // total 5 → should flush
        fastWriter.write("XYZ", 0, 3);
        // Verify that a flush happened during the second write
        ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
        verify(mockWriter).write(captor.capture(), eq(0), eq(5));
        assertArrayEquals("ABXYZ".toCharArray(), captor.getValue());
        // Buffer should be empty after the flush
        Field nextCharField = FastWriter.class.getDeclaredField("nextChar");
        nextCharField.setAccessible(true);
        assertEquals(0, nextCharField.getInt(fastWriter));
    }

    @Test
    @DisplayName("Negative offset – propagates StringIndexOutOfBoundsException")
    void write_NegativeOffset_ThrowsException() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> fastWriter.write("test", -1, 2));
    }

    @Test
    @DisplayName("Negative length – propagates StringIndexOutOfBoundsException")
    void write_NegativeLength_ThrowsException() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> fastWriter.write("test", 0, -3));
    }

    @Test
    @DisplayName("Offset + length beyond string length – throws StringIndexOutOfBoundsException")
    void write_OffsetLengthBeyondString_ThrowsException() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> fastWriter.write("short", 3, 5));
    }

    @Test
    @DisplayName("Null string argument – throws NullPointerException")
    void write_NullString_ThrowsNullPointerException() {
        // Cast null to String to disambiguate the overloaded write methods.
        assertThrows(NullPointerException.class, () -> fastWriter.write((String) null, 0, 1));
    }
}
