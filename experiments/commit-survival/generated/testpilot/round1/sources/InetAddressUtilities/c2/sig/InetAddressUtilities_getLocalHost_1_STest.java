package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

public class InetAddressUtilities_getLocalHost_1_STest {

    @Test
    public void testGetLocalHost() throws UnknownHostException {
        // Obtain the expected value using the JDK's standard method.
        InetAddress expected = InetAddress.getLocalHost();

        // Invoke the method under test.
        InetAddress actual = InetAddressUtilities.getLocalHost();

        // Verify that the result is not null.
        assertNotNull("InetAddressUtilities.getLocalHost() returned null", actual);

        // Verify that the returned address matches the standard JDK result.
        assertEquals("Host address differs", expected.getHostAddress(), actual.getHostAddress());
        assertEquals("Host name differs", expected.getHostName(), actual.getHostName());
    }
}
