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
public class IOUtilities_close_9_STest {

    @Test
    public void testClose() {
        // -----------------------------------------------------------------
        // 1. Normal case – the reader is closed exactly once.
        // -----------------------------------------------------------------
        XMLStreamReader normalReader = Mockito.mock(XMLStreamReader.class);
        IOUtilities.close(normalReader);
        Mockito.verify(normalReader, Mockito.times(1)).close();

        // -----------------------------------------------------------------
        // 2. Exceptional case – close() throws XMLStreamException.
        //    The utility method must swallow the exception and not re‑throw.
        // -----------------------------------------------------------------
        XMLStreamReader exceptionReader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(exceptionReader).close();

        // The call must not propagate the exception.
        IOUtilities.close(exceptionReader);
        Mockito.verify(exceptionReader, Mockito.times(1)).close();

        // -----------------------------------------------------------------
        // 3. Null argument – should be a no‑op and not throw.
        // -----------------------------------------------------------------
        // Cast null to XMLStreamReader to disambiguate the overloaded close methods.
        IOUtilities.close((XMLStreamReader) null);
    }
}
