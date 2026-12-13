package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.net.InetAddress;

public class InetAddressUtilities_getIpAddress_2_SBTest {

    @Test
    public void testGetIpAddress() throws Exception {
        // --- Scenario 1: successful lookup ---
        // Prepare a mock InetAddress that returns a known byte array.
        byte[] expectedBytes = new byte[] { (byte)192, (byte)168, 1, 100 };
        InetAddress mockInet = Mockito.mock(InetAddress.class);
        Mockito.when(mockInet.getAddress()).thenReturn(expectedBytes);

        // Mock the static class but let all other static methods call the real implementation.
        try (MockedStatic<InetAddressUtilities> mocked =
                     Mockito.mockStatic(InetAddressUtilities.class, Mockito.CALLS_REAL_METHODS)) {

            // Mock only the getLocalHost() static method.
            mocked.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);

            // Call the method under test.
            byte[] actual = InetAddressUtilities.getIpAddress();

            // Verify the returned bytes match the mocked address.
            assertArrayEquals("IP address should match the mocked InetAddress",
                    expectedBytes, actual);
        }

        // --- Scenario 2: exception while obtaining the address ---
        try (MockedStatic<InetAddressUtilities> mocked =
                     Mockito.mockStatic(InetAddressUtilities.class, Mockito.CALLS_REAL_METHODS)) {

            // Force getLocalHost() to throw an exception.
            mocked.when(InetAddressUtilities::getLocalHost)
                  .thenThrow(new RuntimeException("simulated failure"));

            // Call the method under test.
            byte[] actual = InetAddressUtilities.getIpAddress();

            // Expected fallback value when an exception occurs (0.0.0.0).
            byte[] fallback = new byte[] {0, 0, 0, 0};

            // Verify the fallback array is returned.
            assertArrayEquals("IP address should fallback to 0.0.0.0 on exception",
                    fallback, actual);
        }
    }
}
