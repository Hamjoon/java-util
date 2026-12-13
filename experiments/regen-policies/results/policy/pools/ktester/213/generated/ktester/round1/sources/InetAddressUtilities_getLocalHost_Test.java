package com.cedarsoftware.util;

import java.net.InetAddress;
import java.net.UnknownHostException;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class InetAddressUtilities_getLocalHost_Test {

    private MockedStatic<InetAddress> inetAddressMock;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a static mock for java.net.InetAddress.
        inetAddressMock = mockStatic(InetAddress.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock if it is still open.
        if (inetAddressMock != null) {
            try {
                inetAddressMock.close();
            } catch (Exception ignored) {
                // The mock may have been closed early in a test; ignore the exception.
            }
        }
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> uncheckedExceptionProvider() {
        // AssertionError removed – its constructor signature is not compatible with reflection here.
        return Stream.of(Arguments.of(SecurityException.class, "security denied"), Arguments.of(RuntimeException.class, "runtime failure"), Arguments.of(IllegalStateException.class, "illegal state"));
    }

    @Test
    void testGetLocalHostReturnsSameInetAddress() throws Exception {
        // GIVEN: a deterministic InetAddress instance is returned by InetAddress.getLocalHost()
        InetAddress expected = InetAddress.getByName("127.0.0.1");
        inetAddressMock.when(InetAddress::getLocalHost).thenReturn(expected);
        // WHEN: the utility method is invoked
        InetAddress actual = InetAddressUtilities.getLocalHost();
        // THEN: the returned instance is exactly the one supplied by the mock
        assertSame(expected, actual, "InetAddressUtilities.getLocalHost() should return the InetAddress provided by InetAddress.getLocalHost()");
    }

    @Test
    void testGetLocalHostPropagatesUnknownHostException() {
        // GIVEN: InetAddress.getLocalHost() throws UnknownHostException
        inetAddressMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("mocked failure"));
        // WHEN / THEN: the utility method propagates the exception
        assertThrows(UnknownHostException.class, () -> InetAddressUtilities.getLocalHost(), "InetAddressUtilities.getLocalHost() should propagate UnknownHostException from InetAddress.getLocalHost()");
    }

    /**
     * Normal execution path – no mocking. The method should return a non‑null InetAddress
     * whose host name and address correspond to the machine on which the test runs.
     */
    @Test
    void testGetLocalHostRealResolution() throws Exception {
        // Release the static mock so the real InetAddress.getLocalHost() is used.
        inetAddressMock.close();
        // prevent @AfterEach from closing it again
        inetAddressMock = null;
        InetAddress result = InetAddressUtilities.getLocalHost();
        assertNotNull(result, "Result must not be null");
        String hostName = result.getHostName();
        String hostAddress = result.getHostAddress();
        assertNotNull(hostName, "Host name must not be null");
        assertFalse(hostName.isEmpty(), "Host name must not be empty");
        assertNotNull(hostAddress, "Host address must not be null");
        // Simple IPv4/IPv6 validation pattern.
        Pattern ipPattern = Pattern.compile("^([0-9]{1,3}\\.){3}[0-9]{1,3}$|^\\[?([0-9a-fA-F]{0,4}:){1,7}[0-9a-fA-F]{0,4}\\]?$");
        assertTrue(ipPattern.matcher(hostAddress).matches(), "Host address should match IPv4 or IPv6 format, but was: " + hostAddress);
    }

    /**
     * Consistency test – two successive calls should return equal InetAddress objects.
     */
    @Test
    void testGetLocalHostConsistency() throws Exception {
        // Release the mock to use the real implementation.
        inetAddressMock.close();
        // prevent double‑close in @AfterEach
        inetAddressMock = null;
        InetAddress first = InetAddressUtilities.getLocalHost();
        InetAddress second = InetAddressUtilities.getLocalHost();
        assertEquals(first, second, "Two successive calls to getLocalHost() should return equal InetAddress objects");
    }

    /**
     * Mocked IPv6 address – verify that the utility forwards the exact instance.
     */
    @Test
    void testGetLocalHostReturnsMockedIPv6() throws Exception {
        InetAddress ipv6 = InetAddress.getByName("::1");
        inetAddressMock.when(InetAddress::getLocalHost).thenReturn(ipv6);
        InetAddress result = InetAddressUtilities.getLocalHost();
        assertSame(ipv6, result, "Utility should return the mocked IPv6 InetAddress instance unchanged");
    }

    @ParameterizedTest(name = "{index} => exception={0}")
    @MethodSource("uncheckedExceptionProvider")
    void testGetLocalHostUncheckedExceptionPropagation(Class<? extends Throwable> exceptionClass, String message) throws Exception {
        // Configure the static mock to throw the supplied exception.
        Throwable toThrow = exceptionClass.getConstructor(String.class).newInstance(message);
        inetAddressMock.when(InetAddress::getLocalHost).thenThrow(toThrow);
        // Verify that the same exception propagates out of the utility method.
        Throwable thrown = assertThrows(exceptionClass, () -> InetAddressUtilities.getLocalHost(), () -> "Expected " + exceptionClass.getSimpleName() + " to be propagated");
        assertEquals(message, thrown.getMessage(), "Propagated exception should retain the original message");
    }

    // -----------------------------------------------------------------
    @Test
    void testGetLocalHostReturnsMockedIPv4() throws Exception {
        InetAddress ipv4 = InetAddress.getByName("127.0.0.1");
        inetAddressMock.when(InetAddress::getLocalHost).thenReturn(ipv4);
        InetAddress result = InetAddressUtilities.getLocalHost();
        assertSame(ipv4, result, "Utility should return the mocked IPv4 InetAddress instance unchanged");
    }
}
