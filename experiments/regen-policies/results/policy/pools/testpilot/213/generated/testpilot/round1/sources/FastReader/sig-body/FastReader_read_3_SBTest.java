package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.io.IOException;

public class FastReader_read_3_SBTest {

    @Test
    public void testRead() throws IOException {
        // Prepare a source with known content
        String source = "Hello, World!";
        StringReader stringReader = new StringReader(source);
        FastReader fastReader = new FastReader(stringReader);

        // Read each character and verify it matches the source
        for (int i = 0; i < source.length(); i++) {
            int expected = source.charAt(i);
            int actual = fastReader.read();
            assertEquals("Character at position " + i + " should match", expected, actual);
        }

        // After all characters are consumed, read() must return -1 (EOF)
        int eof = fastReader.read();
        assertEquals("After EOF, read() should return -1", -1, eof);
    }
}
