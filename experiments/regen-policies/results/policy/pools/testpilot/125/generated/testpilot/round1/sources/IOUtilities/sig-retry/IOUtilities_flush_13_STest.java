package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

/**
 * Tests for {@link IOUtilities#flush(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_flush_13_STest {

    @Test
    public void testFlush_NormalOperation() throws Exception {
        // Normal operation: writer.flush() should be invoked exactly once
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).flush();
    }

    @Test
    public void testFlush_ExceptionalOperation() throws Exception {
        // Exceptional operation: writer.flush() throws XMLStreamException.
        // IOUtilities.flush is expected to swallow the exception (no RuntimeException is thrown).
        XMLStreamException xmlEx = new XMLStreamException("boom");
        XMLStreamWriter badWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(xmlEx).when(badWriter).flush();

        // The method should not propagate any exception.
        IOUtilities.flush(badWriter);

        // Verify that flush() was still invoked exactly once despite the exception.
        Mockito.verify(badWriter, Mockito.times(1)).flush();
    }
}
