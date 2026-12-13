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
public class IOUtilities_flush_13_SBTest {

    @Test
    public void testFlush() throws Exception {
        // 1. Normal case – writer is non‑null and flush succeeds.
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(writer);
        Mockito.verify(writer, Mockito.times(1)).flush();

        // 2. Exception case – writer.flush() throws XMLStreamException, which must be ignored.
        Mockito.reset(writer);
        Mockito.doThrow(new XMLStreamException("forced")).when(writer).flush();
        try {
            IOUtilities.flush(writer);
        } catch (Exception e) {
            fail("IOUtilities.flush should ignore XMLStreamException, but it propagated: " + e);
        }
        // Even when an exception is thrown, flush should have been invoked exactly once.
        Mockito.verify(writer, Mockito.times(1)).flush();

        // 3. Null writer – method should simply return without throwing.
        try {
            IOUtilities.flush(null);
        } catch (Exception e) {
            fail("IOUtilities.flush should handle null writer without throwing, but got: " + e);
        }
    }
}
