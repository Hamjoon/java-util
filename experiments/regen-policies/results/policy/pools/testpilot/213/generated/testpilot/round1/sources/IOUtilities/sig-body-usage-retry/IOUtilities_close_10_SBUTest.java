package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

public class IOUtilities_close_10_SBUTest {

    @Test
    public void testClose() throws XMLStreamException {
        // Case 1: null writer – should be a no‑op and not throw
        IOUtilities.close((XMLStreamWriter) null);

        // Case 2: normal writer – close() should be invoked exactly once
        XMLStreamWriter goodWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.close(goodWriter);
        Mockito.verify(goodWriter, Mockito.times(1)).close();

        // Case 3: writer whose close() throws XMLStreamException – exception must be swallowed
        XMLStreamWriter badWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure")).when(badWriter).close();
        try {
            IOUtilities.close(badWriter);
        } catch (Exception e) {
            fail("IOUtilities.close should swallow XMLStreamException, but it propagated: " + e);
        }
        // Verify that close() was still called despite the exception
        Mockito.verify(badWriter, Mockito.times(1)).close();
    }
}
