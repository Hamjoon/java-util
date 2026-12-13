package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLConnection;

/**
 * Unit test for {@link IOUtilities#getInputStream(URLConnection)}.
 * The test verifies that the method returns the exact InputStream provided by the
 * {@link URLConnection} mock and that the stream's contents are unchanged.
 */
public class IOUtilities_getInputStream_1_STest {

    @Test
    public void testGetInputStream() throws IOException {
        // Arrange: create a known byte array and a corresponding InputStream.
        byte[] expectedBytes = "Hello, IOUtilities!".getBytes("UTF-8");
        InputStream mockInputStream = new ByteArrayInputStream(expectedBytes);

        // Mock a URLConnection to return the above InputStream.
        URLConnection mockConnection = Mockito.mock(URLConnection.class);
        Mockito.when(mockConnection.getInputStream()).thenReturn(mockInputStream);

        // Act: invoke the method under test.
        InputStream resultStream = IOUtilities.getInputStream(mockConnection);

        // Assert: the returned stream should be the same instance that the mock provided.
        assertSame("The returned InputStream should be the same instance from the URLConnection",
                mockInputStream, resultStream);

        // Additionally, read the stream to ensure its contents are as expected.
        byte[] actualBytes = new byte[expectedBytes.length];
        int read = resultStream.read(actualBytes);
        assertEquals("All bytes should be read", expectedBytes.length, read);
        assertArrayEquals("Stream contents must match the expected bytes",
                expectedBytes, actualBytes);
    }
}
