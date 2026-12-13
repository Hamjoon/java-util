package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import static org.mockito.Mockito.*;

public class IOUtilities_flush_13_SDUTest {

    @Test
    public void testFlush() throws XMLStreamException {
        // 1. Normal flush – verify that flush() is invoked.
        XMLStreamWriter normalWriter = mock(XMLStreamWriter.class);
        IOUtilities.flush(normalWriter);
        verify(normalWriter, times(1)).flush();

        // 2. Flush that throws an exception – the exception must be suppressed.
        XMLStreamWriter exceptionWriter = mock(XMLStreamWriter.class);
        doThrow(new XMLStreamException("simulated failure")).when(exceptionWriter).flush();

        // The call must not propagate the exception.
        IOUtilities.flush(exceptionWriter);
        // Verify that flush() was still attempted.
        verify(exceptionWriter, times(1)).flush();

        // 3. Null writer – should be a no‑op and not throw.
        IOUtilities.flush((XMLStreamWriter) null);
    }
}
