package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamWriter;
import java.io.Closeable;   // added import for explicit cast

public class IOUtilities_close_10_STest {

    @Test
    public void testClose() {
        // Normal case: writer is non‑null and close() succeeds
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.close(writer);
        Mockito.verify(writer).close();

        // Null case: should be a no‑op and not throw.
        // Cast null to a specific overload to avoid ambiguity.
        IOUtilities.close((Closeable) null);

        // Exception case: writer.close() throws, but the method should swallow it
        XMLStreamWriter badWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new RuntimeException("boom")).when(badWriter).close();

        try {
            IOUtilities.close(badWriter);
        } catch (Exception e) {
            fail("IOUtilities.close should swallow exceptions from XMLStreamWriter.close()");
        }

        // Verify that close() was still invoked on the bad writer
        Mockito.verify(badWriter).close();
    }
}
