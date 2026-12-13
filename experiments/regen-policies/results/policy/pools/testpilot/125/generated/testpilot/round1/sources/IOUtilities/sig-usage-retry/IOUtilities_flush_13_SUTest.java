package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import static org.junit.Assert.*;

public class IOUtilities_flush_13_SUTest {

    @Test
    public void testFlush() throws XMLStreamException {
        // Normal case – writer.flush() should be invoked exactly once
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(writer);
        Mockito.verify(writer, Mockito.times(1)).flush();

        // Exceptional case – writer.flush() throws XMLStreamException,
        // IOUtilities.flush should swallow the exception and not re‑throw it
        XMLStreamWriter badWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("boom")).when(badWriter).flush();

        // No exception should propagate out of the call
        IOUtilities.flush(badWriter);
        // Verify that flush was still attempted
        Mockito.verify(badWriter, Mockito.times(1)).flush();
    }
}
