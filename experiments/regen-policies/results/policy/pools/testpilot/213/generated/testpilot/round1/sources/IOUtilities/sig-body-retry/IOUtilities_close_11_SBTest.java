package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Closeable;
import java.io.IOException;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link IOUtilities#close(Closeable)}.
 */
public class IOUtilities_close_11_SBTest {

    @Test
    public void testClose() throws Exception {
        // 1. Passing null must not throw any exception.
        // Cast null to Closeable to avoid ambiguity with the overload that accepts XMLStreamWriter.
        IOUtilities.close((Closeable) null);

        // 2. A normal Closeable should have its close() method invoked exactly once.
        Closeable normal = Mockito.mock(Closeable.class);
        IOUtilities.close(normal);
        Mockito.verify(normal, Mockito.times(1)).close();

        // 3. If close() throws an IOException, the exception must be swallowed.
        Closeable throwing = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("simulated IO failure")).when(throwing).close();
        // No exception should propagate to the caller.
        IOUtilities.close(throwing);
        Mockito.verify(throwing, Mockito.times(1)).close();
    }
}
