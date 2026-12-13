package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import java.io.Closeable;
import java.io.IOException;
import org.mockito.Mockito;

/**
 * Tests for {@link IOUtilities#close(Closeable)}.
 */
public class IOUtilities_close_11_SBDTest {

    @Test
    public void testClose() {
        // 1. Null argument – should be a no‑op and not throw.
        try {
            // Cast null to Closeable to disambiguate the overloaded close methods.
            IOUtilities.close((Closeable) null);
        } catch (Exception e) {
            fail("IOUtilities.close(null) threw an exception: " + e);
        }

        // 2. Normal Closeable – close() should be invoked exactly once.
        Closeable normal = Mockito.mock(Closeable.class);
        IOUtilities.close(normal);
        Mockito.verify(normal, Mockito.times(1)).close();

        // 3. Closeable that throws IOException – exception must be suppressed.
        Closeable throwing = Mockito.mock(Closeable.class);
        try {
            Mockito.doThrow(new IOException("simulated IO failure"))
                   .when(throwing).close();
        } catch (Exception ignored) {
            // Mockito setup may throw checked exceptions; ignore for test purposes.
        }
        // The call must not propagate the IOException.
        try {
            IOUtilities.close(throwing);
        } catch (Exception e) {
            fail("IOUtilities.close threw an exception when Closeable.close() failed: " + e);
        }
        // Verify that close() was still attempted.
        Mockito.verify(throwing, Mockito.times(1)).close();
    }
}
