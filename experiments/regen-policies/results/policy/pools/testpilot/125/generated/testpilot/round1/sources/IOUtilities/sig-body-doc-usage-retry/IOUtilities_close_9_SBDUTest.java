package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamException;

public class IOUtilities_close_9_SBDUTest {

    @Test
    public void testClose() throws Exception {
        // 1. Null argument – should be a no‑op and not throw.
        IOUtilities.close((XMLStreamReader) null);

        // 2. Normal close – verify that close() is invoked exactly once.
        XMLStreamReader normalReader = Mockito.mock(XMLStreamReader.class);
        IOUtilities.close(normalReader);
        Mockito.verify(normalReader, Mockito.times(1)).close();

        // 3. Exception during close – the XMLStreamException must be suppressed.
        XMLStreamReader exceptionReader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(exceptionReader).close();

        // The method should swallow the exception; no exception should propagate.
        IOUtilities.close(exceptionReader);
        Mockito.verify(exceptionReader, Mockito.times(1)).close();
    }
}
