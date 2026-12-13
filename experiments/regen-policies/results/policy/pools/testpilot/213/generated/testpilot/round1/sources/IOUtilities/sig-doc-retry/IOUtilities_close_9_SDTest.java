package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.Closeable;   // needed for the explicit cast

public class IOUtilities_close_9_SDTest {

    @Test
    public void testClose() throws Exception {
        // Mock a reader that throws an exception when close() is invoked
        XMLStreamReader faultyReader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("forced exception"))
               .when(faultyReader).close();

        // The close method should suppress the exception – the test will fail if it propagates
        IOUtilities.close(faultyReader);

        // Verify that close() was indeed called exactly once
        Mockito.verify(faultyReader, Mockito.times(1)).close();

        // Also verify that passing a null reference does not throw any exception.
        // Cast null to Closeable to disambiguate the overloaded close methods.
        IOUtilities.close((Closeable) null);
    }
}
