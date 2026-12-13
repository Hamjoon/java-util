package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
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
        // Normal case – the reader is non‑null and close() succeeds.
        // -----------------------------------------------------------------
        XMLStreamReader goodReader = Mockito.mock(XMLStreamReader.class);
        IOUtilities.close(goodReader);
        Mockito.verify(goodReader, Mockito.times(1)).close();

        // -----------------------------------------------------------------
        // Exceptional case – close() throws an XMLStreamException.
        // The utility method must swallow the exception and not re‑throw.
        // -----------------------------------------------------------------
        XMLStreamReader badReader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(badReader).close();

        try {
            IOUtilities.close(badReader);
        } catch (Exception e) {
            fail("IOUtilities.close should swallow any exception thrown by XMLStreamReader.close()");
        }
        Mockito.verify(badReader, Mockito.times(1)).close();

        // -----------------------------------------------------------------
        // Null case – passing null must be a no‑op and must not throw.
        // -----------------------------------------------------------------
        try {
            // Cast null to XMLStreamReader to disambiguate the overloaded close() methods.
            IOUtilities.close((XMLStreamReader) null);
        } catch (Exception e) {
            fail("IOUtilities.close should not throw when passed a null reader");
        }
    }
}
