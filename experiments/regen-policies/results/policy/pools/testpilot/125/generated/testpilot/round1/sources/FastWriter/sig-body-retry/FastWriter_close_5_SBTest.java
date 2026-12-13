package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.Writer;
import java.lang.reflect.Field;

/**
 * Tests the {@code FastWriter#close()} method.
 */
public class FastWriter_close_5_SBTest {

    @Test
    public void testClose() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1 – normal close when the underlying writer is present.
        // -----------------------------------------------------------------
        Writer mockWriter = Mockito.mock(Writer.class);
        FastWriter writer = Mockito.spy(new FastWriter(mockWriter));

        // invoke close()
        writer.close();

        // verify that the underlying writer was flushed exactly once
        Mockito.verify(mockWriter, Mockito.times(1)).flush();

        // verify that the underlying writer was closed exactly once
        Mockito.verify(mockWriter, Mockito.times(1)).close();

        // after close() the internal fields 'out' and 'cb' must be null
        Field outField = FastWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        assertNull("out should be null after close()", outField.get(writer));

        Field cbField = FastWriter.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        assertNull("cb should be null after close()", cbField.get(writer));

        // -----------------------------------------------------------------
        // Scenario 2 – close() when the internal writer is already null.
        // -----------------------------------------------------------------
        // Create a fresh FastWriter and then force its 'out' field to null.
        FastWriter writerWithNullOut = Mockito.spy(new FastWriter(mockWriter));
        outField.set(writerWithNullOut, null);               // simulate out == null
        cbField.set(writerWithNullOut, new char[10]);        // cb may be non‑null

        // invoke close() – should return early without touching the writer
        writerWithNullOut.close();

        // flush() must NOT be called again because out was null
        Mockito.verify(mockWriter, Mockito.times(1)).flush();

        // the underlying mock writer must still have been closed only once
        // (the call from the first scenario)
        Mockito.verify(mockWriter, Mockito.times(1)).close();
    }
}
