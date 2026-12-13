package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_close_9_SBDTest {

    @Test
    public void testClose() {
        // 1. Null argument should be ignored without exception
        try {
            IOUtilities.close(null);
        } catch (Exception e) {
            fail("IOUtilities.close(null) should not throw, but threw: " + e);
        }

        // 2. Normal close: verify that close() is invoked exactly once
        XMLStreamReader normalReader = mock(XMLStreamReader.class);
        try {
            IOUtilities.close(normalReader);
        } catch (Exception e) {
            fail("IOUtilities.close(normalReader) should not throw, but threw: " + e);
        }
        verify(normalReader, times(1)).close();

        // 3. Exception during close: the exception must be suppressed
        XMLStreamReader exceptionReader = mock(XMLStreamReader.class);
        try {
            doThrow(new XMLStreamException("forced")).when(exceptionReader).close();
        } catch (Exception e) {
            // This block should never be reached; it's just defensive
        }
        try {
            IOUtilities.close(exceptionReader);
        } catch (Exception e) {
            fail("IOUtilities.close(exceptionReader) should suppress XMLStreamException, but threw: " + e);
        }
        // Even though an exception was thrown by close(), the method should have attempted to close once
        verify(exceptionReader, times(1)).close();
    }
}
