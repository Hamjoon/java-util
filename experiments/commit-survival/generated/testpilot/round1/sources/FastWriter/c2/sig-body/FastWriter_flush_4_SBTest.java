package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import java.io.Writer;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class FastWriter_flush_4_SBTest {

    @Test
    public void testFlush() throws IOException {
        // Arrange: create a mock Writer to capture the flush call
        Writer mockWriter = mock(Writer.class);

        // Act: construct FastWriter with the mock and invoke flush()
        FastWriter fastWriter = new FastWriter(mockWriter);
        fastWriter.flush();

        // Assert: verify that the underlying Writer's flush() method was called exactly once
        verify(mockWriter, times(1)).flush();
        // Also verify that no other interactions occurred (optional, but ensures clean behavior)
        verifyNoMoreInteractions(mockWriter);
    }
}
