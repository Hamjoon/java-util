package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Closeable;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_close_11_SBDTest {

    @Test
    public void testClose() {
        // 1. Null argument should be ignored without exception.
        // Cast null to Closeable to disambiguate the overloaded close methods.
        try {
            IOUtilities.close((Closeable) null);
        } catch (Exception e) {
            fail("IOUtilities.close((Closeable) null) should not throw any exception, but threw: " + e);
        }

        // 2. Normal Closeable – close() should be invoked exactly once.
        Closeable normal = mock(Closeable.class);
        IOUtilities.close(normal);
        verify(normal, times(1)).close();

        // 3. Closeable that throws IOException – exception must be suppressed.
        Closeable throwing = mock(Closeable.class);
        // Configure the mock to throw an IOException when close() is called.
        doThrow(new IOException("simulated")).when(throwing).close();

        try {
            IOUtilities.close(throwing);
        } catch (Exception e) {
            fail("IOUtilities.close should suppress IOException, but propagated: " + e);
        }
        // Verify that close() was still called once despite the exception.
        verify(throwing, times(1)).close();
    }
}
