package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.MockedStatic;
import java.net.InetAddress;

public class InetAddressUtilities_getHostName_3_SBTest {

    @Test
    public void testGetHostName() {
        // ---------- Normal path: getLocalHost() returns an InetAddress whose getHostName() is "myhost" ----------
        try (MockedStatic<InetAddressUtilities> mocked = Mockito.mockStatic(InetAddressUtilities.class, Mockito.CALLS_REAL_METHODS)) {
            // Create a mock InetAddress
            InetAddress mockAddr = Mockito.mock(InetAddress.class);
            Mockito.when(mockAddr.getHostName()).thenReturn("myhost");

            // Stub the static getLocalHost() to return our mock address
            mocked.when(InetAddressUtilities::getLocalHost).thenReturn(mockAddr);

            // Call the method under test
            String hostName = InetAddressUtilities.getHostName();

            // Verify the expected hostname is returned
            assertEquals("myhost", hostName);
        }

        // ---------- Exceptional path: getLocalHost() throws an exception and the method falls back to "localhost" ----------
        try (MockedStatic<InetAddressUtilities> mocked = Mockito.mockStatic(InetAddressUtilities.class, Mockito.CALLS_REAL_METHODS)) {
            // Stub the static getLocalHost() to throw an exception
            mocked.when(InetAddressUtilities::getLocalHost).thenThrow(new RuntimeException("simulated failure"));

            // Call the method under test
            String hostName = InetAddressUtilities.getHostName();

            // Verify the fallback value is returned
            assertEquals("localhost", hostName);
        }
    }
}
