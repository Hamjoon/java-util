package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamReader)}.
 */
public class IOUtilities_close_9_SUTest {

    @Test
    public void testClose() throws Exception {
        // 1. Normal close – the underlying reader's close() should be invoked.
        XMLStreamReader goodReader = Mockito.mock(XMLStreamReader.class);
        IOUtilities.close(goodReader);
        Mockito.verify(goodReader).close();

        // 2. Exception handling – if the reader throws XMLStreamException,
        //    IOUtilities.close should swallow it and not re‑throw.
        XMLStreamReader badReader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("simulated failure")).when(badReader).close();
        try {
            IOUtilities.close(badReader);
        } catch (Throwable t) {
            fail("IOUtilities.close should swallow XMLStreamException, but it propagated: " + t);
        }
        // verify that close() was still called despite the exception
        Mockito.verify(badReader).close();

        // 3. Null safety – passing null must not throw any exception.
        try {
            IOUtilities.close((XMLStreamReader) null);
        } catch (Throwable t) {
            fail("IOUtilities.close should accept null without throwing, but got: " + t);
        }

        // If we reach here, all expectations are satisfied.
        assertTrue(true);
    }
}
