package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Flushable;
import java.io.IOException;
import static org.mockito.Mockito.*;

public class IOUtilities_flush_12_SBDUTest {

    @Test
    public void testFlush() {
        // 1. Null argument – should be a no‑op and not throw.
        // Cast null to Flushable to disambiguate the overloaded method.
        IOUtilities.flush((Flushable) null);

        // 2. Flushable that throws IOException – the exception must be suppressed.
        Flushable throwingFlushable = mock(Flushable.class);
        try {
            doThrow(new IOException("simulated failure")).when(throwingFlushable).flush();
        } catch (Exception ignored) {
            // Mockito's doThrow does not actually throw here; this block is just defensive.
        }
        // The call must not propagate the IOException.
        IOUtilities.flush(throwingFlushable);
        // Verify that flush() was indeed invoked once.
        verify(throwingFlushable, times(1)).flush();

        // 3. Normal Flushable – flush() should be called exactly once without issues.
        Flushable normalFlushable = mock(Flushable.class);
        IOUtilities.flush(normalFlushable);
        verify(normalFlushable, times(1)).flush();
    }
}
