package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.fail;
import java.io.IOException;
import java.io.StringReader;
import org.mockito.Mockito;

/**
 * Tests the {@link FastReader#close()} method.
 */
public class FastReader_close_5_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a spy around a StringReader so we can verify close() is delegated.
        StringReader underlying = Mockito.spy(new StringReader("sample data"));
        FastReader fastReader = new FastReader(underlying);

        // Act: close the FastReader.
        fastReader.close();

        // Assert: the underlying reader's close() should have been invoked exactly once.
        Mockito.verify(underlying, Mockito.times(1)).close();

        // Additionally, any subsequent read operation should fail with an IOException.
        try {
            fastReader.read();
            fail("Expected IOException when reading after FastReader has been closed");
        } catch (IOException expected) {
            // Expected path – the FastReader should propagate the closed‑stream condition.
        }
    }
}
