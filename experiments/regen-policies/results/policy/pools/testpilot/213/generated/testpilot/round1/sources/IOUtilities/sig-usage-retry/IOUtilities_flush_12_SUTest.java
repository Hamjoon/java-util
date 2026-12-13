package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import java.io.Flushable;
import java.io.IOException;
import org.mockito.Mockito;

public class IOUtilities_flush_12_SUTest {

    @Test
    public void testFlush() throws IOException {
        // Normal case – flush should be delegated to the Flushable
        Flushable good = Mockito.mock(Flushable.class);
        IOUtilities.flush(good);
        Mockito.verify(good, Mockito.times(1)).flush();

        // Exceptional case – IOException should be swallowed, not propagated
        Flushable bad = Mockito.mock(Flushable.class);
        Mockito.doThrow(new IOException("simulated failure")).when(bad).flush();

        try {
            IOUtilities.flush(bad);
            // No exception should escape the method
        } catch (Exception e) {
            fail("IOUtilities.flush should swallow IOException, but it propagated: " + e);
        }

        Mockito.verify(bad, Mockito.times(1)).flush();
    }
}
