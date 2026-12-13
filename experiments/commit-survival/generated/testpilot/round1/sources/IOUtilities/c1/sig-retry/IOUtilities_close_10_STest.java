package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import javax.xml.stream.XMLStreamWriter;
import org.mockito.Mockito;

/**
 * Tests for {@link IOUtilities#close(javax.xml.stream.XMLStreamWriter)}.
 */
public class IOUtilities_close_10_STest {

    @Test
    public void testClose() {
        // 1. Normal writer – verify close() is invoked.
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.close(normalWriter);
        Mockito.verify(normalWriter).close();

        // 2. Null writer – should be a no‑op and not throw.
        // Cast null to XMLStreamWriter to disambiguate the overloaded close() methods.
        IOUtilities.close((XMLStreamWriter) null);

        // 3. Writer whose close() throws an exception – the exception must be swallowed.
        XMLStreamWriter throwingWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new RuntimeException("boom")).when(throwingWriter).close();
        try {
            IOUtilities.close(throwingWriter);
        } catch (Exception e) {
            fail("IOUtilities.close should swallow exceptions thrown by XMLStreamWriter.close()");
        }
        // Even though it threw, close() should still have been called.
        Mockito.verify(throwingWriter).close();
    }
}
