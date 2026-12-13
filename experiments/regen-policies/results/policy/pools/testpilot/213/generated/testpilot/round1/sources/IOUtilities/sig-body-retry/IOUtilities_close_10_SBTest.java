package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_close_10_SBTest {

    @Test
    public void testClose() {
        // 1. Normal writer – close should be invoked exactly once.
        XMLStreamWriter normalWriter = mock(XMLStreamWriter.class);
        IOUtilities.close(normalWriter);
        verify(normalWriter, times(1)).close();

        // 2. Writer that throws XMLStreamException – the exception must be swallowed.
        XMLStreamWriter throwingWriter = mock(XMLStreamWriter.class);
        // Configure the mock to throw when close() is called.
        doThrow(new XMLStreamException("simulated")).when(throwingWriter).close();

        // The call must not propagate the exception.
        try {
            IOUtilities.close(throwingWriter);
        } catch (Exception e) {
            fail("IOUtilities.close should swallow XMLStreamException, but it propagated: " + e);
        }
        // Verify that close was still attempted.
        verify(throwingWriter, times(1)).close();

        // 3. Null writer – should be a no‑op and not throw.
        try {
            // Cast null to the specific overload to avoid ambiguity.
            IOUtilities.close((XMLStreamWriter) null);
        } catch (Exception e) {
            fail("IOUtilities.close should handle null without throwing, but it threw: " + e);
        }
    }
}
