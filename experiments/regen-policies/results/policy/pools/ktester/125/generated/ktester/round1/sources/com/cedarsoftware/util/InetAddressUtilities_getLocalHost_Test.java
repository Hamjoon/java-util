package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.InetAddress;
import java.net.UnknownHostException;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class InetAddressUtilities_getLocalHost_Test {

    /**
     * Verifies that {@link InetAddressUtilities#getLocalHost()} returns the same
     * {@link InetAddress} instance that {@link InetAddress#getLocalHost()} provides.
     *
     * @throws UnknownHostException if the local host name could not be resolved.
     */
    @Test
    void testGetLocalHost() throws UnknownHostException {
        // GIVEN – the expected value from the JDK
        InetAddress expected = InetAddress.getLocalHost();
        // WHEN – the method under test is invoked
        InetAddress actual = InetAddressUtilities.getLocalHost();
        // THEN – the two addresses should be equal (same host name and IP)
        assertEquals(expected, actual, "InetAddressUtilities.getLocalHost() should return the same InetAddress as InetAddress.getLocalHost()");
    }

    /**
     * Verify that {@link InetAddressUtilities#getLocalHost()} returns a non‑null
     * {@link InetAddress} instance whose host name matches the system's local host name.
     *
     * @throws UnknownHostException if the underlying JDK call fails (unlikely in this test).
     */
    @Test
    void testGetLocalHost_successfulRetrieval() throws UnknownHostException {
        // GIVEN – the expected value from the JDK
        InetAddress expected = InetAddress.getLocalHost();
        // WHEN – the method under test is invoked
        InetAddress actual = InetAddressUtilities.getLocalHost();
        // THEN – the returned address must be non‑null and equal to the JDK value
        assertNotNull(actual, "Returned InetAddress should not be null");
        assertEquals(expected, actual, "InetAddressUtilities.getLocalHost() should return the same InetAddress as InetAddress.getLocalHost()");
        assertEquals(expected.getHostName(), actual.getHostName(), "Host name of the returned InetAddress should match the system's local host name");
    }

    /**
     * Simulate a scenario where {@link InetAddress#getLocalHost()} throws an
     * {@link UnknownHostException}. The utility method must propagate the exception
     * unchanged.
     */
    @Test
    void testGetLocalHost_propagatesUnknownHostException() {
        // GIVEN – a static mock that forces InetAddress.getLocalHost() to throw
        try (MockedStatic<InetAddress> mockedInet = Mockito.mockStatic(InetAddress.class)) {
            mockedInet.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("Simulated failure"));
            // WHEN / THEN – the utility should re‑throw the same exception type
            UnknownHostException thrown = assertThrows(UnknownHostException.class, InetAddressUtilities::getLocalHost, "Expected getLocalHost() to propagate UnknownHostException");
            assertEquals("Simulated failure", thrown.getMessage(), "Exception message should be preserved");
        }
    }

    /**
     * Force an unexpected {@link RuntimeException} (specifically a {@link NullPointerException})
     * from the underlying JDK call and verify that it bubbles up unchanged.
     */
    @Test
    void testGetLocalHost_propagatesRuntimeException() {
        // GIVEN – a static mock that throws a NullPointerException
        try (MockedStatic<InetAddress> mockedInet = Mockito.mockStatic(InetAddress.class)) {
            mockedInet.when(InetAddress::getLocalHost).thenThrow(new NullPointerException("Simulated NPE"));
            // WHEN / THEN – the unchecked exception should propagate
            NullPointerException thrown = assertThrows(NullPointerException.class, InetAddressUtilities::getLocalHost, "Expected getLocalHost() to propagate NullPointerException");
            assertEquals("Simulated NPE", thrown.getMessage(), "Exception message should be preserved");
        }
    }
}
