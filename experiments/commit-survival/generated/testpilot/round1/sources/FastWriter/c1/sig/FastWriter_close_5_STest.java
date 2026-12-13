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
    public void testClose() throws IOException {
        // Arrange: create a mock Writer that FastWriter will delegate to.
        Writer mockWriter = Mockito.mock(Writer.class);

        // Act: instantiate FastWriter with the mock and close it.
        FastWriter fastWriter = new FastWriter(mockWriter);
        fastWriter.close();

        // Assert: verify that the underlying Writer's close method was invoked exactly once.
        Mockito.verify(mockWriter, Mockito.times(1)).close();
        // No other interactions should have occurred.
        Mockito.verifyNoMoreInteractions(mockWriter);
    }
}
