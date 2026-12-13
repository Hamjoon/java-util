package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link FastReader#read()}.
 */
public class FastReader_read_3_STest {

    @Test
    public void testRead() throws Exception {
        // ----- Normal operation: read all characters and then EOF -----
        String data = "xyz";
        ByteArrayInputStream source = new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8));
        Reader sourceReader = new InputStreamReader(source, StandardCharsets.UTF_8);
        // FastReader expects a Reader plus two int parameters (buffer size and push‑back size)
        FastReader reader = new FastReader(sourceReader, 1024, 0);

        assertEquals('x', reader.read());
        assertEquals('y', reader.read());
        assertEquals('z', reader.read());
        // End of stream should be indicated by -1
        assertEquals(-1, reader.read());

        // ----- Exceptional operation: underlying stream throws IOException -----
        Reader badReaderMock = Mockito.mock(Reader.class);
        Mockito.when(badReaderMock.read()).thenThrow(new IOException("forced"));

        FastReader badReader = new FastReader(badReaderMock, 1024, 0);
        try {
            badReader.read();
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertEquals("forced", e.getMessage());
        }
    }
}
