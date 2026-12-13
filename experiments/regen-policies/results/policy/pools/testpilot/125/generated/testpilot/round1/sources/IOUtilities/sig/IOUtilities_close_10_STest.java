package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_close_10_STest {

    @Test
    public void testClose() throws Exception {
        // Create a mock XMLStreamWriter
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);

        // -----------------------------------------------------------------
        // 1) Normal case – close() succeeds
        // -----------------------------------------------------------------
        IOUtilities.close(writer);
        // verify that close() was invoked exactly once
        Mockito.verify(writer, Mockito.times(1)).close();

        // Reset the mock to clear previous interactions
        Mockito.reset(writer);

        // -----------------------------------------------------------------
        // 2) Exceptional case – close() throws XMLStreamException
        // -----------------------------------------------------------------
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(writer).close();

        // The utility method should swallow the exception and not re‑throw it
        IOUtilities.close(writer);

        // verify that close() was still invoked exactly once despite the exception
        Mockito.verify(writer, Mockito.times(1)).close();
    }
}
