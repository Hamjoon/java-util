package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Flushable;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link IOUtilities#flush(Flushable)}.
 */
public class IOUtilities_flush_12_SDUTest {

    @Test
    public void testFlush() {
        // -------------------------------------------------
        // 1) Normal Flushable – flush() succeeds
        // -------------------------------------------------
        Flushable good = Mockito.mock(Flushable.class);
        // No exception expected
        IOUtilities.flush(good);
        // Verify that flush() was invoked exactly once
        Mockito.verify(good, Mockito.times(1)).flush();

        // -------------------------------------------------
        // 2) Flushable that throws IOException – should be suppressed
        // -------------------------------------------------
        Flushable bad = Mockito.mock(Flushable.class);
        try {
            Mockito.doThrow(new IOException("simulated failure")).when(bad).flush();
        } catch (Exception e) {
            // Mockito's doThrow does not actually throw here; this block is just defensive.
        }
        // The call must NOT propagate the IOException
        IOUtilities.flush(bad);
        // Verify that flush() was still invoked exactly once
        Mockito.verify(bad, Mockito.times(1)).flush();

        // -------------------------------------------------
        // 3) Null argument – should be a no‑op and not throw
        // -------------------------------------------------
        try {
            // Cast null to Flushable to disambiguate the overloaded flush methods
            IOUtilities.flush((Flushable) null);
        } catch (Exception e) {
            fail("IOUtilities.flush(null) should not throw any exception, but threw: " + e);
        }

        // If we reach this point, all expectations are satisfied
        assertThat("All flush scenarios executed without unexpected exceptions", true, is(true));
    }
}
