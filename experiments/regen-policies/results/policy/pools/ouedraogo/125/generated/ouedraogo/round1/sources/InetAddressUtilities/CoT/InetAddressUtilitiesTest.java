package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * JUnit‑4 test suite for {@link InetAddressUtilities}.
 *
 * The suite is built in three logical parts:
 *
 * 1. **Public method list** – extracted from the source.
 * 2. **Basic functional tests** – verify the normal (non‑exceptional) behaviour using the real JVM
 *    networking facilities.
 * 3. **Edge‑case / exception tests** – force {@code InetAddress.getLocalHost()} to fail by mocking the
 *    static method and assert that the fallback values defined in {@code InetAddressUtilities} are
 *    returned.
 *
 * All tests run with JUnit‑4 and Mockito (inline static mocking). No other libraries are used,
 * and no subclassing or mocking of library‑internal abstractions occurs.
 */
public class InetAddressUtilitiesTest {

    // -------------------------------------------------------------------------
    // 1.  Public method signatures extracted from InetAddressUtilities
    // -------------------------------------------------------------------------
    // public static InetAddress getLocalHost() throws UnknownHostException
    // public static byte[] getIpAddress()
    // public static String getHostName()
    // -------------------------------------------------------------------------

    // -------------------------------------------------------------------------
    // 2.  Basic functional tests (real environment)
    // -------------------------------------------------------------------------

    /**
     * Verifies that {@code getLocalHost()} returns a non‑null {@link InetAddress}
     * and that the returned address matches the JVM's view of the local host.
     */
    @Test
    public void testGetLocalHostReturnsValidInetAddress() throws UnknownHostException {
        InetAddress fromUtility = InetAddressUtilities.getLocalHost();
        InetAddress fromJVM = InetAddress.getLocalHost();

        assertNotNull("InetAddressUtilities.getLocalHost() should not return null", fromUtility);
        // The two addresses should be equal (the utility simply forwards the call)
        assertEquals("Utility should return the same InetAddress as InetAddress.getLocalHost()", 
                     fromJVM, fromUtility);
    }

    /**
     * Checks that {@code getIpAddress()} returns the raw byte representation of the
     * local host address and that its length corresponds to the address family
     * (IPv4 → 4 bytes, IPv6 → 16 bytes). The test does not assume a particular family;
     * it only asserts that the array is non‑null and non‑empty.
     */
    @Test
    public void testGetIpAddressReturnsAddressBytes() throws UnknownHostException {
        byte[] ip = InetAddressUtilities.getIpAddress();
        assertNotNull("IP address byte array must not be null", ip);
        assertThat("IP address byte array must contain at least one byte", ip.length, greaterThan(0));

        // Verify that the bytes correspond to the address returned by InetAddress.getLocalHost()
        byte[] expected = InetAddress.getLocalHost().getAddress();
        assertArrayEquals("Utility should return the same byte array as the JVM's InetAddress", 
                          expected, ip);
    }

    /**
     * Ensures that {@code getHostName()} returns the host name reported by the JVM.
     */
    @Test
    public void testGetHostNameReturnsValidName() throws UnknownHostException {
        String hostName = InetAddressUtilities.getHostName();
        assertNotNull("Host name must not be null", hostName);
        assertFalse("Host name must not be empty", hostName.isEmpty());

        // Compare with the JVM's view
        String expected = InetAddress.getLocalHost().getHostName();
        assertEquals("Utility should return the same host name as InetAddress.getLocalHost()", 
                     expected, hostName);
    }

    // -------------------------------------------------------------------------
    // 3.  Edge‑case / exception handling tests (mocked failures)
    // -------------------------------------------------------------------------

    /**
     * Forces {@code InetAddress.getLocalHost()} to throw {@link UnknownHostException}
     * and verifies that {@code getLocalHost()} propagates the exception (as declared).
     */
    @Test
    public void testGetLocalHostThrowsWhenUnderlyingCallFails() {
        try (MockedStatic<InetAddress> mocked = Mockito.mockStatic(InetAddress.class)) {
            mocked.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("mocked failure"));

            try {
                InetAddressUtilities.getLocalHost();
                fail("Expected UnknownHostException to be thrown");
            } catch (UnknownHostException ex) {
                assertEquals("mocked failure", ex.getMessage());
            }
        }
    }

    /**
     * When {@code InetAddress.getLocalHost()} throws an exception, {@code getIpAddress()}
     * must return the fallback array {@code {0,0,0,0}}.
     */
    @Test
    public void testGetIpAddressReturnsFallbackOnException() {
        try (MockedStatic<InetAddress> mocked = Mockito.mockStatic(InetAddress.class)) {
            mocked.when(InetAddress::getLocalHost).thenThrow(new RuntimeException("simulated failure"));

            byte[] ip = InetAddressUtilities.getIpAddress();
            assertNotNull("Fallback IP must not be null", ip);
            assertArrayEquals("Fallback IP should be four zero bytes", 
                              new byte[]{0, 0, 0, 0}, ip);
        }
    }

    /**
     * When {@code InetAddress.getLocalHost()} throws an exception, {@code getHostName()}
     * must return the literal string {@code "localhost"}.
     */
    @Test
    public void testGetHostNameReturnsFallbackOnException() {
        try (MockedStatic<InetAddress> mocked = Mockito.mockStatic(InetAddress.class)) {
            mocked.when(InetAddress::getLocalHost).thenThrow(new RuntimeException("simulated failure"));

            String hostName = InetAddressUtilities.getHostName();
            assertNotNull("Fallback host name must not be null", hostName);
            assertEquals("localhost", hostName);
        }
    }

    /**
     * Additional sanity check: the fallback IP array must always be exactly four bytes,
     * even if the underlying exception is of a different type.
     */
    @Test
    public void testIpFallbackArrayLengthIsAlwaysFour() {
        try (MockedStatic<InetAddress> mocked = Mockito.mockStatic(InetAddress.class)) {
            // Throw a checked exception wrapped in a RuntimeException to simulate any failure mode
            mocked.when(InetAddress::getLocalHost).thenThrow(new RuntimeException(new UnknownHostException()));

            byte[] ip = InetAddressUtilities.getIpAddress();
            assertEquals("Fallback IP array must have length 4", 4, ip.length);
        }
    }

    /**
     * Verify that the fallback host name is exactly "localhost" (lower‑case) and not
     * affected by system locale or other environment factors.
     */
    @Test
    public void testHostNameFallbackIsExactlyLowerCaseLocalhost() {
        try (MockedStatic<InetAddress> mocked = Mockito.mockStatic(InetAddress.class)) {
            mocked.when(InetAddress::getLocalHost).thenThrow(new RuntimeException());

            String hostName = InetAddressUtilities.getHostName();
            assertEquals("Fallback host name must be exactly \"localhost\"", "localhost", hostName);
        }
    }
}
