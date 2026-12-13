package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Writer;

/**
 * Tests for {@link FastWriter#flush()}.
 */
public class FastWriter_flush_4_STest {

    @Test
    public void testFlush() throws IOException {
        // Arrange: create a mock Writer and a FastWriter that wraps it
        Writer mockWriter = Mockito.mock(Writer.class);
        FastWriter fastWriter = new FastWriter(mockWriter);

        // Act: invoke flush on the FastWriter
        fastWriter.flush();

        // Assert: the underlying Writer's flush method should have been called exactly once
        Mockito.verify(mockWriter, Mockito.times(1)).flush();

        // Additionally, ensure that calling flush again does not cause additional interactions
        fastWriter.flush();
        Mockito.verify(mockWriter, Mockito.times(2)).flush();
    }
}
