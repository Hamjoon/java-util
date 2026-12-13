package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamException;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamReader)}.
 */
public class IOUtilities_close_9_STest {

    @Test
    public void testClose() throws Exception {
        // Normal case: the reader is closed exactly once.
        XMLStreamReader normalReader = Mockito.mock(XMLStreamReader.class);
        IOUtilities.close(normalReader);
        Mockito.verify(normalReader, Mockito.times(1)).close();

        // Exception case: close() throws XMLStreamException, which should be swallowed.
        XMLStreamReader exceptionReader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("forced exception")).when(exceptionReader).close();

        // The method should not propagate the exception.
        try {
            IOUtilities.close(exceptionReader);
        } catch (Exception e) {
            fail("IOUtilities.close should swallow XMLStreamException, but it threw: " + e);
        }
        // Verify that close was still attempted.
        Mockito.verify(exceptionReader, Mockito.times(1)).close();

        // Null case: passing null should be a no‑op and not throw.
        try {
            IOUtilities.close(null);
        } catch (Exception e) {
            fail("IOUtilities.close should handle null without throwing, but it threw: " + e);
        }
    }
}
