package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.Reader;
import java.lang.reflect.Field;

/**
 * Tests the {@link FastReader#close()} method to ensure it closes the underlying
 * {@code Reader} and nulls the internal reference.
 */
public class FastReader_close_5_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock Reader and a FastReader that wraps it.
        // FastReader's constructor requires a Reader and two int parameters
        // (buffer size and a secondary size/limit). Use reasonable defaults.
        Reader mockReader = Mockito.mock(Reader.class);
        FastReader fastReader = new FastReader(mockReader, 1024, 0);

        // Verify the internal 'in' field is initially non‑null
        Field inField = FastReader.class.getDeclaredField("in");
        inField.setAccessible(true);
        assertNotNull("Internal reader should be set before close()", inField.get(fastReader));

        // Act: close the FastReader
        fastReader.close();

        // Assert: the underlying Reader's close() was invoked exactly once
        Mockito.verify(mockReader, Mockito.times(1)).close();

        // Assert: the internal 'in' field has been cleared (set to null)
        assertNull("Internal reader should be null after close()", inField.get(fastReader));
    }
}
