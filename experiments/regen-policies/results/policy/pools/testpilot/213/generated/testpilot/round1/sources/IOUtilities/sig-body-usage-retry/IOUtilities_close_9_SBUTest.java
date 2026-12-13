package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamException;

public class IOUtilities_close_9_SBUTest {

    @Test
    public void testClose() throws XMLStreamException {
        // 1. Normal close – verify that close() is invoked exactly once.
        XMLStreamReader normalReader = Mockito.mock(XMLStreamReader.class);
        IOUtilities.close(normalReader);
        Mockito.verify(normalReader, Mockito.times(1)).close();

        // 2. Exception handling – close() throws XMLStreamException, which should be silently ignored.
        XMLStreamReader exceptionReader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("simulated failure")).when(exceptionReader).close();
        // The method should not propagate the exception.
        IOUtilities.close(exceptionReader);
        Mockito.verify(exceptionReader, Mockito.times(1)).close();

        // 3. Null argument – should be a no‑op and not throw any exception.
        IOUtilities.close((XMLStreamReader) null);
        // No assertion needed; the test will fail if an exception is thrown.
    }
}
