package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

/**
 * Tests for {@link IOUtilities#flush(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_flush_13_SBTest {

    @Test
    public void testFlush() {
        // 1. Verify that passing a null writer does not throw any exception.
        try {
            // Cast null to XMLStreamWriter to disambiguate the overloaded flush methods.
            IOUtilities.flush((XMLStreamWriter) null);
        } catch (Exception e) {
            fail("IOUtilities.flush(null) should not throw an exception, but threw: " + e);
        }

        // 2. Verify that a non‑null writer has its flush() method invoked exactly once,
        //    and that any XMLStreamException thrown by the writer is silently ignored.
        XMLStreamWriter mockWriter = Mockito.mock(XMLStreamWriter.class);
        // Configure the mock to throw an XMLStreamException when flush() is called.
        try {
            Mockito.doThrow(new XMLStreamException("simulated exception"))
                   .when(mockWriter).flush();
        } catch (Exception e) {
            // This block should never be reached; it's only here to satisfy the compiler.
        }

        // The method under test should swallow the exception, not propagate it.
        try {
            IOUtilities.flush(mockWriter);
        } catch (Exception e) {
            fail("IOUtilities.flush should swallow XMLStreamException, but threw: " + e);
        }

        // Verify that flush() was indeed called once on the mock writer.
        Mockito.verify(mockWriter, Mockito.times(1)).flush();
    }
}
