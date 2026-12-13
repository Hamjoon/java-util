package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.Flushable;
import java.io.IOException;

public class IOUtilities_flush_12_SDTest {

    @Test
    public void testFlush() {
        // 1. Verify that a null argument is safely ignored (no exception thrown)
        try {
            // Cast null to Flushable to disambiguate the overloaded flush methods
            IOUtilities.flush((Flushable) null);
        } catch (Exception e) {
            fail("flush(null) should not throw any exception, but threw: " + e);
        }

        // 2. Verify that a normal Flushable has its flush() method invoked exactly once
        Flushable normalFlushable = Mockito.mock(Flushable.class);
        try {
            IOUtilities.flush(normalFlushable);
        } catch (Exception e) {
            fail("flush(normalFlushable) should not throw any exception, but threw: " + e);
        }
        Mockito.verify(normalFlushable, Mockito.times(1)).flush();

        // 3. Verify that an IOException thrown by flush() is suppressed
        Flushable throwingFlushable = Mockito.mock(Flushable.class);
        try {
            Mockito.doThrow(new IOException("simulated IO error"))
                   .when(throwingFlushable).flush();
        } catch (Exception e) {
            // Mockito setup should not fail
            fail("Mockito setup failed: " + e);
        }

        // The method under test should swallow the IOException
        try {
            IOUtilities.flush(throwingFlushable);
        } catch (Exception e) {
            fail("flush(throwingFlushable) should suppress IOException, but threw: " + e);
        }
        // Ensure flush() was still called despite the exception
        Mockito.verify(throwingFlushable, Mockito.times(1)).flush();
    }
}
