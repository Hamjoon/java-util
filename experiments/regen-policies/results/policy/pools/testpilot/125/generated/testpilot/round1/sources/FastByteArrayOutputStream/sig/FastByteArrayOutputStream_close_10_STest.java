package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Tests for {@link FastByteArrayOutputStream#close()}.
 */
public class FastByteArrayOutputStream_close_10_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a stream and write some data
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] firstChunk = new byte[] {10, 20, 30, 40, 50};
        stream.write(firstChunk);

        // Act: close the stream
        stream.close();   // should not throw

        // Assert: the data written before close is still available
        byte[] afterClose = stream.toByteArray();
        assertArrayEquals("Data written before close must be retained", firstChunk, afterClose);

        // Act again: write additional data after close (ByteArrayOutputStream semantics allow this)
        byte[] secondChunk = new byte[] {60, 70};
        stream.write(secondChunk);
        stream.close();   // second close should also be safe

        // Assert: all data (both before and after the first close) must be present
        byte[] expected = new byte[] {10, 20, 30, 40, 50, 60, 70};
        assertArrayEquals("Data written after close must be appended correctly", expected, stream.toByteArray());
    }
}
