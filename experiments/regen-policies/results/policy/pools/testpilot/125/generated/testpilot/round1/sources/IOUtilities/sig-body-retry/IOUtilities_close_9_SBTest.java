package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamReader)}.
 */
public class IOUtilities_close_9_SBTest {

    @Test
    public void testClose() {
        // 1. Normal reader – close() should be invoked exactly once.
        XMLStreamReader normalReader = Mockito.mock(XMLStreamReader.class);
        IOUtilities.close(normalReader);
        Mockito.verify(normalReader, Mockito.times(1)).close();

        // 2. Reader whose close() throws XMLStreamException – the exception must be swallowed.
        XMLStreamReader exceptionReader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(exceptionReader).close();
        // No exception should escape this call.
        IOUtilities.close(exceptionReader);
        Mockito.verify(exceptionReader, Mockito.times(1)).close();

        // 3. Null reader – should be a no‑op and not throw.
        IOUtilities.close((XMLStreamReader) null);
        // If we reach this point without an exception the test passes.
    }
}
