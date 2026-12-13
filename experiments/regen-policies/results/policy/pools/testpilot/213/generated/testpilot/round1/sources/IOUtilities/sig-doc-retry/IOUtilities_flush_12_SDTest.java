package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Flushable;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class IOUtilities_flush_12_SDTest {

    @Test
    public void testFlush() {
        // 1. Null argument – should be a no‑op and not throw.
        // Cast null to Flushable to disambiguate the overloaded flush methods.
        IOUtilities.flush((Flushable) null);

        // 2. Normal Flushable – flush() should be invoked exactly once.
        Flushable good = Mockito.mock(Flushable.class);
        IOUtilities.flush(good);
        Mockito.verify(good, Mockito.times(1)).flush();

        // 3. Flushable that throws IOException – the exception must be suppressed.
        Flushable bad = Mockito.mock(Flushable.class);
        Mockito.doThrow(new IOException("simulated failure")).when(bad).flush();

        // The call must not propagate the IOException.
        IOUtilities.flush(bad);
        // Verify that flush() was still attempted exactly once.
        Mockito.verify(bad, Mockito.times(1)).flush();
    }
}
