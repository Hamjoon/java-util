package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamWriter;
import javax.xml.stream.XMLStreamException;

/**
 * Tests for {@link IOUtilities#flush(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_flush_13_STest {

    @Test
    public void testFlush() throws Exception {
        // Normal case – the writer should have its flush() method invoked exactly once.
        XMLStreamWriter goodWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(goodWriter);
        Mockito.verify(goodWriter, Mockito.times(1)).flush();

        // Exceptional case – if the writer throws an XMLStreamException,
        // IOUtilities.flush should swallow it and not re‑throw.
        XMLStreamWriter badWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(badWriter).flush();

        // The call must complete without propagating the exception.
        try {
            IOUtilities.flush(badWriter);
        } catch (Exception e) {
            fail("IOUtilities.flush should not propagate exceptions from XMLStreamWriter.flush()");
        }

        // Verify that flush() was still attempted.
        Mockito.verify(badWriter, Mockito.times(1)).flush();
    }
}
