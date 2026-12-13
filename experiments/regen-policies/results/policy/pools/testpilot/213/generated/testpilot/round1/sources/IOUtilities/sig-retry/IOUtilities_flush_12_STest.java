package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.Flushable;
import java.io.IOException;

/**
 * Tests for {@link IOUtilities#flush(Flushable)}.
 */
public class IOUtilities_flush_12_STest {

    @Test
    public void testFlush() throws IOException {
        // -------------------------------------------------
        // 1) Verify that a normal Flushable is flushed exactly once
        // -------------------------------------------------
        Flushable normal = Mockito.mock(Flushable.class);
        IOUtilities.flush(normal);
        Mockito.verify(normal, Mockito.times(1)).flush();

        // -------------------------------------------------
        // 2) Verify that an IOException from flush() is swallowed
        //    and does not propagate, while still invoking flush()
        // -------------------------------------------------
        Flushable faulty = Mockito.mock(Flushable.class);
        Mockito.doThrow(new IOException("simulated failure")).when(faulty).flush();

        // The call must not throw any exception
        IOUtilities.flush(faulty);

        // Ensure flush() was still attempted exactly once
        Mockito.verify(faulty, Mockito.times(1)).flush();
    }
}
