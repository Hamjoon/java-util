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
public class IOUtilities_flush_13_STest {

    @Test
    public void testFlush() throws XMLStreamException {
        // Normal writer – verify that flush() is delegated.
        XMLStreamWriter goodWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(goodWriter);
        Mockito.verify(goodWriter, Mockito.times(1)).flush();

        // Writer that throws XMLStreamException – verify that the exception is swallowed.
        XMLStreamWriter badWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure")).when(badWriter).flush();

        try {
            IOUtilities.flush(badWriter);
        } catch (Exception e) {
            fail("IOUtilities.flush should swallow XMLStreamException, but it propagated: " + e);
        }

        // Even when an exception occurs, flush() should have been invoked.
        Mockito.verify(badWriter, Mockito.times(1)).flush();
    }
}
