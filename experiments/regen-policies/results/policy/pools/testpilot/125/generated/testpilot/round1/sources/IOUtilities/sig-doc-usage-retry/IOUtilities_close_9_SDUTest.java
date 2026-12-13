package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.mockito.Mockito;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamReader)}.
 */
public class IOUtilities_close_9_SDUTest {

    @Test
    public void testClose() {
        // -------------------------------------------------
        // 1. Non‑null XMLStreamReader – close() throws an exception
        // -------------------------------------------------
        XMLStreamReader reader = Mockito.mock(XMLStreamReader.class);
        try {
            // Configure the mock to throw an XMLStreamException when close() is called
            Mockito.doThrow(new XMLStreamException("simulated failure"))
                   .when(reader).close();
        } catch (Exception e) {
            // This should never happen; if it does, the test setup is broken
            fail("Failed to configure mock XMLStreamReader: " + e);
        }

        // The utility method must swallow the exception – no exception should propagate
        IOUtilities.close(reader);

        // Verify that close() was indeed invoked on the mock
        Mockito.verify(reader).close();

        // -------------------------------------------------
        // 2. Null XMLStreamReader – should be a no‑op and not throw
        // -------------------------------------------------
        IOUtilities.close((XMLStreamReader) null);
        // If we reach this point without an exception, the null‑handling behavior is correct
    }
}
