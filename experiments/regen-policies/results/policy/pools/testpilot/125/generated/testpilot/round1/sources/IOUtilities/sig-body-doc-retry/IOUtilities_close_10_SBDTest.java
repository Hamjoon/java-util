package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.io.Closeable;   // added import for explicit cast

public class IOUtilities_close_10_SBDTest {

    @Test
    public void testClose() throws Exception {
        // 1. Passing null must not throw any exception.
        // Explicitly cast null to Closeable to disambiguate the overload.
        IOUtilities.close((Closeable) null);

        // 2. Passing a writer that throws XMLStreamException on close must be suppressed.
        XMLStreamWriter mockWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(mockWriter).close();

        // The method should swallow the exception – no exception should propagate to the test.
        IOUtilities.close(mockWriter);

        // Verify that close() was indeed invoked exactly once on the mock.
        Mockito.verify(mockWriter, Mockito.times(1)).close();
    }
}
