package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamWriter;
import javax.xml.stream.XMLStreamException;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_close_10_SBDUTest {

    @Test
    public void testClose() {
        // 1. Verify that passing a null writer does not throw any exception.
        try {
            // Cast null to XMLStreamWriter to disambiguate the overloaded close methods.
            IOUtilities.close((XMLStreamWriter) null);
        } catch (Exception e) {
            fail("IOUtilities.close(null) should not throw, but threw: " + e);
        }

        // 2. Verify that a normal writer has its close() method invoked.
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.close(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).close();

        // 3. Verify that an exception thrown by close() is suppressed.
        XMLStreamWriter exceptionWriter = Mockito.mock(XMLStreamWriter.class);
        // Configure the mock to throw an XMLStreamException when close() is called.
        Mockito.doThrow(new XMLStreamException("boom")).when(exceptionWriter).close();

        // The method should swallow the XMLStreamException, not propagate it.
        try {
            IOUtilities.close(exceptionWriter);
        } catch (Exception e) {
            fail("IOUtilities.close should suppress XMLStreamException, but threw: " + e);
        }

        // Ensure close() was still invoked on the writer that threw.
        Mockito.verify(exceptionWriter, Mockito.times(1)).close();
    }
}
