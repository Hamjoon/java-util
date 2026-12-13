package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.Flushable;
import java.io.IOException;

public class IOUtilities_flush_12_SBDUTest {

    @Test
    public void testFlush() throws Exception {
        // 1. Null argument should be ignored without throwing.
        // Cast null to Flushable to disambiguate the overloaded flush methods.
        try {
            IOUtilities.flush((Flushable) null);
        } catch (Exception e) {
            fail("flush(null) should not throw any exception, but threw: " + e);
        }

        // 2. Normal Flushable – flush() should be invoked exactly once.
        Flushable normalFlushable = Mockito.mock(Flushable.class);
        IOUtilities.flush(normalFlushable);
        Mockito.verify(normalFlushable, Mockito.times(1)).flush();

        // 3. Flushable that throws IOException – the exception must be suppressed.
        Flushable throwingFlushable = Mockito.mock(Flushable.class);
        Mockito.doThrow(new IOException("simulated IO error")).when(throwingFlushable).flush();

        try {
            IOUtilities.flush(throwingFlushable);
            // No exception should escape; if we reach here the behavior is correct.
        } catch (Exception e) {
            fail("flush(throwingFlushable) should suppress IOException, but threw: " + e);
        }

        // Verify that flush() was still called on the throwing mock.
        Mockito.verify(throwingFlushable, Mockito.times(1)).flush();
    }
}
