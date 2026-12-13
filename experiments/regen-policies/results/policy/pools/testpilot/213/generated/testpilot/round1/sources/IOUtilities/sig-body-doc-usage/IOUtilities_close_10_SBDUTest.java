package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_close_10_SBDUTest {

    @Test
    public void testClose() {
        // 1. Null writer – should be a no‑op and not throw.
        try {
            IOUtilities.close((XMLStreamWriter) null);
        } catch (Exception e) {
            fail("IOUtilities.close(null) threw an exception: " + e);
        }

        // 2. Writer whose close() throws XMLStreamException – exception must be suppressed.
        XMLStreamWriter throwingWriter = mock(XMLStreamWriter.class);
        try {
            doThrow(new XMLStreamException("simulated")).when(throwingWriter).close();
        } catch (Exception ignored) { /* Mockito setup does not throw */ }

        try {
            IOUtilities.close(throwingWriter);
        } catch (Exception e) {
            fail("IOUtilities.close(throwingWriter) propagated an exception: " + e);
        }
        // Verify that close() was indeed invoked once.
        verify(throwingWriter, times(1)).close();

        // 3. Writer that closes normally – close() should be called exactly once.
        XMLStreamWriter normalWriter = mock(XMLStreamWriter.class);
        try {
            IOUtilities.close(normalWriter);
        } catch (Exception e) {
            fail("IOUtilities.close(normalWriter) threw an unexpected exception: " + e);
        }
        verify(normalWriter, times(1)).close();
    }
}
