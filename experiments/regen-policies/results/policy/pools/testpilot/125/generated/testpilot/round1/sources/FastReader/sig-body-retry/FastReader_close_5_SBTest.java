package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;

/**
 * Tests the {@link FastReader#close()} method.
 */
public class FastReader_close_5_SBTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream and a FastReader that wraps it.
        // FastReader's constructor expects a Reader and two int parameters (buffer size, etc.).
        InputStream mockIn = Mockito.mock(InputStream.class);
        Reader wrappedReader = new InputStreamReader(mockIn);
        // The exact values for the int parameters are not important for this test;
        // they just need to satisfy the constructor signature.
        FastReader fastReader = new FastReader(wrappedReader, 1024, 0);

        // Act: close the FastReader once.
        fastReader.close();

        // Assert: the underlying InputStream's close() should have been invoked exactly once.
        Mockito.verify(mockIn, Mockito.times(1)).close();

        // Act again: call close a second time – FastReader should guard against a second close.
        fastReader.close();

        // Assert: no additional close() calls on the underlying InputStream.
        Mockito.verify(mockIn, Mockito.times(1)).close();
    }
}
