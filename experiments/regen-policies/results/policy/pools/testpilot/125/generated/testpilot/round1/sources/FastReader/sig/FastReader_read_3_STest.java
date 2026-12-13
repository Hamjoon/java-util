package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link FastReader#read()}.
 */
public class FastReader_read_3_STest {

    @Test
    public void testRead() throws Exception {
        // ----- Normal operation: read all characters and then EOF -----
        String data = "xyz";
        InputStream source = new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8));
        FastReader reader = new FastReader(source);

        assertEquals('x', reader.read());
        assertEquals('y', reader.read());
        assertEquals('z', reader.read());
        // End of stream should be indicated by -1
        assertEquals(-1, reader.read());

        // ----- Exceptional operation: underlying stream throws IOException -----
        InputStream badStream = Mockito.mock(InputStream.class);
        Mockito.when(badStream.read()).thenThrow(new IOException("forced"));

        FastReader badReader = new FastReader(badStream);
        try {
            badReader.read();
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertEquals("forced", e.getMessage());
        }
    }
}
