package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamException;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamReader)}.
 */
public class IOUtilities_close_9_SDTest {

    @Test
    public void testClose() throws Exception {
        // 1. Verify that a normal reader is closed without error.
        XMLStreamReader normalReader = mock(XMLStreamReader.class);
        IOUtilities.close(normalReader);
        verify(normalReader, times(1)).close();

        // 2. Verify that an exception thrown by close() is suppressed.
        XMLStreamReader throwingReader = mock(XMLStreamReader.class);
        doThrow(new XMLStreamException("boom")).when(throwingReader).close();

        // The method should not propagate the exception.
        try {
            IOUtilities.close(throwingReader);
        } catch (Exception e) {
            fail("IOUtilities.close should suppress XMLStreamException, but it threw: " + e);
        }
        // Still should have attempted to close the reader.
        verify(throwingReader, times(1)).close();

        // 3. Verify that passing null does nothing and does not throw.
        try {
            // Cast null to XMLStreamReader to avoid ambiguous overload resolution.
            IOUtilities.close((XMLStreamReader) null);
        } catch (Exception e) {
            fail("IOUtilities.close should handle null without throwing, but it threw: " + e);
        }
    }
}
