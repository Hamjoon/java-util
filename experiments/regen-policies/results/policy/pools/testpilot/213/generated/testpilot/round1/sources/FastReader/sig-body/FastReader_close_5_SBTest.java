package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.Reader;
import java.lang.reflect.Field;

/**
 * Tests the {@code close()} method of {@link FastReader}.
 * The test verifies that the underlying {@link Reader} is closed
 * and that the internal reference is cleared (set to {@code null}).
 */
public class FastReader_close_5_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock Reader and a FastReader that wraps it
        Reader mockReader = Mockito.mock(Reader.class);
        FastReader fastReader = new FastReader(mockReader);

        // Act: close the FastReader
        fastReader.close();

        // Assert: the underlying Reader's close() method was invoked exactly once
        Mockito.verify(mockReader, Mockito.times(1)).close();

        // Assert: the private field 'in' inside FastReader is now null
        Field inField = FastReader.class.getDeclaredField("in");
        inField.setAccessible(true);
        Object inValue = inField.get(fastReader);
        assertNull("FastReader should null out its internal 'in' field after close()", inValue);
    }
}
