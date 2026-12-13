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
public class IOUtilities_close_9_SBTest {

    @Test
    public void testClose() throws Exception {
        // 1. Normal close – the reader should have its close() method invoked exactly once.
        XMLStreamReader normalReader = Mockito.mock(XMLStreamReader.class);
        IOUtilities.close(normalReader);
        Mockito.verify(normalReader, Mockito.times(1)).close();

        // 2. Reader that throws XMLStreamException – the exception must be swallowed.
        XMLStreamReader exceptionReader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("simulated")).when(exceptionReader).close();
        // No exception should propagate out of the utility method.
        IOUtilities.close(exceptionReader);
        // Verify that close() was still called once despite the exception.
        Mockito.verify(exceptionReader, Mockito.times(1)).close();

        // 3. Null reader – the method should simply return without throwing.
        try {
            // Cast null to XMLStreamReader to disambiguate the overloaded close methods.
            IOUtilities.close((XMLStreamReader) null);
        } catch (Throwable t) {
            fail("IOUtilities.close(null) should not throw, but threw: " + t);
        }

        // Additional sanity check: ensure that the method returns void (nothing to assert).
        // The absence of exceptions and the verified interactions constitute the test success.
    }
}
