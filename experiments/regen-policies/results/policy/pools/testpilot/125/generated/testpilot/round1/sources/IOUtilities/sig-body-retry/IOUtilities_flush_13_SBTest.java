package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

/**
 * Tests for {@link IOUtilities#flush(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_flush_13_SBTest {

    @Test
    public void testFlush() {
        // 1. Normal operation – writer.flush() should be invoked exactly once.
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).flush();

        // 2. Writer that throws XMLStreamException – the exception must be swallowed.
        XMLStreamWriter throwingWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure")).when(throwingWriter).flush();
        try {
            IOUtilities.flush(throwingWriter);
            // No exception should propagate; reaching here means the method behaved correctly.
        } catch (Exception e) {
            fail("IOUtilities.flush should ignore XMLStreamException, but it propagated: " + e);
        }
        // Verify that flush was still attempted.
        Mockito.verify(throwingWriter, Mockito.times(1)).flush();

        // 3. Null writer – should be a no‑op and not throw.
        try {
            // Cast null to XMLStreamWriter to disambiguate the overload.
            IOUtilities.flush((XMLStreamWriter) null);
        } catch (Exception e) {
            fail("IOUtilities.flush should handle null writer without throwing, but got: " + e);
        }
    }
}
