package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import java.io.IOException;
import java.io.Writer;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@link FastWriter#flush()} method.
 */
public class FastWriter_flush_4_SBTest {

    @Test
    public void testFlush() throws IOException {
        // Arrange – create a mock Writer that FastWriter will delegate to
        Writer mockOut = Mockito.mock(Writer.class);
        FastWriter fastWriter = new FastWriter(mockOut);

        // Act – write some data (this should go into FastWriter's internal buffer)
        String data = "Hello, FastWriter!";
        fastWriter.write(data);
        // Now flush – this should cause the internal buffer to be written out
        // and the underlying Writer's flush() to be invoked.
        fastWriter.flush();

        // Assert – verify that the underlying writer received the data
        // FastWriter writes using the (char[], int, int) overload, so we verify that.
        Mockito.verify(mockOut, Mockito.times(1))
               .write(Mockito.any(char[].class), Mockito.eq(0), Mockito.eq(data.length()));

        // Also verify that the underlying writer's flush() method was called exactly once.
        Mockito.verify(mockOut, Mockito.times(1)).flush();

        // No unexpected interactions should have occurred.
        Mockito.verifyNoMoreInteractions(mockOut);
    }
}
