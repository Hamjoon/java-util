package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamException;

public class IOUtilities_close_9_SBDUTest {

    @Test
    public void testClose() throws Exception {
        // 1. Verify that passing null does not throw any exception.
        try {
            IOUtilities.close((XMLStreamReader) null);
        } catch (Exception e) {
            fail("IOUtilities.close(null) should not throw, but threw: " + e);
        }

        // 2. Verify that a normal close is delegated to the reader.
        XMLStreamReader normalReader = Mockito.mock(XMLStreamReader.class);
        IOUtilities.close(normalReader);
        Mockito.verify(normalReader, Mockito.times(1)).close();

        // 3. Verify that an XMLStreamException from close() is suppressed.
        XMLStreamReader exceptionReader = Mockito.mock(XMLStreamReader.class);
        try {
            Mockito.doThrow(new XMLStreamException("simulated")).when(exceptionReader).close();
        } catch (XMLStreamException e) {
            // This block will never be reached; the exception is only thrown when close() is invoked.
        }

        // The method should swallow the exception, not propagate it.
        try {
            IOUtilities.close(exceptionReader);
        } catch (Exception e) {
            fail("IOUtilities.close should suppress XMLStreamException, but threw: " + e);
        }

        // Ensure close() was still invoked exactly once.
        Mockito.verify(exceptionReader, Mockito.times(1)).close();
    }
}
