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
 * Tests for {@link IOUtilities#flush(java.io.Flushable)}.
 */
public class IOUtilities_flush_12_STest {

    @Test
    public void testFlush() throws Exception {
        // 1) Normal case – the flush method should be invoked exactly once.
        Flushable normal = Mockito.mock(Flushable.class);
        IOUtilities.flush(normal);
        Mockito.verify(normal, Mockito.times(1)).flush();

        // 2) Exceptional case – an IOException thrown by flush must be swallowed.
        Flushable throwing = Mockito.mock(Flushable.class);
        Mockito.doThrow(new IOException("simulated")).when(throwing).flush();
        // The utility method must not propagate the exception.
        IOUtilities.flush(throwing);
        Mockito.verify(throwing, Mockito.times(1)).flush();

        // 3) Null argument – should be a no‑op and not throw.
        // Cast null to Flushable to disambiguate the overloaded method.
        IOUtilities.flush((Flushable) null);
    }
}
