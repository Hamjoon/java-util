package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_close_10_SBDTest {

    @Test
    public void testClose() throws Exception {
        // 1. Null writer – should do nothing and not throw.
        // Cast null to XMLStreamWriter to disambiguate the overloaded close methods.
        IOUtilities.close((XMLStreamWriter) null);

        // 2. Normal writer – close() should be invoked exactly once.
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.close(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).close();

        // 3. Writer that throws XMLStreamException – exception must be suppressed.
        XMLStreamWriter throwingWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated failure"))
               .when(throwingWriter).close();

        // The call should not propagate the exception.
        try {
            IOUtilities.close(throwingWriter);
        } catch (Exception e) {
            fail("IOUtilities.close should suppress XMLStreamException, but threw: " + e);
        }

        // Verify that close() was still attempted.
        Mockito.verify(throwingWriter, Mockito.times(1)).close();
    }
}
