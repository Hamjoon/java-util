package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

/**
 * Tests for {@link FastWriter#write(int)}.
 */
public class FastWriter_write_1_STest {

    @Test
    public void testWrite() throws Exception {
        // ----- Normal operation -------------------------------------------------
        StringWriter stringWriter = new StringWriter();
        FastWriter fastWriter = new FastWriter(stringWriter);

        fastWriter.write('Z');          // write a single character
        fastWriter.flush();            // ensure data is pushed to the underlying writer

        assertEquals("Z", stringWriter.toString());

        // ----- Exception propagation --------------------------------------------
        // Mock a Writer that throws IOException on any write(int) call
        Writer throwingWriter = Mockito.mock(Writer.class);
        Mockito.doThrow(new IOException("mocked IO error"))
               .when(throwingWriter).write(Mockito.anyInt());

        FastWriter fastWriterWithException = new FastWriter(throwingWriter);

        try {
            fastWriterWithException.write('A'); // buffer the character
            fastWriterWithException.flush();     // trigger the underlying write that throws
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertEquals("mocked IO error", e.getMessage());
        }
    }
}
