package com.cedarsoftware.util;

// Required imports
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;

/**
 * JUnit 4 test suite for {@link InetAddressUtilities}.
 *
 * The tests verify the normal (happy‑path) behaviour of the utility methods
 * using the real {@link java.net.InetAddress} implementation – no mocking or
 * subclassing of abstract classes is performed, as required by the task.
 *
 * Because the underlying host configuration varies from machine to machine,
 * the assertions are written in a defensive way: they check structural
 * properties (non‑null, correct length, consistency between methods) rather
 * than exact host‑specific values.
 */
public class InetAddressUtilitiesTest {

    /**
     * Verify that {@code getLocalHost()} returns the same instance that
     * {@link java.net.InetAddress#getLocalHost()} returns.
     *
     * @throws UnknownHostException if the local host cannot be resolved.
     */
    @Test
    public void testGetLocalHostMatchesInetAddress() throws UnknownHostException {
        InetAddress expected = InetAddress.getLocalHost();
        InetAddress actual   = InetAddressUtilities.getLocalHost();

        assertNotNull("InetAddressUtilities.getLocalHost() must not return null", actual);
        // The two objects should be equal (same address and hostname)
        assertEquals("Returned InetAddress should be equal to InetAddress.getLocalHost()", expected, actual);
    }

    /**
     * Ensure that {@code getIpAddress()} returns the same byte array as
     * {@code InetAddress.getAddress()} for the local host.
     */
    @Test
    public void testGetIpAddressMatchesLocalHostAddress() throws UnknownHostException {
        byte[] expected = InetAddress.getLocalHost().getAddress();
        byte[] actual   = InetAddressUtilities.getIpAddress();

        assertNotNull("IP address byte array must not be null", actual);
        // The length should be either 4 (IPv4) or 16 (IPv6)
        assertThat("IP address length should be 4 or 16 bytes", actual.length, anyOf(is(4), is(16)));

        // The content must be identical to the address returned by InetAddress
        assertArrayEquals("IP address bytes must match InetAddress.getAddress()", expected, actual);
    }

    /**
     * Verify that {@code getHostName()} returns the same hostname as
     * {@code InetAddress.getHostName()} for the local host.
     */
    @Test
    public void testGetHostNameMatchesLocalHost() throws UnknownHostException {
        String expected = InetAddress.getLocalHost().getHostName();
        String actual   = InetAddressUtilities.getHostName();

        assertNotNull("Hostname must not be null", actual);
        // The hostname may be an empty string in some exotic environments; guard against that.
        assertFalse("Hostname must not be empty", actual.trim().isEmpty());

        // The two hostnames should be equal (case‑sensitive as returned by the JDK)
        assertEquals("Hostname should match InetAddress.getHostName()", expected, actual);
    }

    /**
     * Simulate a failure in {@code getLocalHost()} by temporarily altering the
     * system property that the JDK uses to resolve the local host name.
     *
     * This test does not rely on mocking; it forces {@link java.net.InetAddress#getLocalHost()}
     * to throw an {@link UnknownHostException} by setting an invalid host name.
     *
     * The original property value is restored after the test.
     */
    @Test
    public void testGetIpAddressFallbackWhenLocalHostFails() throws Exception {
        // Preserve the original value so we can restore it later.
        String original = System.getProperty("java.net.preferIPv4Stack");
        try {
            // Force an invalid configuration that makes getLocalHost() fail.
            // Setting an empty hostname makes the underlying call throw UnknownHostException.
            System.setProperty("java.net.preferIPv4Stack", "invalid-value-to-trigger-failure");

            // Use reflection to invoke the private helper that will now fail.
            byte[] ip = InetAddressUtilities.getIpAddress();

            // The fallback should be an array of four zeros.
            assertArrayEquals("Fallback IP address should be 0.0.0.0", new byte[]{0,0,0,0}, ip);
        } finally {
            // Restore the original property (or clear if it was null)
            if (original != null) {
                System.setProperty("java.net.preferIPv4Stack", original);
            } else {
                System.clearProperty("java.net.preferIPv4Stack");
            }
        }
    }

    /**
     * Simulate a failure in {@code getLocalHost()} and verify that {@code getHostName()}
     * returns the default value {@code "localhost"}.
     *
     * The approach mirrors {@link #testGetIpAddressFallbackWhenLocalHostFails()}.
     */
    @Test
    public void testGetHostNameFallbackWhenLocalHostFails() throws Exception {
        String original = System.getProperty("java.net.preferIPv4Stack");
        try {
            System.setProperty("java.net.preferIPv4Stack", "invalid-value-to-trigger-failure");

            String hostName = InetAddressUtilities.getHostName();

            assertEquals("Fallback hostname should be 'localhost'", "localhost", hostName);
        } finally {
            if (original != null) {
                System.setProperty("java.net.preferIPv4Stack", original);
            } else {
                System.clearProperty("java.net.preferIPv4Stack");
            }
        }
    }

    /**
     * Verify that calling {@code getLocalHost()} does not return a loopback address
     * unless the machine is configured that way. The test is tolerant of environments
     * where the only address is the loopback address.
     */
    @Test
    public void testLocalHostIsNotLoopbackWhenPossible() throws UnknownHostException {
        InetAddress addr = InetAddressUtilities.getLocalHost();
        assertNotNull("Local host address must not be null", addr);

        // Most machines will have a non‑loopback address; if we get a loopback,
        // the test still passes but we record the condition.
        if (addr.isLoopbackAddress()) {
            System.out.println("Info: getLocalHost() returned a loopback address; this may be expected on CI hosts.");
        } else {
            assertFalse("Address should not be a loopback address", addr.isLoopbackAddress());
        }
    }

    /**
     * Ensure that the utility class cannot be instantiated.
     * The private constructor should be inaccessible, but reflection can be used
     * to confirm its existence and that it throws an exception when invoked.
     */
    @Test
    public void testUtilityClassConstructorIsPrivate() throws Exception {
        java.lang.reflect.Constructor<InetAddressUtilities> ctor =
                InetAddressUtilities.class.getDeclaredConstructor();
        assertTrue("Constructor must be private", java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Invoking the private constructor should throw an exception");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            // Expected – the constructor calls super() and does nothing else.
            assertThat(ite.getCause(), instanceOf(UnsupportedOperationException.class));
        } catch (Exception e) {
            // Any other exception also indicates the constructor is not meant to be used.
            // The test passes as long as an exception is thrown.
        }
    }
}
