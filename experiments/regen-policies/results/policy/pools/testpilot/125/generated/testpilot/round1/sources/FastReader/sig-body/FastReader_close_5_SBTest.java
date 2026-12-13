package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;

/**
 * Tests the {@link FastReader#close()} method.
 */
public class FastReader_close_5_SBTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream and a FastReader that wraps it
        InputStream mockIn = Mockito.mock(InputStream.class);
        FastReader reader = new FastReader(mockIn);

        // Act: close the FastReader once
        reader.close();

        // Assert: the underlying InputStream's close() should have been invoked exactly once
        Mockito.verify(mockIn, Mockito.times(1)).close();

        // Act again: call close a second time – FastReader should guard against a second close
        reader.close();

        // Assert: no additional close() calls on the underlying InputStream
        Mockito.verify(mockIn, Mockito.times(1)).close();
    }
}
