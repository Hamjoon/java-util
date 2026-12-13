package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Flushable;
import java.io.IOException;
import org.mockito.Mockito;

public class IOUtilities_flush_12_SDUTest {

    @Test
    public void testFlush() {
        // 1️⃣ Normal Flushable – should be flushed exactly once without error.
        Flushable good = Mockito.mock(Flushable.class);
        IOUtilities.flush(good);
        Mockito.verify(good, Mockito.times(1)).flush();

        // 2️⃣ Flushable that throws IOException – the exception must be suppressed.
        Flushable bad = Mockito.mock(Flushable.class);
        Mockito.doThrow(new IOException("simulated failure")).when(bad).flush();
        // No exception should propagate out of IOUtilities.flush(...)
        IOUtilities.flush(bad);
        Mockito.verify(bad, Mockito.times(1)).flush();

        // 3️⃣ Null argument – should be ignored and not throw.
        IOUtilities.flush((Flushable) null);
        // If we reach this point, the test passes for the null case.
    }
}
