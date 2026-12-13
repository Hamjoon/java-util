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
 * Tests for {@link IOUtilities#flush(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_flush_13_SDTest {

    @Test
    public void testFlush() {
        // 1. Null writer – should be a no‑op and not throw.
        IOUtilities.flush(null);

        // 2. Normal writer – flush should be delegated.
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).flush();

        // 3. Writer that throws XMLStreamException – flush should suppress the exception.
        XMLStreamWriter exceptionWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(exceptionWriter).flush();

        // The call must not propagate the exception.
        try {
            IOUtilities.flush(exceptionWriter);
        } catch (Exception e) {
            fail("IOUtilities.flush should suppress exceptions, but threw: " + e);
        }

        // Verify that flush was still attempted.
        Mockito.verify(exceptionWriter, Mockito.times(1)).flush();
    }
}
