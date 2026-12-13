package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Flushable;
import java.io.IOException;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link IOUtilities#flush(java.io.Flushable)}.
 */
public class IOUtilities_flush_12_SBTest {

    @Test
    public void testFlush() {
        // 1. Null argument – should be a no‑op and not throw.
        IOUtilities.flush((Flushable) null);   // cast resolves overload ambiguity

        // 2. Normal Flushable – flush() should be invoked exactly once.
        Flushable good = Mockito.mock(Flushable.class);
        IOUtilities.flush(good);
        Mockito.verify(good, Mockito.times(1)).flush();

        // 3. Flushable that throws IOException – the exception must be swallowed.
        Flushable bad = Mockito.mock(Flushable.class);
        Mockito.doThrow(new IOException("simulated")).when(bad).flush();

        // The call must not propagate the exception.
        IOUtilities.flush(bad);
        Mockito.verify(bad, Mockito.times(1)).flush();
    }
}
