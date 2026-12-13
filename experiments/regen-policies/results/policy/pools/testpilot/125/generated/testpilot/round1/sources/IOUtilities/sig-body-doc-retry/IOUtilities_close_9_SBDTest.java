package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamException;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamReader)}.
 */
public class IOUtilities_close_9_SBDTest {

    @Test
    public void testClose() throws Exception {
        // 1. Verify that a null argument is safely ignored (no exception thrown).
        try {
            // Cast null to XMLStreamReader to avoid overload ambiguity.
            IOUtilities.close((XMLStreamReader) null);
        } catch (Throwable t) {
            fail("IOUtilities.close(null) should not throw any exception, but threw: " + t);
        }

        // 2. Verify that a normal reader is closed exactly once.
        XMLStreamReader normalReader = Mockito.mock(XMLStreamReader.class);
        // No exception is configured for close().
        IOUtilities.close(normalReader);
        // close() should have been invoked once.
        Mockito.verify(normalReader, Mockito.times(1)).close();

        // 3. Verify that an exception thrown by close() is suppressed.
        XMLStreamReader exceptionReader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("simulated")).when(exceptionReader).close();

        try {
            IOUtilities.close(exceptionReader);
        } catch (Throwable t) {
            fail("IOUtilities.close should suppress XMLStreamException, but threw: " + t);
        }
        // Even though an exception was thrown, close() should still have been called.
        Mockito.verify(exceptionReader, Mockito.times(1)).close();
    }
}
