package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.IOException;

/**
 * Tests the {@code close()} method of {@link FastByteArrayInputStream}.
 */
public class FastByteArrayInputStream_close_8_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange – create a stream with known data
        byte[] data = new byte[] {10, 20, 30};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act – read a byte to prove the stream is functional before closing
        assertEquals(10, stream.read());

        // Close the stream – should not throw
        stream.close();

        // Closing a second time must be a no‑op and must not throw
        stream.close();

        // Assert – any further read operation must fail with IOException
        try {
            stream.read();
            fail("Expected IOException when reading from a closed FastByteArrayInputStream");
        } catch (IOException e) {
            // Expected – verify the message mentions the stream is closed
            assertThat(e.getMessage(), Matchers.containsString("closed"));
        }

        // Assert – calling available() after close must also fail with IOException
        try {
            stream.available();
            fail("Expected IOException when calling available() on a closed FastByteArrayInputStream");
        } catch (IOException e) {
            // Expected – no further assertions needed
        }
    }
}
