package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import java.io.StringWriter;
import static org.junit.Assert.*;

public class FastWriter_write_2_STest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a FastWriter that writes into a StringWriter
        StringWriter underlying = new StringWriter();
        FastWriter writer = new FastWriter(underlying);
        char[] source = "HelloWorld".toCharArray();

        // Act: write a slice of the array (offset 2, length 5) -> "lloWo"
        writer.write(source, 2, 5);

        // Assert: the underlying writer contains exactly the slice that was written
        assertEquals("lloWo", underlying.toString());

        // Act again: write another slice to ensure subsequent writes are appended correctly
        writer.write(source, 0, 3); // writes "Hel"

        // Assert: the buffer now contains the concatenation of both writes
        assertEquals("lloWoHel", underlying.toString());
    }
}
