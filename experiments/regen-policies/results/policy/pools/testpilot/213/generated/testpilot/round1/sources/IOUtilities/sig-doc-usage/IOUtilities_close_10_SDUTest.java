package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_close_10_SDUTest {

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // 1. Normal close – writer.close() should be invoked.
        // -------------------------------------------------
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.close(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).close();

        // -------------------------------------------------
        // 2. Exceptional close – writer.close() throws XMLStreamException
        //    The exception must be suppressed (no exception propagates).
        // -------------------------------------------------
        XMLStreamWriter badWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(badWriter).close();

        // No exception should escape this call.
        IOUtilities.close(badWriter);
        Mockito.verify(badWriter, Mockito.times(1)).close();

        // -------------------------------------------------
        // 3. Null writer – method should be a no‑op and not throw.
        // -------------------------------------------------
        IOUtilities.close((XMLStreamWriter) null);
    }
}
