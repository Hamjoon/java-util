package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.Writer;
import java.io.IOException;

/**
 * Tests the {@link FastWriter#close()} method.
 */
public class FastWriter_close_5_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock Writer that FastWriter will delegate to.
        Writer mockWriter = Mockito.mock(Writer.class);

        // Act: construct FastWriter with the mock and close it.
        FastWriter fastWriter = new FastWriter(mockWriter);
        fastWriter.close();

        // Assert: verify that FastWriter forwards the close call to the underlying Writer exactly once.
        Mockito.verify(mockWriter, Mockito.times(1)).close();
    }
}
