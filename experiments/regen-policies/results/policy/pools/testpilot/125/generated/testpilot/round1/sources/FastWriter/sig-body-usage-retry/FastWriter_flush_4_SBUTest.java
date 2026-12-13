package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import org.junit.Assert;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Writer;

import static org.mockito.ArgumentMatchers.*;

public class FastWriter_flush_4_SBUTest {

    @Test
    public void testFlush() throws IOException {
        // Arrange: mock the underlying Writer and create a FastWriter around it
        Writer mockWriter = Mockito.mock(Writer.class);
        FastWriter fastWriter = new FastWriter(mockWriter);

        // Act: write data but do NOT flush yet
        fastWriter.write("hello");

        // Assert: nothing should have been delegated to the underlying writer yet
        Mockito.verify(mockWriter, Mockito.never()).write(anyString());
        Mockito.verify(mockWriter, Mockito.never()).write(any(char[].class), anyInt(), anyInt());
        Mockito.verify(mockWriter, Mockito.never()).flush();

        // Act: now flush the FastWriter
        fastWriter.flush();

        // Assert: the buffered data must be written first, then the underlying writer flushed
        InOrder inOrder = Mockito.inOrder(mockWriter);

        // Capture the char[] that FastWriter writes to the underlying writer
        ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
        inOrder.verify(mockWriter).write(captor.capture(), eq(0), eq(5));
        // Verify the content of the captured buffer
        Assert.assertArrayEquals(new char[]{'h', 'e', 'l', 'l', 'o'}, captor.getValue());

        // Verify that flush is called after the write
        inOrder.verify(mockWriter).flush();

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockWriter);
    }
}
