package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.InetAddress;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InetAddressUtilities_getIpAddress_Test {

    /**
     * Mocked static context for {@link InetAddressUtilities}.
     */
    private MockedStatic<InetAddressUtilities> mockedStatic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a static mock that calls real methods by default.
        // This allows us to stub only the methods we need (getLocalHost) while
        // letting getIpAddress execute its real implementation.
        mockedStatic = Mockito.mockStatic(InetAddressUtilities.class, Mockito.CALLS_REAL_METHODS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leaking state between tests.
        if (mockedStatic != null) {
            mockedStatic.close();
        }
    }

    private static Stream<Arguments> successfulIpProvider() {
        return Stream.of(Arguments.of("IPv4 loopback 127.0.0.1", new byte[] { 127, 0, 0, 1 }), Arguments.of("IPv6 loopback ::1", new byte[] { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1 }));
    }

    @Test
    void testGetIpAddressWhenLocalHostIsAvailable() throws Exception {
        // GIVEN
        InetAddress mockInet = Mockito.mock(InetAddress.class);
        byte[] expectedBytes = new byte[] { 10, 0, 0, 1 };
        Mockito.when(mockInet.getAddress()).thenReturn(expectedBytes);
        // Stub the static call to getLocalHost() to return our mock.
        mockedStatic.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // WHEN
        byte[] actualBytes = InetAddressUtilities.getIpAddress();
        // THEN
        assertArrayEquals(expectedBytes, actualBytes, "The IP address returned should match the mocked InetAddress value.");
    }

    @Test
    void testGetIpAddressWhenLocalHostThrowsException() throws Exception {
        // GIVEN
        mockedStatic.when(InetAddressUtilities::getLocalHost).thenThrow(new UnknownHostException("Unable to resolve host"));
        // WHEN
        byte[] actualBytes = InetAddressUtilities.getIpAddress();
        // THEN
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, actualBytes, "When getLocalHost throws, getIpAddress should return a zero‑filled byte array.");
    }

    /**
     * Parameterized test that verifies {@code getIpAddress()} returns the exact
     * byte array supplied by a mocked {@link InetAddress}.
     *
     * Two scenarios are covered:
     * <ul>
     *   <li>IPv4 loopback address 127.0.0.1 (4‑byte array)</li>
     *   <li>IPv6 loopback address ::1 (16‑byte array)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => description={0}")
    @MethodSource("successfulIpProvider")
    void testGetIpAddressSuccessful(String description, byte[] mockedBytes) throws Exception {
        // GIVEN
        InetAddress mockInet = Mockito.mock(InetAddress.class);
        Mockito.when(mockInet.getAddress()).thenReturn(mockedBytes);
        mockedStatic.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // WHEN
        byte[] actual = InetAddressUtilities.getIpAddress();
        // THEN
        assertArrayEquals(mockedBytes, actual, "The returned IP address should match the mocked InetAddress value.");
    }

    @Test
    void testGetIpAddressWhenLocalHostThrowsUnknownHostException() throws Exception {
        // GIVEN
        mockedStatic.when(InetAddressUtilities::getLocalHost).thenThrow(new UnknownHostException("Unable to resolve host"));
        // WHEN
        byte[] actual = InetAddressUtilities.getIpAddress();
        // THEN
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, actual, "When getLocalHost throws, getIpAddress should return a zero‑filled byte array.");
    }

    @Test
    void testGetIpAddressWhenLocalHostThrowsSecurityException() throws Exception {
        // GIVEN
        mockedStatic.when(InetAddressUtilities::getLocalHost).thenThrow(new SecurityException("Insufficient permissions"));
        // WHEN
        byte[] actual = InetAddressUtilities.getIpAddress();
        // THEN
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, actual, "SecurityException from getLocalHost must be caught and result in the default byte array.");
    }

    @Test
    void testGetIpAddressWhenGetAddressThrowsRuntimeException() throws Exception {
        // GIVEN
        InetAddress mockInet = Mockito.mock(InetAddress.class);
        Mockito.when(mockInet.getAddress()).thenThrow(new RuntimeException("Unexpected failure"));
        mockedStatic.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // WHEN
        byte[] actual = InetAddressUtilities.getIpAddress();
        // THEN
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, actual, "RuntimeException from InetAddress.getAddress() should be caught and yield the default array.");
    }

    @Test
    void testGetIpAddressWhenGetLocalHostReturnsNull() throws Exception {
        // GIVEN
        mockedStatic.when(InetAddressUtilities::getLocalHost).thenReturn(null);
        // WHEN
        byte[] actual = InetAddressUtilities.getIpAddress();
        // THEN
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, actual, "A null InetAddress leads to NullPointerException which must be handled with the default array.");
    }

    @Test
    void testGetIpAddressWhenGetAddressReturnsNull() throws Exception {
        // GIVEN
        InetAddress mockInet = Mockito.mock(InetAddress.class);
        Mockito.when(mockInet.getAddress()).thenReturn(null);
        mockedStatic.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // WHEN
        byte[] actual = InetAddressUtilities.getIpAddress();
        // THEN
        assertNull(actual, "If InetAddress.getAddress() returns null, getIpAddress() should propagate the null value.");
    }
}
