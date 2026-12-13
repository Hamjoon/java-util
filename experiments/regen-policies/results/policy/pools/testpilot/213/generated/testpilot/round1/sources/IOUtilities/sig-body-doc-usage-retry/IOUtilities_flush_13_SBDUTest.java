package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

public class IOUtilities_flush_13_SBDUTest {

    @Test
    public void testFlush() throws XMLStreamException {
        // 1. Normal flush – writer is not null and does not throw
        XMLStreamWriter normalWriter = mock(XMLStreamWriter.class);
        IOUtilities.flush(normalWriter);
        // verify that flush() was invoked exactly once
        verify(normalWriter, times(1)).flush();

        // 2. Flush that throws XMLStreamException – should be suppressed
        XMLStreamWriter exceptionWriter = mock(XMLStreamWriter.class);
        doThrow(new XMLStreamException("forced exception")).when(exceptionWriter).flush();

        try {
            IOUtilities.flush(exceptionWriter);
            // No exception should propagate; if we reach here the test passes for this case.
        } catch (Exception e) {
            fail("IOUtilities.flush should suppress XMLStreamException, but it propagated: " + e);
        }
        // verify that flush() was still invoked
        verify(exceptionWriter, times(1)).flush();

        // 3. Null writer – should be a no‑op and not throw
        try {
            IOUtilities.flush((XMLStreamWriter) null);
        } catch (Exception e) {
            fail("IOUtilities.flush should handle null writer without throwing, but got: " + e);
        }
    }
}
