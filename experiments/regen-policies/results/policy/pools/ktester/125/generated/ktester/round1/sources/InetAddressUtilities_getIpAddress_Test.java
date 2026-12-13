package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.InetAddress;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InetAddressUtilities_getIpAddress_Test {

    /**
     * Mocked static context for {@link InetAddressUtilities}.
     */
    private MockedStatic<InetAddressUtilities> utilitiesMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh static mock for each test to avoid cross‑test interference.
        utilitiesMock = Mockito.mockStatic(InetAddressUtilities.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock; this also restores the original static behaviour.
        utilitiesMock.close();
    }

    /**
     * Supplies test data for {@link #testGetIpAddress_NormalOperation}.
     *
     * @return a stream of arguments: description, mocked return bytes, expected bytes.
     */
    private static Stream<Arguments> provideNormalIpAddresses() {
        return Stream.of(// Loop‑back IPv4 127.0.0.1
        Arguments.of("Loop‑back IPv4 (127.0.0.1)", new byte[] { 127, 0, 0, 1 }, new byte[] { 127, 0, 0, 1 }), // Typical private IPv4 address 192.168.1.100
        Arguments.of("Private IPv4 (192.168.1.100)", new byte[] { (byte) 192, (byte) 168, 1, 100 }, new byte[] { (byte) 192, (byte) 168, 1, 100 }), // IPv6 loop‑back ::1 (16‑byte representation)
        Arguments.of("IPv6 loop‑back (::1)", new byte[] { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1 }, new byte[] { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1 }), // Broadcast IPv4 255.255.255.255 (signed bytes become -1)
        Arguments.of("Broadcast IPv4 (255.255.255.255)", new byte[] { (byte) 255, (byte) 255, (byte) 255, (byte) 255 }, new byte[] { -1, -1, -1, -1 }), // IPv4‑mapped IPv6 ::ffff:192.168.1.1
        Arguments.of("IPv4‑mapped IPv6 (::ffff:192.168.1.1)", new byte[] { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, (byte) 255, (byte) 255, (byte) 192, (byte) 168, 1, 1 }, new byte[] { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, -1, -1, -64, -88, 1, 1 }));
    }

    @Test
    void testGetIpAddress_ReturnsLocalHostAddress() throws UnknownHostException {
        // GIVEN
        byte[] expectedBytes = new byte[] { (byte) 192, (byte) 168, 1, 100 };
        InetAddress mockInet = mock(InetAddress.class);
        when(mockInet.getAddress()).thenReturn(expectedBytes);
        // Mock the static call InetAddressUtilities.getLocalHost() to return our mock.
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // WHEN
        byte[] actual = InetAddressUtilities.getIpAddress();
        // THEN
        assertArrayEquals(expectedBytes, actual, "The returned byte array should match the mocked InetAddress address.");
    }

    @Test
    void testGetIpAddress_WhenException_ReturnsZeroedArray() throws UnknownHostException {
        // GIVEN
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new UnknownHostException("simulated failure"));
        // WHEN
        byte[] actual = InetAddressUtilities.getIpAddress();
        // THEN
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, actual, "When getLocalHost() throws, the method should return a zeroed IP array.");
    }

    /**
     * Parameterized test that verifies {@code getIpAddress()} forwards the exact
     * byte array returned by {@code InetAddress#getAddress()} for a variety of
     * IPv4 and IPv6 addresses.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNormalIpAddresses")
    void testGetIpAddress_NormalOperation(String description, byte[] mockedBytes, byte[] expectedBytes) throws UnknownHostException {
        // GIVEN: a mocked InetAddress that returns the supplied byte array.
        InetAddress mockInet = mock(InetAddress.class);
        when(mockInet.getAddress()).thenReturn(mockedBytes);
        // Mock the static call to return our mocked InetAddress.
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // WHEN
        byte[] actual = InetAddressUtilities.getIpAddress();
        // THEN
        assertArrayEquals(expectedBytes, actual, () -> "Expected IP bytes for case: " + description);
    }

    @Test
    void testGetIpAddress_UnknownHostException_ReturnsZeroedArray() throws UnknownHostException {
        // GIVEN: getLocalHost() throws UnknownHostException.
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new UnknownHostException("simulated failure"));
        // WHEN
        byte[] actual = InetAddressUtilities.getIpAddress();
        // THEN
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, actual, "When getLocalHost() throws UnknownHostException, a zeroed IPv4 array should be returned.");
    }

    @Test
    void testGetIpAddress_RuntimeExceptionFromGetLocalHost_ReturnsZeroedArray() throws UnknownHostException {
        // GIVEN: getLocalHost() throws a generic RuntimeException (e.g., SecurityException).
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new RuntimeException("security violation"));
        // WHEN
        byte[] actual = InetAddressUtilities.getIpAddress();
        // THEN
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, actual, "When getLocalHost() throws RuntimeException, a zeroed IPv4 array should be returned.");
    }

    @Test
    void testGetIpAddress_NullInetAddress_ReturnsZeroedArray() throws UnknownHostException {
        // GIVEN: getLocalHost() unexpectedly returns null.
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(null);
        // WHEN
        byte[] actual = InetAddressUtilities.getIpAddress();
        // THEN
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, actual, "When getLocalHost() returns null, the method should catch the NPE and return a zeroed array.");
    }

    @Test
    void testGetIpAddress_GetAddressThrowsRuntimeException_ReturnsZeroedArray() throws UnknownHostException {
        // GIVEN: InetAddress#getAddress() throws a RuntimeException.
        InetAddress mockInet = mock(InetAddress.class);
        when(mockInet.getAddress()).thenThrow(new RuntimeException("access denied"));
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // WHEN
        byte[] actual = InetAddressUtilities.getIpAddress();
        // THEN
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, actual, "When getAddress() throws RuntimeException, a zeroed array should be returned.");
    }
}
