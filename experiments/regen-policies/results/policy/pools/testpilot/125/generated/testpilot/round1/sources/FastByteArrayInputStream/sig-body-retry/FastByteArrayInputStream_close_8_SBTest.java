package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_close_8_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a stream with known content
        byte[] data = new byte[] {10, 20, 30};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act & Assert: the stream works before close
        assertEquals("First byte before close should be 10", 10, stream.read());

        // Act: close the stream
        stream.close();

        // Assert: subsequent read should return -1 indicating end of stream
        assertEquals("Read after close should return -1", -1, stream.read());
    }
}
