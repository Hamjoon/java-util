package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import static org.junit.Assert.*;

public class IOUtilities_flush_13_SBDUTest {

    @Test
    public void testFlush() throws Exception {
        // 1. Normal writer – flush should be invoked exactly once.
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).flush();

        // 2. Writer that throws XMLStreamException – the exception must be suppressed.
        XMLStreamWriter throwingWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("forced")).when(throwingWriter).flush();
        // No exception should escape this call.
        IOUtilities.flush(throwingWriter);
        Mockito.verify(throwingWriter, Mockito.times(1)).flush();

        // 3. Null writer – should be a no‑op and not throw.
        IOUtilities.flush((XMLStreamWriter) null);
        // If we reach this point, the null case behaved correctly.
    }
}
