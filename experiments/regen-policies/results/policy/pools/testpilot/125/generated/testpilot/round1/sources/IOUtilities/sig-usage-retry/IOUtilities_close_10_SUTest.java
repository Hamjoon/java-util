package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import org.mockito.Mockito;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_close_10_SUTest {

    @Test
    public void testClose() throws Exception {
        // Normal writer – close should be invoked once and no exception thrown.
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.close(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).close();

        // Writer whose close() throws an XMLStreamException – the exception must be swallowed.
        XMLStreamWriter faultyWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(faultyWriter).close();

        try {
            IOUtilities.close(faultyWriter);
        } catch (Exception e) {
            fail("IOUtilities.close should swallow XMLStreamException, but it propagated: " + e);
        }

        // Verify that close() was still called exactly once on the faulty writer.
        Mockito.verify(faultyWriter, Mockito.times(1)).close();
    }
}
