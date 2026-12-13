package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import java.io.Reader;
import java.io.IOException;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link FastReader#close()} method.
 */
public class FastReader_close_5_SUTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock Reader that FastReader will delegate to.
        Reader mockReader = Mockito.mock(Reader.class);

        // Act: instantiate FastReader with the mock and close it.
        FastReader fastReader = new FastReader(mockReader);
        fastReader.close();

        // Assert: the underlying Reader's close() should have been invoked exactly once.
        Mockito.verify(mockReader, Mockito.times(1)).close();

        // Act: close again to verify that a second close does not throw an exception
        // and that the implementation handles repeated calls gracefully.
        fastReader.close();

        // Assert: at most two invocations of close() on the underlying Reader are allowed.
        // (Some implementations may be idempotent and ignore the second call.)
        Mockito.verify(mockReader, Mockito.atMost(2)).close();
    }
}
