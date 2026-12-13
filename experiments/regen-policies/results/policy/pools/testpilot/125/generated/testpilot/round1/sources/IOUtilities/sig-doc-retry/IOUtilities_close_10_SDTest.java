package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamWriter;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_close_10_SDTest {

    @Test
    public void testClose() throws Exception {
        // 1. Verify that a non‑null writer is closed and any exception is suppressed.
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        // Simulate an exception when close() is invoked.
        Mockito.doThrow(new RuntimeException("boom")).when(writer).close();

        // The close method should swallow the exception and not propagate it.
        try {
            IOUtilities.close(writer);
        } catch (Throwable t) {
            fail("IOUtilities.close should suppress exceptions, but threw: " + t);
        }

        // Verify that close() was indeed called exactly once.
        Mockito.verify(writer, Mockito.times(1)).close();

        // 2. Verify that passing a null writer does nothing and does not throw.
        try {
            // Cast null to XMLStreamWriter to disambiguate the overloaded close methods.
            IOUtilities.close((XMLStreamWriter) null);
        } catch (Throwable t) {
            fail("IOUtilities.close should handle null without throwing, but threw: " + t);
        }

        // If we reach this point, both scenarios behaved as expected.
        assertThat("Method completed without propagating exceptions", true, is(true));
    }
}
