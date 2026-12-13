package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Field;

/**
 * Tests the {@link FastReader#close()} method.
 */
public class FastReader_close_5_SBUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock InputStream and wrap it in a Reader for FastReader.
        InputStream mockIn = Mockito.mock(InputStream.class);
        Reader mockReader = new InputStreamReader(mockIn);
        FastReader reader = new FastReader(mockReader);

        // Act: close the FastReader.
        reader.close();

        // Assert: the underlying InputStream's close() method was invoked.
        Mockito.verify(mockIn, Mockito.times(1)).close();

        // Assert: the internal 'in' field of FastReader is now null.
        Field inField = FastReader.class.getDeclaredField("in");
        inField.setAccessible(true);
        Object internalIn = inField.get(reader);
        assertThat("FastReader internal InputStream should be null after close()", internalIn, nullValue());
    }
}
