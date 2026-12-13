package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Tests for {@link InetAddressUtilities#getHostName()}.
 */
public class InetAddressUtilities_getHostName_3_SBTest {

    @Test
    public void testGetHostName() {
        // -----------------------------------------------------------------
        // Success path – InetAddress.getLocalHost() returns a mock whose
        // getHostName() returns a known value.
        // -----------------------------------------------------------------
        try (MockedStatic<InetAddress> mockedInet = Mockito.mockStatic(InetAddress.class)) {
            InetAddress mockAddr = Mockito.mock(InetAddress.class);
            Mockito.when(mockAddr.getHostName()).thenReturn("myhost");
            mockedInet.when(InetAddress::getLocalHost).thenReturn(mockAddr);

            String host = InetAddressUtilities.getHostName();
            assertEquals("myhost", host);
        }

        // -----------------------------------------------------------------
        // Failure path – InetAddress.getLocalHost() throws an exception,
        // causing the utility to fall back to the default "localhost".
        // -----------------------------------------------------------------
        try (MockedStatic<InetAddress> mockedInet = Mockito.mockStatic(InetAddress.class)) {
            mockedInet.when(InetAddress::getLocalHost)
                      .thenThrow(new UnknownHostException("simulated failure"));

            String host = InetAddressUtilities.getHostName();
            assertEquals("localhost", host);
        }
    }
}
