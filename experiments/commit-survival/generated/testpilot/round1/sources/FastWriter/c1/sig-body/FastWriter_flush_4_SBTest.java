package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import java.io.IOException;
import java.io.Writer;
import static org.mockito.Mockito.*;

public class FastWriter_flush_4_SBTest {

    @Test
    public void testFlush() throws IOException {
        // Arrange: create a mock Writer that FastWriter will delegate to
        Writer mockOut = mock(Writer.class);
        // Use a small buffer so that the data stays in FastWriter until flush()
        FastWriter fastWriter = new FastWriter(mockOut, 16);

        // Act: write some characters (they should be buffered) and then flush
        fastWriter.write("abc");
        // At this point nothing should have been written to the underlying writer
        verify(mockOut, never()).write(any(char[].class), anyInt(), anyInt());

        fastWriter.flush();

        // Assert: the buffered characters must have been written to the underlying writer
        verify(mockOut, times(1)).write(any(char[].class), eq(0), eq(3));
        // And the underlying writer's flush method must have been invoked
        verify(mockOut, times(1)).flush();

        // No other interactions should have occurred
        verifyNoMoreInteractions(mockOut);
    }
}
