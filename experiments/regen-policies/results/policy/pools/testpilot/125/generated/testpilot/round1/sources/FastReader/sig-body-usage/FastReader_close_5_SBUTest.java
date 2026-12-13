package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.InputStream;
import java.io.IOException;
import java.lang.reflect.Field;

public class FastReader_close_5_SBUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock InputStream and a FastReader that wraps it
        InputStream mockIn = Mockito.mock(InputStream.class);
        FastReader reader = new FastReader(mockIn);

        // Act: close the reader the first time
        reader.close();

        // Assert: the underlying InputStream's close() was invoked exactly once
        Mockito.verify(mockIn, Mockito.times(1)).close();

        // Use reflection to verify that the private field 'in' is now null
        Field inField = FastReader.class.getDeclaredField("in");
        inField.setAccessible(true);
        Object internalIn = inField.get(reader);
        assertNull("FastReader should set its internal InputStream to null after close()", internalIn);

        // Act: close the reader a second time – should be a no‑op and not throw
        reader.close();

        // Assert: close() on the underlying stream should still have been called only once
        Mockito.verify(mockIn, Mockito.times(1)).close();
    }
}
