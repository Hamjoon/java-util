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
public class IOUtilities_close_9_SBTest {

    @Test
    public void testClose() {
        // 1. Passing null should be a no‑op and must not throw.
        try {
            IOUtilities.close(null);
        } catch (Exception e) {
            fail("IOUtilities.close(null) threw an exception: " + e);
        }

        // 2. Normal reader – close() should be invoked exactly once.
        XMLStreamReader goodReader = mock(XMLStreamReader.class);
        IOUtilities.close(goodReader);
        verify(goodReader, times(1)).close();

        // 3. Reader whose close() throws XMLStreamException – the exception must be swallowed.
        XMLStreamReader badReader = mock(XMLStreamReader.class);
        try {
            doThrow(new XMLStreamException("simulated failure")).when(badReader).close();
        } catch (Exception e) {
            // Mockito's doThrow does not actually throw here; this block is just defensive.
        }

        try {
            IOUtilities.close(badReader);
        } catch (Exception e) {
            fail("IOUtilities.close(badReader) propagated an exception: " + e);
        }
        // Verify that close() was still called despite the exception.
        verify(badReader, times(1)).close();
    }
}
