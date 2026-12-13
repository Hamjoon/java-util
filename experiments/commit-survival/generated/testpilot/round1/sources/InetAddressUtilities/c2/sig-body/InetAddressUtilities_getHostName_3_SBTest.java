package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class InetAddressUtilities_getHostName_3_SBTest {

    @Test
    public void testGetHostName() throws Exception {
        // Mock the static InetAddress.getLocalHost() method
        try (MockedStatic<InetAddress> mockedInet = Mockito.mockStatic(InetAddress.class)) {

            // --------- Success path: getLocalHost() returns an InetAddress whose getHostName() is "myhost" ----------
            InetAddress mockAddr = Mockito.mock(InetAddress.class);
            Mockito.when(mockAddr.getHostName()).thenReturn("myhost");
            mockedInet.when(InetAddress::getLocalHost).thenReturn(mockAddr);

            String resultSuccess = InetAddressUtilities.getHostName();
            assertEquals("myhost", resultSuccess);

            // --------- Failure path: getLocalHost() throws an exception, method should fall back to "localhost" ----------
            mockedInet.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("simulated failure"));

            String resultFailure = InetAddressUtilities.getHostName();
            assertEquals("localhost", resultFailure);
        }
    }
}
