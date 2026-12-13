package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;

public class FastReader_close_5_SUTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream and wrap it with FastReader
        InputStream mockIn = Mockito.mock(InputStream.class);
        FastReader reader = new FastReader(mockIn);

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
