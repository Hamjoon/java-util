package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamWriter;

import static org.junit.Assert.fail;

public class IOUtilities_close_10_SUTest {

    @Test
    public void testClose() throws Exception {
        // 1. Normal close – verify that close() is delegated to the writer
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.close(normalWriter);
        Mockito.verify(normalWriter).close();

        // 2. Writer that throws an exception – IOUtilities.close should swallow it
        XMLStreamWriter throwingWriter = Mockito.mock(XMLStreamWriter.class);
        RuntimeException boom = new RuntimeException("boom");
        Mockito.doThrow(boom).when(throwingWriter).close();
        try {
            IOUtilities.close(throwingWriter);
            // No exception should propagate; if we reach here the behavior is correct.
        } catch (Exception e) {
            fail("IOUtilities.close should swallow exceptions from XMLStreamWriter.close()");
        }
        Mockito.verify(throwingWriter).close();

        // 3. Null writer – should be a no‑op and not throw
        try {
            IOUtilities.close((XMLStreamWriter) null);
        } catch (Exception e) {
            fail("IOUtilities.close should not throw when passed a null XMLStreamWriter");
        }
    }
}
