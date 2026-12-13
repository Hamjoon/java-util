package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Writer;

public class FastWriter_flush_4_SBUTest {

    @Test
    public void testFlush() throws IOException {
        // Arrange: mock the underlying Writer and create a FastWriter around it
        Writer mockWriter = Mockito.mock(Writer.class);
        FastWriter fastWriter = new FastWriter(mockWriter);

        // Act: write data but do NOT flush yet
        fastWriter.write("hello");

        // Assert: nothing should have been delegated to the underlying writer yet
        Mockito.verify(mockWriter, Mockito.never()).write(Mockito.anyString());
        Mockito.verify(mockWriter, Mockito.never()).flush();

        // Act: now flush the FastWriter
        fastWriter.flush();

        // Assert: the buffered data must be written first, then the underlying writer flushed
        InOrder inOrder = Mockito.inOrder(mockWriter);
        inOrder.verify(mockWriter).write("hello");
        inOrder.verify(mockWriter).flush();

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockWriter);
    }
}
