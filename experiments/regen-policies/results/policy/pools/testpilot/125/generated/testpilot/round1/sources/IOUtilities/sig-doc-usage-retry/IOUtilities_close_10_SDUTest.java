package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import org.mockito.Mockito;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_close_10_SDUTest {

    @Test
    public void testClose() {
        // -------------------------------------------------
        // 1. Verify that a non‑null writer is closed and that
        //    any XMLStreamException thrown by writer.close()
        //    is suppressed (i.e., does not propagate).
        // -------------------------------------------------
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        try {
            // Configure the mock to throw an exception when close() is invoked.
            Mockito.doThrow(new XMLStreamException("simulated failure"))
                   .when(writer).close();
        } catch (Exception e) {
            // If the mock setup fails, the test itself should fail.
            fail("Failed to configure mock XMLStreamWriter: " + e);
        }

        // The utility method should swallow the exception.
        IOUtilities.close(writer);

        // Verify that close() was indeed called exactly once.
        Mockito.verify(writer, Mockito.times(1)).close();

        // -------------------------------------------------
        // 2. Verify that passing a null writer is a no‑op and
        //    does not result in a NullPointerException.
        // -------------------------------------------------
        // Cast null to XMLStreamWriter to disambiguate the overloaded close() methods.
        IOUtilities.close((XMLStreamWriter) null);
        // No exception means the test passes for the null case.
    }
}
