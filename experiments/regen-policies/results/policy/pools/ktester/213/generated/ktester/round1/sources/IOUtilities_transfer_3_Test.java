package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_3_Test {

    /**
     * Sample data used by several tests.
     */
    private static final byte[] SAMPLE_DATA = "The quick brown fox jumps over the lazy dog".getBytes();

    /**
     * Input stream that will be recreated for each test.
     */
    private InputStream input;

    /**
     * Output stream that will be recreated for each test.
     */
    private ByteArrayOutputStream output;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh streams for each test to avoid cross‑test contamination.
        input = new ByteArrayInputStream(SAMPLE_DATA);
        output = new ByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the streams – IOUtilities.close is not used here to keep the test
        // independent of that utility method.
        input.close();
        output.close();
    }

    /**
     * Verifies that a normal transfer copies all bytes from the input to the output.
     */
    @Test
    void testTransferCopiesAllBytes() throws IOException {
        // given – input and output are prepared in @BeforeEach
        // when
        IOUtilities.transfer(input, output);
        // then
        assertArrayEquals(SAMPLE_DATA, output.toByteArray(), "The output stream should contain exactly the bytes from the input stream");
    }

    /**
     * Verifies that transferring an empty stream results in an empty output.
     */
    @Test
    void testTransferEmptyInput() throws IOException {
        // given
        input = new ByteArrayInputStream(new byte[0]);
        // when
        IOUtilities.transfer(input, output);
        // then
        assertEquals(0, output.size(), "Transferring an empty InputStream should produce an empty OutputStream");
    }

    /**
     * Verifies that the method correctly handles data larger than the internal buffer size.
     */
    @Test
    void testTransferLargerThanBuffer() throws IOException {
        // Determine the internal buffer size used by IOUtilities via reflection.
        int bufferSize;
        try {
            Field field = IOUtilities.class.getDeclaredField("TRANSFER_BUFFER");
            field.setAccessible(true);
            bufferSize = field.getInt(null);
        } catch (Exception e) {
            // If reflection fails, fall back to the documented default (32 768 bytes).
            bufferSize = 32_768;
        }
        // given – create data 3× the internal buffer
        int largeSize = bufferSize * 3;
        byte[] largeData = new byte[largeSize];
        for (int i = 0; i < largeSize; i++) {
            largeData[i] = (byte) (i % 256);
        }
        input = new ByteArrayInputStream(largeData);
        // when
        IOUtilities.transfer(input, output);
        // then
        assertArrayEquals(largeData, output.toByteArray(), "All bytes, including those requiring multiple buffer reads, must be transferred");
    }

    /**
     * Ensures that a null InputStream results in an IllegalArgumentException (via Convention.throwIfNull).
     */
    @Test
    void testTransferNullInputThrows() {
        // given
        InputStream nullInput = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.transfer(nullInput, output), "Passing a null InputStream should throw IllegalArgumentException");
        assertTrue(ex.getMessage().contains("InputStream cannot be null"));
    }

    /**
     * Ensures that a null OutputStream results in an IllegalArgumentException (via Convention.throwIfNull).
     */
    @Test
    void testTransferNullOutputThrows() {
        // given
        OutputStream nullOutput = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.transfer(input, nullOutput), "Passing a null OutputStream should throw IllegalArgumentException");
        assertTrue(ex.getMessage().contains("OutputStream cannot be null"));
    }
}
