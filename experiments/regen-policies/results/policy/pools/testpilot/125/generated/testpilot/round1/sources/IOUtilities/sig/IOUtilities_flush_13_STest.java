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
    public void testFlush() throws Exception {
        // ----- Normal operation: writer.flush() should be invoked exactly once -----
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).flush();

        // ----- Exceptional operation: writer.flush() throws XMLStreamException -----
        XMLStreamException xmlEx = new XMLStreamException("boom");
        XMLStreamWriter badWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(xmlEx).when(badWriter).flush();

        try {
            IOUtilities.flush(badWriter);
            fail("Expected RuntimeException to be thrown when XMLStreamWriter.flush() throws XMLStreamException");
        } catch (RuntimeException e) {
            // The RuntimeException should wrap the original XMLStreamException as its cause
            assertSame("The cause of the RuntimeException should be the original XMLStreamException",
                       xmlEx, e.getCause());
        }
    }
}
