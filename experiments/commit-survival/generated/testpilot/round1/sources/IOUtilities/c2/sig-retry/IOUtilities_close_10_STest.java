package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

public class IOUtilities_close_10_STest {

    @Test
    public void testClose() {
        // 1. Normal writer – close() should be invoked exactly once
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.close(writer);
        Mockito.verify(writer, Mockito.times(1)).close();

        // 2. Null writer – should be a no‑op and not throw any exception
        // Cast null to XMLStreamWriter to disambiguate the overloaded close methods
        IOUtilities.close((XMLStreamWriter) null);

        // 3. Writer whose close() throws an exception – the exception must be swallowed
        XMLStreamWriter badWriter = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("boom")).when(badWriter).close();
        IOUtilities.close(badWriter); // no exception should propagate
        Mockito.verify(badWriter, Mockito.times(1)).close();
    }
}
