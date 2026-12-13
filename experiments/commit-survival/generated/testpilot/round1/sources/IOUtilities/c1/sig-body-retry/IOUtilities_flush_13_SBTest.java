package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

public class IOUtilities_flush_13_SBTest {

    @Test
    public void testFlush() throws Exception {
        // 1. Normal operation – writer is non‑null and flush succeeds
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        // No exception is configured, so flush() will be a no‑op
        IOUtilities.flush(normalWriter);
        // Verify that flush() was indeed invoked
        Mockito.verify(normalWriter, Mockito.times(1)).flush();

        // 2. Writer throws XMLStreamException – should be ignored
        XMLStreamWriter exceptionWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated")).when(exceptionWriter).flush();
        // The method should swallow the exception, so this call must not propagate it
        try {
            IOUtilities.flush(exceptionWriter);
        } catch (Exception e) {
            fail("IOUtilities.flush should ignore XMLStreamException, but it propagated: " + e);
        }
        // Verify that flush() was attempted even though it threw
        Mockito.verify(exceptionWriter, Mockito.times(1)).flush();

        // 3. Null writer – should be a no‑op and not throw
        try {
            // Cast null to the specific overload to avoid ambiguity
            IOUtilities.flush((XMLStreamWriter) null);
        } catch (Exception e) {
            fail("IOUtilities.flush should handle null writer without throwing, but it propagated: " + e);
        }
    }
}
