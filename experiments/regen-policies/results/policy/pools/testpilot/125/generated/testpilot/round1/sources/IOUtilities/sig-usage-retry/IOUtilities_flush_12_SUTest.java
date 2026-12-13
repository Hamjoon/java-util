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
 * Tests for {@link IOUtilities#flush(java.io.Flushable)}.
 */
public class IOUtilities_flush_12_SUTest {

    @Test
    public void testFlush() {
        // -------------------------------------------------
        // 1) Normal Flushable – verify that flush() is invoked
        // -------------------------------------------------
        Flushable normal = Mockito.mock(Flushable.class);
        IOUtilities.flush(normal);
        Mockito.verify(normal, Mockito.times(1)).flush();

        // -------------------------------------------------
        // 2) Flushable that throws IOException – verify that
        //    the exception is swallowed and not propagated
        // -------------------------------------------------
        Flushable throwing = Mockito.mock(Flushable.class);
        Mockito.doThrow(new IOException("simulated failure")).when(throwing).flush();

        // The call must not throw any exception
        try {
            IOUtilities.flush(throwing);
        } catch (Exception e) {
            fail("IOUtilities.flush should swallow IOException, but it propagated: " + e);
        }
        Mockito.verify(throwing, Mockito.times(1)).flush();

        // -------------------------------------------------
        // 3) Null argument – verify that no exception is thrown
        // -------------------------------------------------
        try {
            IOUtilities.flush((Flushable) null); // cast to resolve overload ambiguity
        } catch (Exception e) {
            fail("IOUtilities.flush should accept null without throwing, but it threw: " + e);
        }
    }
}
