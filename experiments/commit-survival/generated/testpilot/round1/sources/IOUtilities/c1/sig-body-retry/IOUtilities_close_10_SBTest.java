package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import javax.xml.stream.XMLStreamWriter;
import javax.xml.stream.XMLStreamException;
import org.mockito.Mockito;

public class IOUtilities_close_10_SBTest {

    @Test
    public void testClose() {
        // 1. Null writer – should be a no‑op and not throw.
        try {
            // Cast null to the specific overload to avoid ambiguity.
            IOUtilities.close((XMLStreamWriter) null);
        } catch (Exception e) {
            fail("IOUtilities.close(null) threw an exception: " + e);
        }

        // 2. Normal writer – close() should be invoked exactly once.
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.close(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).close();

        // 3. Writer whose close() throws XMLStreamException – the exception must be swallowed.
        XMLStreamWriter throwingWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure")).when(throwingWriter).close();

        // No exception should propagate out of the utility method.
        try {
            IOUtilities.close(throwingWriter);
        } catch (Exception e) {
            fail("IOUtilities.close swallowed XMLStreamException but re‑threw: " + e);
        }

        // Verify that close() was still called once despite the exception.
        Mockito.verify(throwingWriter, Mockito.times(1)).close();
    }
}
