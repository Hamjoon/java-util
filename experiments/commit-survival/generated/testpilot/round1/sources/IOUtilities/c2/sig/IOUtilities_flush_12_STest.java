package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Flushable;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_flush_12_STest {

    @Test
    public void testFlush() {
        // Normal case – the Flushable's flush() should be invoked exactly once.
        Flushable normal = mock(Flushable.class);
        IOUtilities.flush(normal);
        verify(normal, times(1)).flush();

        // Exceptional case – flush() throws IOException, but IOUtilities.flush should swallow it.
        Flushable faulty = mock(Flushable.class);
        try {
            doThrow(new IOException("simulated failure")).when(faulty).flush();
        } catch (IOException ignored) {
            // This block will never be executed; the exception is only thrown when flush() is called.
        }

        // The method should not propagate the IOException.
        try {
            IOUtilities.flush(faulty);
        } catch (Exception e) {
            fail("IOUtilities.flush should not throw when underlying flush throws IOException, but got: " + e);
        }

        // Verify that flush() was still attempted.
        verify(faulty, times(1)).flush();
    }
}
