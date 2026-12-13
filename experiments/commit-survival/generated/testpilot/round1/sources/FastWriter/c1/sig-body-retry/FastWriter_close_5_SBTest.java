package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.StringWriter;
import java.lang.reflect.Field;

/**
 * Tests the {@code FastWriter#close()} method.
 *
 * The test covers two situations:
 * <ul>
 *   <li>When the internal {@code out} field is non‑null – the method must flush the buffer,
 *       close the underlying stream, and set both {@code out} and {@code cb} to {@code null}.</li>
 *   <li>When the internal {@code out} field is already {@code null} – the method must return
 *       immediately without touching {@code cb}.</li>
 * </ul>
 */
public class FastWriter_close_5_SBTest {

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // 1. out != null  →  flush, close, nullify fields
        // -------------------------------------------------
        // FastWriter does not have a no‑arg constructor, so we create one with a dummy Writer.
        FastWriter writer = new FastWriter(new StringWriter());

        // mock the underlying OutputStream that FastWriter would use internally
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        // inject the mock into the private 'out' field
        Field outField = FastWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(writer, mockOut);

        // give the writer a non‑null char buffer so we can verify it is cleared
        Field cbField = FastWriter.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(writer, new char[10]);

        // invoke the method under test
        writer.close();

        // verify that the underlying stream was closed exactly once
        Mockito.verify(mockOut, Mockito.times(1)).close();

        // after close both fields must be null
        assertNull("out should be null after close()", outField.get(writer));
        assertNull("cb should be null after close()", cbField.get(writer));

        // -------------------------------------------------
        // 2. out == null  →  early return, cb unchanged
        // -------------------------------------------------
        FastWriter writer2 = new FastWriter(new StringWriter());

        // ensure 'out' is null (default) – no need to set it explicitly
        Field outField2 = FastWriter.class.getDeclaredField("out");
        outField2.setAccessible(true);
        outField2.set(writer2, null);

        // set a non‑null buffer to confirm it stays untouched
        Field cbField2 = FastWriter.class.getDeclaredField("cb");
        cbField2.setAccessible(true);
        char[] originalCb = new char[5];
        cbField2.set(writer2, originalCb);

        // should not throw any exception
        writer2.close();

        // out stays null, cb stays the same (because the method returns early)
        assertNull("out should remain null when already null", outField2.get(writer2));
        assertSame("cb should remain unchanged when out is null", originalCb, cbField2.get(writer2));
    }
}
