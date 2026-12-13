package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import java.io.Closeable;
import java.io.IOException;
import org.mockito.Mockito;

public class IOUtilities_close_11_SUTest {

    @Test
    public void testClose() {
        // Verify that passing null does not throw any exception
        IOUtilities.close((Closeable) null);

        // Create a mock Closeable that throws an IOException when close() is invoked
        Closeable mockCloseable = Mockito.mock(Closeable.class);
        try {
            Mockito.doThrow(new IOException("simulated IO error")).when(mockCloseable).close();
        } catch (Exception e) {
            fail("Unexpected exception while configuring mock: " + e);
        }

        // Invoke the method under test – it should swallow the IOException and not re‑throw it
        IOUtilities.close(mockCloseable);

        // Verify that close() was indeed called exactly once on the mock
        Mockito.verify(mockCloseable, Mockito.times(1)).close();
    }
}
