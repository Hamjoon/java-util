package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.Closeable;   // <-- added import for explicit cast

public class IOUtilities_close_9_SBTest {

    @Test
    public void testClose() {
        // 1. Normal case – reader is non‑null and close() succeeds
        XMLStreamReader normalReader = Mockito.mock(XMLStreamReader.class);
        // No special stubbing needed; close() will do nothing
        IOUtilities.close(normalReader);
        // Verify that close() was invoked exactly once
        Mockito.verify(normalReader, Mockito.times(1)).close();

        // 2. Exception case – reader.close() throws XMLStreamException, which should be ignored
        XMLStreamReader exceptionReader = Mockito.mock(XMLStreamReader.class);
        // Configure the mock to throw when close() is called
        Mockito.doThrow(new XMLStreamException("forced exception"))
               .when(exceptionReader).close();

        // The method under test should swallow the exception, so no exception should propagate here
        IOUtilities.close(exceptionReader);
        // Verify that close() was invoked (the exception was thrown internally)
        Mockito.verify(exceptionReader, Mockito.times(1)).close();

        // 3. Null case – passing null should be a no‑op and not throw any exception
        try {
            // Cast null to Closeable to disambiguate the overloaded close() methods
            IOUtilities.close((Closeable) null);
        } catch (Exception e) {
            fail("IOUtilities.close(null) should not throw any exception, but threw: " + e);
        }
    }
}
