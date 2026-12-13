package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLConnection;

/**
 * Unit test for {@link IOUtilities#getInputStream(URLConnection)}.
 * The test verifies that the method returns an InputStream that yields the same
 * bytes as the one supplied by the {@link URLConnection} mock.  The original
 * implementation wraps the stream in a {@link BufferedInputStream}, so the
 * test no longer checks for object identity but for content equality.
 */
public class IOUtilities_getInputStream_1_STest {

    @Test
    public void testGetInputStream() throws IOException {
        // Arrange: create a known byte array and a corresponding InputStream.
        byte[] expectedBytes = "Hello, IOUtilities!".getBytes("UTF-8");
        InputStream originalStream = new ByteArrayInputStream(expectedBytes);

        // Mock a URLConnection to return the above InputStream.
        URLConnection mockConnection = Mockito.mock(URLConnection.class);
        Mockito.when(mockConnection.getInputStream()).thenReturn(originalStream);

        // Act: invoke the method under test.
        InputStream resultStream = IOUtilities.getInputStream(mockConnection);

        // Assert: the returned stream should not be null.
        assertNotNull("IOUtilities.getInputStream should not return null", resultStream);

        // The implementation wraps the original stream in a BufferedInputStream.
        // Verify that the wrapper type is as expected (optional, but useful).
        assertTrue("Returned stream should be a BufferedInputStream",
                resultStream instanceof BufferedInputStream);

        // Read the stream and verify its contents match the expected bytes.
        byte[] actualBytes = new byte[expectedBytes.length];
        int read = resultStream.read(actualBytes);
        assertEquals("All bytes should be read", expectedBytes.length, read);
        assertArrayEquals("Stream contents must match the expected bytes",
                expectedBytes, actualBytes);
    }
}
