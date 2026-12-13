package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import java.io.IOException;
import java.io.Writer;
import static org.mockito.Mockito.*;

public class FastWriter_flush_4_SUTest {

    @Test
    public void testFlush() throws IOException {
        // Arrange: create a mock Writer that FastWriter will delegate to
        Writer mockWriter = mock(Writer.class);

        // Act: construct FastWriter with the mock and invoke flush()
        FastWriter fastWriter = new FastWriter(mockWriter);
        fastWriter.flush();

        // Assert: verify that the underlying Writer's flush() was called exactly once
        verify(mockWriter, times(1)).flush();
        // No further interactions should have occurred
        verifyNoMoreInteractions(mockWriter);
    }
}
