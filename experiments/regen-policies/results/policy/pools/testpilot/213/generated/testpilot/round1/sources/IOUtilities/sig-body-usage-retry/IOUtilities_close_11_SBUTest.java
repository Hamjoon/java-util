package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Closeable;
import java.io.IOException;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class IOUtilities_close_11_SBUTest {

    @Test
    public void testClose() throws IOException {
        // Scenario 1: Closeable closes without exception
        Closeable normal = Mockito.mock(Closeable.class);
        IOUtilities.close(normal);
        Mockito.verify(normal, Mockito.times(1)).close();

        // Scenario 2: Closeable throws IOException – should be ignored
        Closeable faulty = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("simulated failure")).when(faulty).close();

        // The method must not propagate the exception
        IOUtilities.close(faulty);
        Mockito.verify(faulty, Mockito.times(1)).close();
    }
}
