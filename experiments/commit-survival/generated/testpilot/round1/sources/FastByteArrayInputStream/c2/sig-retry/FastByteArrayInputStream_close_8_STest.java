package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_close_8_STest {

    @Test
    public void testClose() {
        // Arrange: create a stream with known data
        byte[] data = new byte[] { 10, 20, 30 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act & Assert: a read before close works as expected
        try {
            assertEquals(10, stream.read());
        } catch (Exception e) {
            fail("Unexpected exception before close: " + e);
        }

        // Act: close the stream
        try {
            stream.close();
        } catch (Exception e) {
            fail("close() should not throw, but threw: " + e);
        }

        // Assert: any subsequent read should return -1 (end of stream) rather than throwing an exception
        try {
            int afterClose = stream.read();
            assertEquals("After close() the stream should behave as exhausted and return -1",
                         -1, afterClose);
        } catch (Exception e) {
            fail("Expected no exception after close(), but got: " + e);
        }
    }
}
