package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.BeforeClass;
import org.junit.AfterClass;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class InetAddressUtilitiesTest {

    /** 
     * Verify that the utility class cannot be instantiated (private constructor). 
     * This is a simple sanity check that the constructor is indeed private.
     */
    @Test
    public void testPrivateConstructorIsInaccessible() throws Exception {
        // Use reflection to ensure the constructor is private and throws IllegalAccessException when invoked.
        java.lang.reflect.Constructor<InetAddressUtilities> ctor =
                InetAddressUtilities.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(ctor.getModifiers()));
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Expected IllegalAccessException or InvocationTargetException because constructor is private.");
        } catch (Exception ignored) {
            // Expected path – we don't care about the exact exception type as long as instantiation fails.
        }
    }

    /**
     * getLocalHost() should delegate directly to {@link InetAddress#getLocalHost()}.
     * We compare the two results for equality.
     */
    @Test
    public void testGetLocalHost() throws UnknownHostException {
        InetAddress expected = InetAddress.getLocalHost();
        InetAddress actual = InetAddressUtilities.getLocalHost();
        assertEquals("InetAddressUtilities.getLocalHost() must return the same InetAddress as InetAddress.getLocalHost()", expected, actual);
    }

    /**
     * getIpAddress() should return the raw byte representation of the local host address.
     * The length can be 4 (IPv4) or 16 (IPv6). We assert that the returned array matches the
     * address obtained directly from the InetAddress.
     */
    @Test
    public void testGetIpAddressNormalPath() throws UnknownHostException {
        byte[] expected = InetAddress.getLocalHost().getAddress();
        byte[] actual = InetAddressUtilities.getIpAddress();

        assertNotNull("IP address byte array must not be null", actual);
        assertEquals("IP address byte array length must match the system address length", expected.length, actual.length);
        assertArrayEquals("IP address byte array must match the system address bytes", expected, actual);
    }

    /**
     * Verify that getIpAddress() never returns the fallback array {0,0,0,0}
     * when the system can resolve its own host name (which is the usual case).
     */
    @Test
    public void testGetIpAddressNotFallback() {
        byte[] fallback = new byte[] {0,0,0,0};
        byte[] actual = InetAddressUtilities.getIpAddress();
        // The fallback is only used on exception; under normal circumstances it should differ.
        assertFalse("IP address should not be the fallback {0,0,0,0} on a healthy system",
                Arrays.equals(fallback, actual));
    }

    /**
     * getHostName() should return a non‑null, non‑empty string that matches the host name
     * reported by {@link InetAddress#getHostName()}.
     */
    @Test
    public void testGetHostNameNormalPath() throws UnknownHostException {
        String expected = InetAddress.getLocalHost().getHostName();
        String actual = InetAddressUtilities.getHostName();

        assertNotNull("Host name must not be null", actual);
        assertThat("Host name must not be empty or whitespace", actual.trim(), not(isEmptyOrNullString()));
        assertEquals("Host name returned by utility must match InetAddress.getHostName()", expected, actual);
    }

    /**
     * Verify that getHostName() never returns the fallback string "localhost"
     * when the system can resolve its own host name.
     */
    @Test
    public void testGetHostNameNotFallback() {
        String fallback = "localhost";
        String actual = InetAddressUtilities.getHostName();
        assertThat("Host name should not be the fallback \"localhost\" on a healthy system",
                actual, not(equalTo(fallback)));
    }

    /**
     * Re‑invoke the utility methods multiple times to ensure they are deterministic
     * and do not cache mutable state inadvertently.
     */
    @Test
    public void testRepeatedCallsAreConsistent() throws UnknownHostException {
        InetAddress firstHost = InetAddressUtilities.getLocalHost();
        InetAddress secondHost = InetAddressUtilities.getLocalHost();
        assertEquals(firstHost, secondHost);

        byte[] firstIp = InetAddressUtilities.getIpAddress();
        byte[] secondIp = InetAddressUtilities.getIpAddress();
        assertArrayEquals(firstIp, secondIp);

        String firstName = InetAddressUtilities.getHostName();
        String secondName = InetAddressUtilities.getHostName();
        assertEquals(firstName, secondName);
    }
}
