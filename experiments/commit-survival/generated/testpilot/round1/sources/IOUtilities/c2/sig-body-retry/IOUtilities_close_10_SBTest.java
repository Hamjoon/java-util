package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import org.mockito.Mockito;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_close_10_SBTest {

    @Test
    public void testClose() {
        // 1. Null writer – should be a no‑op and not throw.
        // Cast null to XMLStreamWriter to avoid ambiguity with the overload that accepts Closeable.
        IOUtilities.close((XMLStreamWriter) null);

        // 2. Normal writer – close() should be invoked exactly once.
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.close(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).close();

        // 3. Writer whose close() throws XMLStreamException – the exception must be swallowed.
        XMLStreamWriter exceptionWriter = Mockito.mock(XMLStreamWriter.class);
        try {
            Mockito.doThrow(new XMLStreamException("simulated failure"))
                   .when(exceptionWriter).close();
        } catch (Exception e) {
            // If Mockito setup fails, abort the test.
            fail("Mockito setup failed: " + e);
        }

        // The method under test must not propagate the exception.
        IOUtilities.close(exceptionWriter);
        // Verify that close() was still called exactly once.
        Mockito.verify(exceptionWriter, Mockito.times(1)).close();
    }
}
