package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.Closeable;
import java.io.IOException;

public class IOUtilities_close_11_SDUTest {

    @Test
    public void testClose() throws IOException {
        // 1. Verify that passing a null Closeable does not throw any exception.
        IOUtilities.close((Closeable) null);

        // 2. Verify that a Closeable whose close() method throws an IOException
        //    is still handled gracefully (exception suppressed) and that close()
        //    is invoked exactly once.
        Closeable mockCloseable = Mockito.mock(Closeable.class);
        try {
            Mockito.doThrow(new IOException("simulated failure")).when(mockCloseable).close();
        } catch (Exception ignored) {
            // Mockito.doThrow does not actually throw here; this block is just defensive.
        }

        // The method under test should swallow the IOException.
        IOUtilities.close(mockCloseable);

        // Verify that close() was called exactly once on the mock.
        Mockito.verify(mockCloseable, Mockito.times(1)).close();
    }
}
