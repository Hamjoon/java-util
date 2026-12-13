package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.IOException;
import java.io.Writer;

public class FastWriter_close_5_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: mock the underlying Writer
        Writer mockWriter = Mockito.mock(Writer.class);
        FastWriter fastWriter = new FastWriter(mockWriter);

        // Act: close the FastWriter
        fastWriter.close();

        // Assert: the underlying Writer's close() was invoked exactly once
        Mockito.verify(mockWriter, Mockito.times(1)).close();

        // Further operations on a closed FastWriter should fail with IOException
        try {
            fastWriter.write('a');
            fail("Expected IOException when writing after close");
        } catch (IOException expected) {
            // Expected exception
        }
    }
}
