package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

/**
 * JUnit‑4 test suite for {@link InetAddressUtilities}.
 *
 * The suite contains one test per public method, exercising the normal
 * (happy‑path) behaviour, typical edge‑cases and the class‑design contract
 * (private constructor).  All objects are created via real constructors or
 * factory methods – no mocking or subclassing of library types is performed,
 * in accordance with the task constraints.
 */
public class InetAddressUtilitiesTest {

    /**
     * Verify that {@code getLocalHost()} returns a non‑null {@link InetAddress}
     * instance and that the returned object behaves like a normal address.
     */
    @Test
    public void testGetLocalHost_ReturnsNonNullInetAddress() throws UnknownHostException {
        InetAddress addr = InetAddressUtilities.getLocalHost();
        assertNotNull("Local host should not be null", addr);
        assertThat("Result must be an InetAddress", addr, instanceOf(InetAddress.class));

        // The address should be usable – calling a method that can throw an
        // exception must not fail in a typical environment.
        try {
            // Using a tiny timeout to keep the test fast; the result may be
            // true or false depending on the environment, but the call itself
            // must not throw.
            addr.isReachable(100);
        } catch (Exception e) {
            fail("Calling isReachable on the local address threw an exception: " + e);
        }
    }

    /**
     * Verify that {@code getIpAddress()} returns the same byte array that
     * {@link InetAddress#getAddress()} returns for the local host.
     *
     * The test accepts both IPv4 (4‑byte) and IPv6 (16‑byte) results because the
     * underlying JVM may prefer either format.
     */
    @Test
    public void testGetIpAddress_ReturnsMatchingByteArray() {
        byte[] ipFromUtility = InetAddressUtilities.getIpAddress();
        assertNotNull("IP byte array must not be null", ipFromUtility);
        assertThat("IP length must be either 4 (IPv4) or 16 (IPv6)",
                ipFromUtility.length, anyOf(equalTo(4), equalTo(16)));

        try {
            byte[] ipFromInet = InetAddressUtilities.getLocalHost().getAddress();
            assertArrayEquals("Utility IP must equal InetAddress.getAddress()", ipFromInet, ipFromUtility);
        } catch (UnknownHostException e) {
            fail("Unexpected UnknownHostException while obtaining local host: " + e);
        }
    }

    /**
     * Verify that {@code getHostName()} returns a non‑empty string.
     *
     * In a correctly configured environment the method should return the
     * machine’s host name; if an error occurs the fallback value “localhost”
     * is still a non‑empty string, satisfying the contract.
     */
    @Test
    public void testGetHostName_ReturnsNonEmptyString() {
        String hostName = InetAddressUtilities.getHostName();
        assertNotNull("Host name must not be null", hostName);
        assertFalse("Host name must contain at least one non‑whitespace character",
                hostName.trim().isEmpty());
    }

    /**
     * Ensure the class cannot be instantiated via normal code – the only
     * constructor is private.  The test accesses the constructor reflectively
     * to confirm its visibility and that an instance can be created only by
     * breaking encapsulation (which is intentional for utility classes).
     */
    @Test
    public void testPrivateConstructor_IsNotInstantiableDirectly() throws Exception {
        Constructor<InetAddressUtilities> ctor = InetAddressUtilities.class.getDeclaredConstructor();
        assertTrue("Constructor must be private", Modifier.isPrivate(ctor.getModifiers()));

        // Make it accessible and instantiate to prove the constructor exists.
        ctor.setAccessible(true);
        InetAddressUtilities instance = ctor.newInstance();
        assertNotNull("Instance created via reflection should not be null", instance);
    }
}
