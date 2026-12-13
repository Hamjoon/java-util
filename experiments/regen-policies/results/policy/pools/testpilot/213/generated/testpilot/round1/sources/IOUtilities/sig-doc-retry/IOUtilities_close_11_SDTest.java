package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import java.io.Closeable;
import java.io.IOException;
import org.mockito.Mockito;

public class IOUtilities_close_11_SDTest {

    @Test
    public void testClose() {
        // 1. Normal close – should invoke close() exactly once and not throw.
        Closeable normal = Mockito.mock(Closeable.class);
        IOUtilities.close(normal);
        Mockito.verify(normal, Mockito.times(1)).close();

        // 2. Close that throws IOException – the exception must be suppressed.
        Closeable throwing = Mockito.mock(Closeable.class);
        try {
            Mockito.doThrow(new IOException("simulated failure")).when(throwing).close();
        } catch (IOException e) {
            // This block will never be executed; it's only to satisfy the compiler.
        }
        try {
            IOUtilities.close(throwing);
            // No exception should propagate; if we reach here the behavior is correct.
        } catch (Exception e) {
            fail("IOUtilities.close should suppress exceptions from Closeable.close()");
        }
        Mockito.verify(throwing, Mockito.times(1)).close();

        // 3. Null argument – should be a no‑op and not throw.
        try {
            // Cast null to Closeable to disambiguate the overloaded close methods.
            IOUtilities.close((Closeable) null);
        } catch (Exception e) {
            fail("IOUtilities.close should handle null without throwing");
        }
    }
}
