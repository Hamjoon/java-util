package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

/**
 * Tests for {@link IOUtilities#flush(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_flush_13_SBUTest {

    @Test
    public void testFlush() throws XMLStreamException {
        // 1. Null writer – should be a no‑op and not throw.
        IOUtilities.flush((XMLStreamWriter) null);

        // 2. Normal writer – flush() should be invoked exactly once.
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).flush();

        // 3. Writer whose flush() throws XMLStreamException – the exception must be swallowed.
        XMLStreamWriter exceptionWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(exceptionWriter).flush();

        // No exception should propagate out of the utility method.
        IOUtilities.flush(exceptionWriter);
        // Verify that flush() was still called despite the exception.
        Mockito.verify(exceptionWriter, Mockito.times(1)).flush();
    }
}
