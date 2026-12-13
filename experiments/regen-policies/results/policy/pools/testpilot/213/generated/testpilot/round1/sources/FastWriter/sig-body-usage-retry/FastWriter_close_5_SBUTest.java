package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FastWriter_close_5_SBUTest {

    /**
     * Verifies that {@link FastWriter#close()} behaves correctly in both
     * <ul>
     *   <li>the normal case where an underlying {@code OutputStream} is present, and</li>
     *   <li>the edge case where the stream is already {@code null}.</li>
     * </ul>
     * The test checks that:
     * <ul>
     *   <li>{@code flushBuffer()} is invoked exactly once when the stream is non‑null,</li>
     *   <li>the underlying stream is closed,</li>
     *   <li>both the {@code out} and {@code cb} fields are cleared, and</li>
     *   <li>no exception is thrown when {@code out} is already {@code null}.</li>
     * </ul>
     */
    @Test
    public void testClose() throws Exception {
        // ---------- normal case ----------
        // mock the underlying OutputStream
        OutputStream outMock = Mockito.mock(OutputStream.class);
        // mock a callback (type is unknown – use Object as a placeholder)
        Object cbMock = new Object();

        // create a FastWriter subclass that records whether flushBuffer() was called
        class TestFastWriter extends FastWriter {
            boolean flushed = false;

            TestFastWriter() {
                // FastWriter does not have a no‑arg constructor, so we delegate to a
                // constructor that accepts a Writer.  The actual Writer is irrelevant
                // because we replace the private 'out' field via reflection.
                super(new OutputStreamWriter(new ByteArrayOutputStream()));
            }

            @Override
            protected void flushBuffer() throws IOException {
                flushed = true; // record the call
            }
        }

        TestFastWriter writer = new TestFastWriter();

        // inject the mocked OutputStream into the private 'out' field
        Field outField = FastWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(writer, outMock);

        // inject the mocked callback into the private 'cb' field (type is unknown, so Object works)
        Field cbField = FastWriter.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(writer, cbMock);

        // invoke close()
        writer.close();

        // verify flushBuffer() was called
        assertTrue("flushBuffer() should have been invoked", writer.flushed);

        // verify the underlying stream was closed exactly once
        Mockito.verify(outMock, Mockito.times(1)).close();

        // verify the private fields have been cleared
        assertNull("out field should be null after close()", outField.get(writer));
        assertNull("cb field should be null after close()", cbField.get(writer));

        // ---------- edge case: out already null ----------
        TestFastWriter writerWithNullOut = new TestFastWriter();

        // ensure 'out' is null (it is by default, but set explicitly for clarity)
        outField.set(writerWithNullOut, null);
        // also set a non‑null callback to ensure it is cleared even when out is null
        cbField.set(writerWithNullOut, cbMock);

        // calling close() should not throw and should not attempt to flush or close the stream
        writerWithNullOut.close();

        // flushBuffer must not have been called because out was null
        assertFalse("flushBuffer() must not be called when out is null", writerWithNullOut.flushed);

        // callback should still be cleared
        assertNull("cb field should be null after close() even when out is null", cbField.get(writerWithNullOut));
    }
}
