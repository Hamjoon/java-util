package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

/**
 * Tests for {@link SystemUtilities#getNetworkInterfaces()}.
 */
public class SystemUtilities_getNetworkInterfaces_11_SBTest {

    @Test
    public void testGetNetworkInterfaces() throws SocketException, java.net.UnknownHostException {
        // Mock a single NetworkInterface that is up, not loopback and has one address.
        NetworkInterface mockNi = Mockito.mock(NetworkInterface.class);
        Mockito.when(mockNi.isUp()).thenReturn(true);
        Mockito.when(mockNi.getName()).thenReturn("eth0");
        Mockito.when(mockNi.getDisplayName()).thenReturn("Ethernet 0");
        Mockito.when(mockNi.isLoopback()).thenReturn(false);

        InetAddress mockAddr = InetAddress.getByName("192.168.1.2");
        Enumeration<InetAddress> addrEnum = Collections.enumeration(Arrays.asList(mockAddr));
        Mockito.when(mockNi.getInetAddresses()).thenReturn(addrEnum);

        // Mock the static call NetworkInterface.getNetworkInterfaces()
        Enumeration<NetworkInterface> niEnum = Collections.enumeration(Arrays.asList(mockNi));
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(niEnum);

            // Invoke the method under test
            List<SystemUtilities.NetworkInfo> result = SystemUtilities.getNetworkInterfaces();

            // Verify the result
            assertNotNull("Result list should not be null", result);
            assertEquals("Exactly one network interface should be returned", 1, result.size());

            SystemUtilities.NetworkInfo info = result.get(0);
            assertEquals("eth0", info.getName());
            assertEquals("Ethernet 0", info.getDisplayName());
            assertFalse("Interface should not be marked as loopback", info.isLoopback());
            assertThat("Addresses should contain the mocked address",
                    info.getAddresses(), Matchers.contains(mockAddr));
        }
    }
}
