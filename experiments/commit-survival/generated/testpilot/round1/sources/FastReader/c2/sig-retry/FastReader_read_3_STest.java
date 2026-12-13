package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.io.IOException;

/**
 * Fixed test for {@link FastReader#read()}.
 * The original test failed because {@code FastReader} does not have a
 * single‑argument constructor; it requires a {@code Reader} plus two
 * integer parameters (buffer size and push‑back size).  Supplying reasonable
 * defaults (e.g., a 1 KB buffer and a push‑back size of 0) resolves the
 * compilation error while preserving the original test intent.
 */
public class FastReader_read_3_STest {

    @Test
    public void testRead() throws IOException {
        // Arrange: create a FastReader that reads from a known string.
        // The constructor signature is FastReader(Reader in, int bufferSize, int pushbackSize).
        String source = "ABC";
        FastReader reader = new FastReader(new StringReader(source), 1024, 0);

        // Act & Assert: read characters one by one and verify the returned int values.
        int first = reader.read();
        assertEquals('A', first);

        int second = reader.read();
        assertEquals('B', second);

        int third = reader.read();
        assertEquals('C', third);

        // After the last character, read() should return -1 (EOF).
        int eof = reader.read();
        assertEquals(-1, eof);
    }
}
