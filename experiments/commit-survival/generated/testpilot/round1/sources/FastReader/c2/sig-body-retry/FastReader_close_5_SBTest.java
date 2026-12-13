package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.Reader;
import java.lang.reflect.Field;

/**
 * Tests the {@code close()} method of {@link FastReader}.
 * The test verifies that:
 * <ul>
 *   <li>The underlying {@code Reader} is closed exactly once.</li>
 *   <li>The internal {@code in} field is set to {@code null} after closing.</li>
 * </ul>
 */
public class FastReader_close_5_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock Reader and a FastReader that wraps it.
        Reader mockReader = Mockito.mock(Reader.class);
        // FastReader's constructor requires a buffer size and a push‑back size.
        FastReader fastReader = new FastReader(mockReader, 1024, 0);

        // Act: close the FastReader.
        fastReader.close();

        // Assert: the underlying Reader's close() method was invoked once.
        Mockito.verify(mockReader, Mockito.times(1)).close();

        // Assert: the private field 'in' has been cleared (set to null).
        Field inField = FastReader.class.getDeclaredField("in");
        inField.setAccessible(true);
        Object internalReader = inField.get(fastReader);
        assertNull("FastReader should set its internal 'in' field to null after close()", internalReader);
    }
}
