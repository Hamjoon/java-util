package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Closeable;
import java.io.IOException;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class IOUtilities_close_11_SBDUTest {

    @Test
    public void testClose() {
        // 1. Null argument should be ignored without throwing.
        try {
            // Cast null to Closeable to disambiguate the overloaded close methods.
            IOUtilities.close((Closeable) null);
        } catch (Exception e) {
            fail("IOUtilities.close(null) should not throw, but threw: " + e);
        }

        // 2. A normal Closeable should have its close() method invoked exactly once.
        Closeable good = Mockito.mock(Closeable.class);
        IOUtilities.close(good);
        Mockito.verify(good, Mockito.times(1)).close();

        // 3. A Closeable that throws IOException on close() should have the exception suppressed.
        Closeable bad = Mockito.mock(Closeable.class);
        try {
            Mockito.doThrow(new IOException("simulated IO failure")).when(bad).close();
        } catch (Exception e) {
            // Mockito setup should not fail
            fail("Mockito setup failed: " + e);
        }

        try {
            IOUtilities.close(bad);
        } catch (Exception e) {
            fail("IOUtilities.close should suppress IOException, but threw: " + e);
        }
        // Verify that close() was still called despite the exception.
        Mockito.verify(bad, Mockito.times(1)).close();
    }
}
