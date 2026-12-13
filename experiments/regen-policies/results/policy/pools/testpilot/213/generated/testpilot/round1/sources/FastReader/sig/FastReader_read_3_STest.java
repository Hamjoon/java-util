package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

// com.cedarsoftware.util.FastReader
// public int read() throws IOException
public class FastReader_read_3_STest {

    @Test
    public void testRead() throws IOException {
        // Prepare a known byte sequence
        byte[] source = "FastReaderTest".getBytes(StandardCharsets.UTF_8);
        ByteArrayInputStream bais = new ByteArrayInputStream(source);

        // Create the FastReader under test
        FastReader fastReader = new FastReader(bais);

        // Read bytes one by one and collect them
        int[] readValues = new int[source.length];
        for (int i = 0; i < source.length; i++) {
            int value = fastReader.read();
            assertThat("Byte read should be non‑negative", value, Matchers.greaterThanOrEqualTo(0));
            readValues[i] = value;
        }

        // Verify that the bytes read match the original data
        for (int i = 0; i < source.length; i++) {
            assertEquals("Byte at position " + i + " differs", source[i] & 0xFF, readValues[i]);
        }

        // After all bytes are consumed, read() must return -1 (EOF)
        int eof = fastReader.read();
        assertEquals("After EOF, read() should return -1", -1, eof);
    }
}
