package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamReader)}.
 */
public class IOUtilities_close_9_STest {

    @Test
    public void testClose() {
        // -------------------------------------------------
        // Normal case – the reader is closed without exception
        // -------------------------------------------------
        XMLStreamReader normalReader = Mockito.mock(XMLStreamReader.class);
        IOUtilities.close(normalReader);
        // verify that close() was invoked exactly once
        Mockito.verify(normalReader, Mockito.times(1)).close();

        // -------------------------------------------------
        // Exceptional case – close() throws XMLStreamException
        // The utility method should swallow the exception
        // -------------------------------------------------
        XMLStreamReader exceptionReader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(exceptionReader).close();

        try {
            IOUtilities.close(exceptionReader);
        } catch (Exception e) {
            fail("IOUtilities.close should swallow XMLStreamException, but it propagated: " + e);
        }
        // verify that close() was still invoked
        Mockito.verify(exceptionReader, Mockito.times(1)).close();

        // -------------------------------------------------
        // Null case – passing null should be a no‑op and not throw
        // -------------------------------------------------
        // Cast null to XMLStreamReader to disambiguate the overloaded close() methods.
        IOUtilities.close((XMLStreamReader) null);
    }
}
