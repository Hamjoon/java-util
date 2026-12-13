package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Flushable;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_flush_12_SBDTest {

    @Test
    public void testFlush() {
        // 1. Null argument – should be a no‑op and not throw.
        try {
            // Cast null to Flushable to disambiguate the overloaded flush methods.
            IOUtilities.flush((Flushable) null);
        } catch (Exception e) {
            fail("flush(null) should not throw any exception, but threw: " + e);
        }

        // 2. Normal Flushable – flush() should be invoked exactly once.
        Flushable normal = mock(Flushable.class);
        IOUtilities.flush(normal);
        verify(normal, times(1)).flush();

        // 3. Flushable that throws IOException – exception must be suppressed.
        Flushable throwing = mock(Flushable.class);
        // Configure the mock to throw an IOException when flush() is called.
        doThrow(new IOException("simulated")).when(throwing).flush();

        // The call must not propagate the IOException.
        try {
            IOUtilities.flush(throwing);
        } catch (Exception e) {
            fail("flush(throwing) should suppress IOException, but threw: " + e);
        }
        // Verify that flush() was still attempted.
        verify(throwing, times(1)).flush();
    }
}
