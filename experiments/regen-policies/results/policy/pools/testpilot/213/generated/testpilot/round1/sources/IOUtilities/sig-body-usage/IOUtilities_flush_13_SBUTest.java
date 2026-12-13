package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

public class IOUtilities_flush_13_SBUTest {

    @Test
    public void testFlush() throws Exception {
        // -------------------------------------------------
        // 1) Normal case – writer.flush() should be invoked once
        // -------------------------------------------------
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).flush();

        // -------------------------------------------------
        // 2) Exceptional case – writer.flush() throws XMLStreamException
        //    The exception must be silently ignored and the method must return normally.
        // -------------------------------------------------
        XMLStreamWriter exceptionWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(exceptionWriter).flush();

        // No exception should propagate out of IOUtilities.flush(...)
        IOUtilities.flush(exceptionWriter);

        // Verify that flush() was still called exactly once despite the exception
        Mockito.verify(exceptionWriter, Mockito.times(1)).flush();
    }
}
