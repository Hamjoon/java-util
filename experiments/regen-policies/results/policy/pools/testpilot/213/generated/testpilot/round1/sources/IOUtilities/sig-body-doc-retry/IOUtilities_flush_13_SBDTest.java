package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamWriter;
import javax.xml.stream.XMLStreamException;

public class IOUtilities_flush_13_SBDTest {

    @Test
    public void testFlush() throws Exception {
        // Create a mock XMLStreamWriter
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);

        // 1. Normal case: writer.flush() should be invoked exactly once
        IOUtilities.flush(writer);
        Mockito.verify(writer, Mockito.times(1)).flush();

        // 2. Exception‑suppressing case: make flush() throw XMLStreamException
        Mockito.reset(writer);
        Mockito.doThrow(new XMLStreamException("forced exception")).when(writer).flush();

        // The method should swallow the exception and not propagate it
        try {
            IOUtilities.flush(writer);
        } catch (Exception e) {
            fail("IOUtilities.flush should suppress XMLStreamException, but it propagated: " + e);
        }
        // Verify that flush() was still called despite the exception
        Mockito.verify(writer, Mockito.times(1)).flush();

        // 3. Null writer: should be a no‑op and not throw any exception
        try {
            // Cast null to XMLStreamWriter to disambiguate the overloaded method
            IOUtilities.flush((XMLStreamWriter) null);
        } catch (Exception e) {
            fail("IOUtilities.flush should handle null writer without throwing, but it threw: " + e);
        }
    }
}
