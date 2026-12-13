package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Writer;

/**
 * Tests for {@link FastWriter#close()}.
 */
public class FastWriter_close_5_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock Writer that FastWriter will delegate to.
        Writer mockWriter = Mockito.mock(Writer.class);
        FastWriter fastWriter = new FastWriter(mockWriter);

        // Act: close the FastWriter.
        fastWriter.close();

        // Assert: the underlying Writer's close method must have been invoked exactly once.
        Mockito.verify(mockWriter, Mockito.times(1)).close();

        // Additionally, any subsequent write operation should fail with an IOException,
        // because the FastWriter has been closed.
        try {
            fastWriter.write('x');
            fail("Expected IOException when writing after FastWriter has been closed");
        } catch (IOException expected) {
            // Expected exception – test passes.
        }
    }
}
