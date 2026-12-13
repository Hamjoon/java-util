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
public class IOUtilities_flush_13_SDUTest {

    @Test
    public void testFlush() throws Exception {
        // 1. Verify that a normal writer is flushed exactly once.
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).flush();

        // 2. Verify that a writer whose flush() throws an XMLStreamException
        //    does not propagate the exception.
        XMLStreamWriter throwingWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(throwingWriter).flush();

        // The call should swallow the exception – no exception should be thrown.
        IOUtilities.flush(throwingWriter);
        Mockito.verify(throwingWriter, Mockito.times(1)).flush();

        // 3. Verify that passing a null writer is a no‑op and does not throw.
        IOUtilities.flush((XMLStreamWriter) null);
        // No assertion needed – if an exception is thrown the test will fail.
    }
}
