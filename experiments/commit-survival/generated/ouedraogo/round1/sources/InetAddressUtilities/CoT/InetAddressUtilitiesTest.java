package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.BeforeClass;
import org.junit.AfterClass;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class InetAddressUtilitiesTest {

    /**
     * List of public methods in {@link InetAddressUtilities} with their signatures.
     *
     * <pre>
     * public static InetAddress getLocalHost() throws UnknownHostException
     * public static byte[] getIpAddress()
     * public static String getHostName()
     * </pre>
     */

    /**
     * Verify that the private constructor cannot be invoked publicly
     * and that it exists (utility class pattern).
     */
    @Test
    public void testPrivateConstructorIsInaccessible() throws Exception {
        Constructor<InetAddressUtilities> ctor = InetAddressUtilities.class.getDeclaredConstructor();
        assertTrue("Constructor must be private", Modifier.isPrivate(ctor.getModifiers()));
        ctor.setAccessible(true);
        // invoking the constructor should not throw an exception (it simply calls super())
        Object instance = ctor.newInstance();
        assertNotNull("Instance created via reflection should not be null", instance);
    }

    /**
     * Basic test that {@code getLocalHost()} returns a non‑null {@link InetAddress}
     * and that the method indeed declares {@code throws UnknownHostException}.
     */
    @Test
    public void testGetLocalHostReturnsNonNull() throws UnknownHostException {
        InetAddress address = InetAddressUtilities.getLocalHost();
        assertNotNull("getLocalHost() must not return null", address);
        // The returned address should be the same as InetAddress.getLocalHost()
        InetAddress jdkAddress = InetAddress.getLocalHost();
        assertEquals("Returned address should match java.net.InetAddress.getLocalHost()", jdkAddress, address);
    }

    /**
     * Verify that the declared exception type of {@code getLocalHost()} is
     * {@link UnknownHostException}. This is a compile‑time contract test using reflection.
     */
    @Test
    public void testGetLocalHostDeclaredException() throws NoSuchMethodException {
        Class<?>[] exceptionTypes = InetAddressUtilities.class
                .getMethod("getLocalHost")
                .getExceptionTypes();
        assertEquals("Method should declare exactly one exception", 1, exceptionTypes.length);
        assertEquals("Declared exception should be UnknownHostException",
                UnknownHostException.class, exceptionTypes[0]);
    }

    /**
     * Normal path test for {@code getIpAddress()}.
     * The method should return the same byte array as {@code InetAddress.getLocalHost().getAddress()}.
     */
    @Test
    public void testGetIpAddressNormal() throws UnknownHostException {
        byte[] expected = InetAddressUtilities.getLocalHost().getAddress();
        byte[] actual = InetAddressUtilities.getIpAddress();

        assertNotNull("IP address byte array must not be null", actual);
        assertArrayEquals("IP address byte array should match the address of the local host", expected, actual);
    }

    /**
     * Ensure that each call to {@code getIpAddress()} returns a fresh copy.
     * Mutating the returned array must not affect subsequent calls.
     */
    @Test
    public void testGetIpAddressReturnsCopy() {
        byte[] first = InetAddressUtilities.getIpAddress();
        // mutate the first array
        for (int i = 0; i < first.length; i++) {
            first[i] = (byte) ~first[i];
        }
        byte[] second = InetAddressUtilities.getIpAddress();
        // The second call should give the original (un‑mutated) address
        assertFalse("Mutating the first returned array must not affect the second call",
                java.util.Arrays.equals(first, second));
    }

    /**
     * Normal path test for {@code getHostName()}.
     * The returned name should be equal to {@code InetAddress.getLocalHost().getHostName()}.
     */
    @Test
    public void testGetHostNameNormal() throws UnknownHostException {
        String expected = InetAddressUtilities.getLocalHost().getHostName();
        String actual = InetAddressUtilities.getHostName();

        assertNotNull("Host name must not be null", actual);
        assertEquals("Host name should match the name of the local host", expected, actual);
    }

    /**
     * Edge‑case test: when {@code getLocalHost()} throws an exception,
     * {@code getIpAddress()} should return the fallback array {0,0,0,0}.
     *
     * Because we cannot mock static calls without external libraries,
     * we trigger the fallback by installing a restrictive {@link SecurityManager}
     * that throws a {@link SecurityException} when the JDK attempts to resolve
     * the local host name. The {@code catch (Exception e)} block in the utility
     * class will capture this and return the default value.
     */
    @Test
    public void testGetIpAddressFallbackOnException() {
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything except DNS lookups performed by InetAddress.getLocalHost()
                    if (perm instanceof java.net.SocketPermission &&
                        perm.getName().startsWith("localhost")) {
                        throw new SecurityException("Forced failure for testing");
                    }
                }
            });

            byte[] fallback = InetAddressUtilities.getIpAddress();
            assertArrayEquals("When an exception occurs, fallback IP must be {0,0,0,0}",
                    new byte[]{0, 0, 0, 0}, fallback);
        } finally {
            System.setSecurityManager(original);
        }
    }

    /**
     * Edge‑case test: when {@code getLocalHost()} throws an exception,
     * {@code getHostName()} should return the literal string {@code "localhost"}.
     *
     * The same SecurityManager trick as above forces an exception.
     */
    @Test
    public void testGetHostNameFallbackOnException() {
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    if (perm instanceof java.net.SocketPermission &&
                        perm.getName().startsWith("localhost")) {
                        throw new SecurityException("Forced failure for testing");
                    }
                }
            });

            String fallback = InetAddressUtilities.getHostName();
            assertEquals("When an exception occurs, fallback host name must be \"localhost\"",
                    "localhost", fallback);
        } finally {
            System.setSecurityManager(original);
        }
    }
}
