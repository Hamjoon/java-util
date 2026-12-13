package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamWriter;
import javax.xml.stream.XMLStreamException;

public class IOUtilities_close_10_SBTest {

    @Test
    public void testClose() throws XMLStreamException {
        // 1. Passing a null writer should not throw any exception.
        XMLStreamWriter nullWriter = null;
        try {
            IOUtilities.close(nullWriter);
        } catch (Exception e) {
            fail("IOUtilities.close(null) should not throw, but threw: " + e);
        }

        // 2. A normal writer should have its close() method invoked exactly once.
        XMLStreamWriter normalWriter = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.close(normalWriter);
        Mockito.verify(normalWriter, Mockito.times(1)).close();

        // 3. If the writer throws XMLStreamException, the exception must be swallowed.
        XMLStreamWriter exceptionWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("simulated exception"))
               .when(exceptionWriter).close();

        try {
            IOUtilities.close(exceptionWriter);
        } catch (Exception e) {
            fail("IOUtilities.close should swallow XMLStreamException, but threw: " + e);
        }
        // Verify that close() was still called once despite the exception.
        Mockito.verify(exceptionWriter, Mockito.times(1)).close();
    }
}
