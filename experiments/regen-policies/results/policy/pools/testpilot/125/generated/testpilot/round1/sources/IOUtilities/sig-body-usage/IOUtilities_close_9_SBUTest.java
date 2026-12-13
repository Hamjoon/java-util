package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

import static org.junit.Assert.*;

public class IOUtilities_close_9_SBUTest {

    @Test
    public void testClose() {
        // 1. Null argument – should be a no‑op and not throw.
        IOUtilities.close((XMLStreamReader) null);

        // 2. Normal close – verify that close() is invoked exactly once.
        XMLStreamReader normalReader = Mockito.mock(XMLStreamReader.class);
        IOUtilities.close(normalReader);
        Mockito.verify(normalReader, Mockito.times(1)).close();

        // 3. Reader whose close() throws XMLStreamException – the exception must be swallowed.
        XMLStreamReader exceptionReader = Mockito.mock(XMLStreamReader.class);
        try {
            Mockito.doThrow(new XMLStreamException("simulated failure"))
                   .when(exceptionReader).close();
        } catch (Exception ignored) {
            // Mockito's doThrow does not actually throw here; this block is just defensive.
        }
        // The call must not propagate the exception.
        IOUtilities.close(exceptionReader);
        // Verify that close() was still attempted.
        Mockito.verify(exceptionReader, Mockito.times(1)).close();
    }
}
