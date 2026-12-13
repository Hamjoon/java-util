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

        // Assert: any subsequent read should fail with NullPointerException
        try {
            stream.read();
            fail("Expected NullPointerException after close()");
        } catch (NullPointerException expected) {
            // expected outcome
        } catch (Exception e) {
            fail("Expected NullPointerException, but got: " + e);
        }
    }
}
