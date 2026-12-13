package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class FastWriter_write_3_SBTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: underlying writer and FastWriter instance
        StringWriter underlying = new StringWriter();
        FastWriter fastWriter = new FastWriter(underlying);

        // Act: write a substring (offset 5, length 10) of the source string
        String source = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        fastWriter.write(source, 5, 10); // expected "FGHIJKLMNO"
        fastWriter.flush(); // ensure any buffered data is pushed to the underlying writer

        // Assert: the underlying writer contains exactly the expected substring
        assertEquals("FGHIJKLMNO", underlying.toString());

        // Act & Assert: after closing the FastWriter, further writes must throw IOException
        fastWriter.close();
        try {
            fastWriter.write(source, 0, 1);
            fail("Expected IOException when writing to a closed FastWriter");
        } catch (IOException e) {
            assertEquals("FastWriter stream is closed.", e.getMessage());
        }
    }
}
