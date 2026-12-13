package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;

public class FastReader_close_5_SUTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream and wrap it with a Reader that FastReader expects
        InputStream mockIn = Mockito.mock(InputStream.class);
        Reader mockReader = new InputStreamReader(mockIn);

        // FastReader requires a Reader, a buffer size and a max line length.
        // Use typical defaults (8 KB buffer, unlimited line length = -1).
        FastReader reader = new FastReader(mockReader, 8192, -1);

        // Pre‑condition: the underlying stream has not been closed yet
        Mockito.verify(mockIn, Mockito.never()).close();

        // Act: close the FastReader once
        reader.close();

        // Assert: the underlying InputStream's close() should have been invoked exactly once
        Mockito.verify(mockIn, Mockito.times(1)).close();

        // Act: close the FastReader a second time (idempotent behavior)
        reader.close();

        // Assert: no additional close() calls on the underlying stream
        Mockito.verify(mockIn, Mockito.times(1)).close();
    }
}
