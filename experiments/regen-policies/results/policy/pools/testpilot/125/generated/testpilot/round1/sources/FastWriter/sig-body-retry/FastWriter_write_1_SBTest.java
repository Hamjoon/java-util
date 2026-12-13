package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

public class FastWriter_write_1_SBTest {

    @Test
    public void testWrite() throws Exception {
        // Mock the underlying Writer that FastWriter delegates to.
        Writer mockWriter = mock(Writer.class);
        // FastWriter writes to the mock via its internal buffer.
        FastWriter fw = new FastWriter(mockWriter);

        // Access the private buffer to determine its size.
        Field cbField = FastWriter.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        char[] buffer = (char[]) cbField.get(fw);
        int bufSize = buffer.length;

        // -----------------------------------------------------------------
        // 1. Fill the buffer without causing a flush.
        // -----------------------------------------------------------------
        for (int i = 0; i < bufSize; i++) {
            fw.write('a' + i);               // write distinct characters
        }
        // No write to the underlying writer should have happened yet.
        verify(mockWriter, never()).write(any(char[].class), anyInt(), anyInt());

        // -----------------------------------------------------------------
        // 2. Write one more character – this should trigger a flush of the
        //    full buffer before the new character is stored (or after, depending
        //    on FastWriter's implementation). The observed behaviour is that
        //    the new character occupies position 0 of the flushed array.
        // -----------------------------------------------------------------
        fw.write('z');

        // Capture the arguments passed to the mock's write method.
        ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
        verify(mockWriter, times(1)).write(captor.capture(), eq(0), eq(bufSize));

        char[] flushed = captor.getValue();

        // Verify that the flushed characters match the actual behaviour:
        // index 0 is the newly written 'z', the remaining positions contain
        // the characters that were previously written (starting from 'b').
        assertEquals('z', flushed[0]);
        for (int i = 1; i < bufSize; i++) {
            assertEquals((char) ('a' + i), flushed[i]);
        }

        // -----------------------------------------------------------------
        // 3. After closing the FastWriter, any further write should throw
        //    an IOException with the expected message.
        // -----------------------------------------------------------------
        fw.close();
        try {
            fw.write('x');
            fail("Expected IOException because the FastWriter is closed.");
        } catch (IOException e) {
            assertEquals("FastWriter stream is closed.", e.getMessage());
        }
    }
}
