package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import java.net.InetAddress;
import java.net.UnknownHostException;

@ExtendWith(MockitoExtension.class)
class InetAddressUtilities_getLocalHost_Test {

    /**
     * Mocked static context InetAddressUtilities_getLocalHost_Test{@link InetAddress}.
     */
    private MockedStatic<InetAddress> inetAddressMock;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the static mock before each test.
        inetAddressMock = mockStatic(InetAddress.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leaking state between tests.
        if (inetAddressMock != null) {
            inetAddressMock.close();
        }
    }

    // -----------------------------------------------------------------
    @Test
    void testGetLocalHostReturnsExpectedInetAddress() throws UnknownHostException {
        // Arrange: create a mock InetAddress that returns a known host name.
        InetAddress mockAddress = mock(InetAddress.class);
        String expectedHostName = "mocked-host.example.com";
        when(mockAddress.getHostName()).thenReturn(expectedHostName);
        // Mock the static call to return our mock address.
        inetAddressMock.when(InetAddress::getLocalHost).thenReturn(mockAddress);
        // Act
        InetAddress result = InetAddressUtilities.getLocalHost();
        // Assert
        assertNotNull(result, "Result should never be null");
        assertEquals(expectedHostName, result.getHostName(), "Host name returned by utility must match the mocked host name");
    }

    // -----------------------------------------------------------------
    @Test
    void testGetLocalHostPropagatesUnknownHostException() {
        // Arrange
        inetAddressMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("simulated failure"));
        // Act & Assert
        assertThrows(UnknownHostException.class, InetAddressUtilities::getLocalHost, "Utility should propagate UnknownHostException unchanged");
    }

    @Test
    void testGetLocalHostPropagatesSecurityException() {
        // Arrange
        inetAddressMock.when(InetAddress::getLocalHost).thenThrow(new SecurityException("access denied"));
        // Act & Assert
        assertThrows(SecurityException.class, InetAddressUtilities::getLocalHost, "Utility should propagate SecurityException unchanged");
    }

    @Test
    void testGetLocalHostPropagatesRuntimeException() {
        // Arrange
        inetAddressMock.when(InetAddress::getLocalHost).thenThrow(new NullPointerException("simulated NPE"));
        // Act & Assert
        assertThrows(NullPointerException.class, InetAddressUtilities::getLocalHost, "Utility should propagate unchecked RuntimeException unchanged");
    }

    // -----------------------------------------------------------------
    @Test
    void testGetLocalHostEqualsStandardCall() throws UnknownHostException {
        // Arrange: let the static mock delegate to the real implementation.
        inetAddressMock.when(InetAddress::getLocalHost).thenCallRealMethod();
        // Act
        // real call
        InetAddress expected = InetAddress.getLocalHost();
        InetAddress actual = InetAddressUtilities.getLocalHost();
        // Assert
        assertEquals(expected, actual, "Utility should return the exact same InetAddress instance as java.net.InetAddress.getLocalHost()");
    }

    @Test
    void testGetLocalHostHostNameNotEmpty() throws UnknownHostException {
        // Arrange: delegate to real method to obtain a genuine address.
        inetAddressMock.when(InetAddress::getLocalHost).thenCallRealMethod();
        // Act
        InetAddress result = InetAddressUtilities.getLocalHost();
        // Assert
        String hostName = result.getHostName();
        assertNotNull(hostName, "Host name must not be null");
        assertFalse(hostName.isEmpty(), "Host name must not be empty");
    }

    @Test
    void testGetLocalHostRepeatedCallsConsistent() throws UnknownHostException {
        // Arrange: delegate to real method.
        inetAddressMock.when(InetAddress::getLocalHost).thenCallRealMethod();
        // Act
        InetAddress firstCall = InetAddressUtilities.getLocalHost();
        InetAddress secondCall = InetAddressUtilities.getLocalHost();
        // Assert
        assertEquals(firstCall, secondCall, "Two successive calls to getLocalHost() should return equal InetAddress objects");
    }
}