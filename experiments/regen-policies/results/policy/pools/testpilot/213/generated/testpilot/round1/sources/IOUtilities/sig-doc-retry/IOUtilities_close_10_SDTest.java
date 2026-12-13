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
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_close_10_SDTest {

    @Test
    public void testClose() {
        // Arrange: create a mock XMLStreamWriter that throws an exception on close()
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        try {
            Mockito.doThrow(new XMLStreamException("simulated failure"))
                   .when(writer).close();
        } catch (Exception ignored) {
            // Mockito's doThrow does not actually throw here; this block is just for safety.
        }

        // Act: invoke the utility method – it should swallow the exception
        IOUtilities.close(writer);

        // Assert: verify that close() was indeed called exactly once
        Mockito.verify(writer, Mockito.times(1)).close();

        // Also verify that passing a null writer does not throw any exception.
        // Cast null to the specific overload to avoid ambiguity.
        IOUtilities.close((XMLStreamWriter) null);
    }
}
