package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

public class IOUtilities_flush_13_STest {

    @Test
    public void testFlush() throws XMLStreamException {
        // ----- Normal case: writer.flush() is invoked exactly once -----
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(writer);
        Mockito.verify(writer, Mockito.times(1)).flush();

        // ----- Exceptional case: writer.flush() throws XMLStreamException -----
        XMLStreamWriter badWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("boom")).when(badWriter).flush();

        try {
            IOUtilities.flush(badWriter);
            fail("Expected a RuntimeException to be thrown when XMLStreamException occurs");
        } catch (RuntimeException e) {
            // The cause should be the original XMLStreamException
            assertThat(e.getCause(), Matchers.instanceOf(XMLStreamException.class));
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
