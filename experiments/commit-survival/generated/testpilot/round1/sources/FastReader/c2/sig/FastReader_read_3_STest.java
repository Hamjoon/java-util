package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.io.IOException;

public class FastReader_read_3_STest {

    @Test
    public void testRead() throws IOException {
        // Arrange: create a FastReader that reads from a known string
        String source = "ABC";
        FastReader reader = new FastReader(new StringReader(source));

        // Act & Assert: read characters one by one and verify the returned int values
        int first = reader.read();
        assertEquals('A', first);

        int second = reader.read();
        assertEquals('B', second);

        int third = reader.read();
        assertEquals('C', third);

        // After the last character, read() should return -1 (EOF)
        int eof = reader.read();
        assertEquals(-1, eof);
    }
}
