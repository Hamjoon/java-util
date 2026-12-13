package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.xml.stream.XMLStreamReader;
import org.mockito.Mockito;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamReader)}.
 */
public class IOUtilities_close_9_SUTest {

    @Test
    public void testClose() {
        // Arrange: create a mock XMLStreamReader
        XMLStreamReader mockReader = Mockito.mock(XMLStreamReader.class);

        // Act: invoke the utility method
        IOUtilities.close(mockReader);

        // Assert: the reader's close() method should have been called exactly once
        Mockito.verify(mockReader, Mockito.times(1)).close();

        // Also verify that passing a null reference does not throw any exception.
        // Cast null to the specific overload type to avoid ambiguity.
        try {
            IOUtilities.close((XMLStreamReader) null);
        } catch (Exception e) {
            fail("IOUtilities.close(null) should not throw an exception, but threw: " + e);
        }
    }
}
