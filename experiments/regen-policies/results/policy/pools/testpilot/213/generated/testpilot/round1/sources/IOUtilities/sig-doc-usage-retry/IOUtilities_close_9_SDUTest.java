package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

import static org.junit.Assert.*;

public class IOUtilities_close_9_SDUTest {

    @Test
    public void testClose() throws XMLStreamException {
        // 1. Normal close – verify that close() is invoked exactly once.
        XMLStreamReader normalReader = Mockito.mock(XMLStreamReader.class);
        IOUtilities.close(normalReader);
        Mockito.verify(normalReader, Mockito.times(1)).close();

        // 2. Exception‑throwing close – the XMLStreamException must be suppressed,
        //    i.e., the method should not propagate it.
        XMLStreamReader exceptionReader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(exceptionReader).close();

        // No exception should be thrown from IOUtilities.close(...)
        try {
            IOUtilities.close(exceptionReader);
        } catch (Exception e) {
            fail("IOUtilities.close should suppress XMLStreamException, but it propagated: " + e);
        }
        // Verify that close() was still called.
        Mockito.verify(exceptionReader, Mockito.times(1)).close();

        // 3. Null argument – should be a no‑op and not throw.
        try {
            IOUtilities.close((XMLStreamReader) null);
        } catch (Exception e) {
            fail("IOUtilities.close should handle null without throwing, but it threw: " + e);
        }
    }
}
