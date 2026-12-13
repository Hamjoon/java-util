package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.Closeable;
import java.io.IOException;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

public class IOUtilities_close_9_SBDTest {

    @Test
    public void testClose() {
        // 1. Null argument should be ignored without exception
        try {
            // Cast null to Closeable to avoid ambiguous overload resolution
            IOUtilities.close((Closeable) null);
        } catch (Exception e) {
            fail("IOUtilities.close(null) should not throw, but threw: " + e);
        }

        // 2. Normal close: verify that close() is invoked exactly once
        Closeable normalCloseable = mock(Closeable.class);
        try {
            IOUtilities.close(normalCloseable);
        } catch (Exception e) {
            fail("IOUtilities.close(normalCloseable) should not throw, but threw: " + e);
        }
        verify(normalCloseable, times(1)).close();

        // 3. Exception during close: the exception must be suppressed
        Closeable exceptionCloseable = mock(Closeable.class);
        try {
            doThrow(new IOException("forced")).when(exceptionCloseable).close();
        } catch (Exception e) {
            // Defensive; should never happen
        }
        try {
            IOUtilities.close(exceptionCloseable);
        } catch (Exception e) {
            fail("IOUtilities.close(exceptionCloseable) should suppress IOException, but threw: " + e);
        }
        // Even though an exception was thrown by close(), the method should have attempted to close once
        verify(exceptionCloseable, times(1)).close();
    }
}
