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
public class IOUtilities_flush_13_SDTest {

    @Test
    public void testFlush() {
        // Create a mock XMLStreamWriter that throws an exception when flush() is called
        XMLStreamWriter mockWriter = Mockito.mock(XMLStreamWriter.class);
        try {
            Mockito.doThrow(new XMLStreamException("simulated failure"))
                   .when(mockWriter).flush();
        } catch (Exception ignored) {
            // doThrow never throws; this block is just defensive
        }

        // The flush method should suppress the exception and not propagate it
        IOUtilities.flush(mockWriter);

        // Verify that flush() was indeed invoked exactly once on the mock
        Mockito.verify(mockWriter, Mockito.times(1)).flush();

        // Also verify that passing a null writer does not cause any exception.
        // Cast null to XMLStreamWriter to disambiguate the overloaded method.
        IOUtilities.flush((XMLStreamWriter) null);
    }
}
