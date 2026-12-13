package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import java.io.Writer;
import java.io.IOException;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link FastWriter#close()} method.
 */
public class FastWriter_close_5_SUTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock Writer that FastWriter will delegate to.
        Writer mockWriter = Mockito.mock(Writer.class);
        FastWriter fastWriter = new FastWriter(mockWriter);

        // Act: close the FastWriter once.
        fastWriter.close();

        // Assert: the underlying Writer's close() should have been invoked exactly once.
        Mockito.verify(mockWriter, Mockito.times(1)).close();

        // Act again: close the FastWriter a second time (should be idempotent).
        fastWriter.close();

        // Assert: no additional invocation of the underlying Writer's close().
        Mockito.verify(mockWriter, Mockito.times(1)).close();
    }
}
