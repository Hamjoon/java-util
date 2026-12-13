package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link FastReader#close()}.
 *
 * The original test attempted to use a non‑existent constructor
 * {@code new FastReader(InputStream)}.  The actual {@code FastReader}
 * class only provides a constructor that takes a {@link Reader}
 * together with two integer parameters (buffer size and push‑back size).
 * This version creates an {@link InputStreamReader} around the mocked
 * {@link InputStream} and supplies reasonable default values for the
 * integer arguments.  The rest of the test remains unchanged.
 */
public class FastReader_close_5_SBUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock InputStream and a FastReader that wraps it
        InputStream mockIn = Mockito.mock(InputStream.class);
        Reader mockReader = new InputStreamReader(mockIn);
        // FastReader requires a Reader plus two int arguments (buffer size, push‑back size)
        FastReader reader = new FastReader(mockReader, 8192, 2);

        // Act: close the reader the first time
        reader.close();

        // Assert: the underlying InputStream's close() was invoked exactly once
        Mockito.verify(mockIn, Mockito.times(1)).close();

        // Use reflection to verify that the private field 'in' is now null
        Field inField = FastReader.class.getDeclaredField("in");
        inField.setAccessible(true);
        Object internalIn = inField.get(reader);
        assertNull("FastReader should set its internal InputStream to null after close()", internalIn);

        // Act: close the reader a second time – should be a no‑op and not throw
        reader.close();

        // Assert: close() on the underlying stream should still have been called only once
        Mockito.verify(mockIn, Mockito.times(1)).close();
    }
}
