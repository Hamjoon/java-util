package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.Writer;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests the {@code close()} method of {@link FastWriter}.
 */
public class FastWriter_close_5_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange – a mock underlying writer and a FastWriter that wraps it.
        Writer mockWriter = Mockito.mock(Writer.class);
        FastWriter realWriter = new FastWriter(mockWriter);
        // Spy on the FastWriter so we can verify that the protected flushBuffer() is invoked.
        FastWriter writer = Mockito.spy(realWriter);

        // Act – close the writer for the first time.
        writer.close();

        // Assert – flushBuffer() must have been called exactly once.
        Mockito.verify(writer, Mockito.times(1)).flushBuffer();

        // The underlying writer must have been closed exactly once.
        Mockito.verify(mockWriter, Mockito.times(1)).close();

        // The internal fields 'out' and 'cb' must now be null.
        Field outField = FastWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        assertNull("Field 'out' should be null after close()", outField.get(writer));

        Field cbField = FastWriter.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        assertNull("Field 'cb' should be null after close()", cbField.get(writer));

        // Act – invoke close() a second time (out is already null).
        writer.close();

        // Assert – no additional calls to flushBuffer() or underlying close() should occur.
        Mockito.verify(writer, Mockito.times(1)).flushBuffer(); // still only the first call
        Mockito.verify(mockWriter, Mockito.times(1)).close();   // still only the first call
    }
}
