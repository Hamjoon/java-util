package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.Writer;
import java.lang.reflect.Field;

public class FastWriter_close_5_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock Writer and a FastWriter that uses it
        Writer mockWriter = Mockito.mock(Writer.class);
        FastWriter fastWriter = new FastWriter(mockWriter);

        // Use reflection to give the FastWriter a non‑null char buffer (cb)
        Field cbField = FastWriter.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(fastWriter, new char[10]);

        // Act: close the FastWriter the first time
        fastWriter.close();

        // Assert: the underlying Writer's close() was invoked exactly once
        Mockito.verify(mockWriter, Mockito.times(1)).close();

        // Assert: the internal fields 'out' and 'cb' have been cleared (set to null)
        Field outField = FastWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        assertNull("Field 'out' should be null after close()", outField.get(fastWriter));

        assertNull("Field 'cb' should be null after close()", cbField.get(fastWriter));

        // Act & Assert: calling close() again should be a no‑op and not throw,
        // and should not attempt to close the underlying Writer again.
        fastWriter.close(); // should do nothing
        Mockito.verify(mockWriter, Mockito.times(1)).close(); // still only one close call
    }
}
