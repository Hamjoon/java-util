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
        // ----- normal behaviour: writer.flush() is invoked exactly once -----
        XMLStreamWriter goodWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(goodWriter);
        Mockito.verify(goodWriter, Mockito.times(1)).flush();

        // ----- exceptional behaviour: writer.flush() throws XMLStreamException -----
        XMLStreamWriter badWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(badWriter).flush();

        // The utility method must swallow the exception and not propagate it.
        // If an exception is thrown the test will fail.
        IOUtilities.flush(badWriter);
        Mockito.verify(badWriter, Mockito.times(1)).flush();
    }
}
