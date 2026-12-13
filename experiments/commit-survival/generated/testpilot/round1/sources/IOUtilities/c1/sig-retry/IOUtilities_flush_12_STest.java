package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Flushable;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_flush_12_STest {

    @Test
    public void testFlush() throws Exception {
        // Arrange: a mock Flushable that will throw an IOException when flush() is called
        Flushable mockFlushable = mock(Flushable.class);
        doThrow(new IOException("simulated IO error")).when(mockFlushable).flush();

        // Act & Assert: calling IOUtilities.flush should NOT propagate the IOException
        try {
            IOUtilities.flush(mockFlushable);
        } catch (Exception e) {
            fail("IOUtilities.flush should swallow IOException, but threw: " + e);
        }

        // Verify that flush() was indeed invoked exactly once
        verify(mockFlushable, times(1)).flush();

        // Also verify that passing a null Flushable does not throw any exception
        try {
            // Cast null to Flushable to disambiguate the overloaded method call
            IOUtilities.flush((Flushable) null);
        } catch (Exception e) {
            fail("IOUtilities.flush should handle null argument without throwing, but threw: " + e);
        }
    }
}
