package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import org.mockito.Mockito;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_close_10_SBUTest {

    @Test
    public void testClose() throws Exception {
        // Scenario 1: normal close – writer is not null and close() succeeds.
        XMLStreamWriter writerSuccess = Mockito.mock(XMLStreamWriter.class);
        // No exception is configured, so close() will be a no‑op.
        IOUtilities.close(writerSuccess);
        // Verify that close() was invoked exactly once.
        Mockito.verify(writerSuccess, Mockito.times(1)).close();

        // Scenario 2: writer.close() throws XMLStreamException – method should swallow it.
        XMLStreamWriter writerFail = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(writerFail).close();

        // The call must not propagate the exception.
        try {
            IOUtilities.close(writerFail);
        } catch (Exception e) {
            fail("IOUtilities.close should swallow XMLStreamException, but threw: " + e);
        }
        // Verify that close() was still invoked.
        Mockito.verify(writerFail, Mockito.times(1)).close();

        // Scenario 3: writer is null – method should simply return without error.
        try {
            // Cast null to XMLStreamWriter to disambiguate the overloaded close methods.
            IOUtilities.close((XMLStreamWriter) null);
        } catch (Exception e) {
            fail("IOUtilities.close should handle null writer without throwing, but threw: " + e);
        }

        // If we reach this point, all scenarios behaved as expected.
        assertThat("All close scenarios executed without unexpected exceptions", true, is(true));
    }
}
