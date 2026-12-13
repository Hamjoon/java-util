package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

/**
 * Tests for {@link FastWriter#flush()}.
 */
public class FastWriter_flush_4_SUTest {

    @Test
    public void testFlush() throws IOException {
        // ------------------------------------------------------------
        // 1. Verify that data written to FastWriter is not visible in the
        //    underlying Writer until flush() is called.
        // ------------------------------------------------------------
        StringWriter underlying = new StringWriter();
        FastWriter fastWriter = new FastWriter(underlying);

        fastWriter.write("Hello, FastWriter!");
        // FastWriter buffers, so the underlying writer should still be empty.
        assertEquals("Underlying writer should not have received data before flush",
                     "", underlying.toString());

        fastWriter.flush();
        // After flush the data must be propagated.
        assertEquals("Underlying writer should contain the data after flush",
                     "Hello, FastWriter!", underlying.toString());

        // ------------------------------------------------------------
        // 2. Verify that an IOException thrown by the wrapped Writer is
        //    propagated by FastWriter.flush().
        // ------------------------------------------------------------
        Writer mockWriter = Mockito.mock(Writer.class);
        IOException expected = new IOException("boom");
        Mockito.doThrow(expected).when(mockWriter).flush();

        FastWriter fwWithMock = new FastWriter(mockWriter);
        try {
            fwWithMock.flush();
            fail("Expected IOException to be propagated from the underlying Writer");
        } catch (IOException e) {
            assertSame("IOException from underlying writer must be propagated unchanged",
                       expected, e);
        }

        // Clean up
        fastWriter.close();
        fwWithMock.close();
    }
}
