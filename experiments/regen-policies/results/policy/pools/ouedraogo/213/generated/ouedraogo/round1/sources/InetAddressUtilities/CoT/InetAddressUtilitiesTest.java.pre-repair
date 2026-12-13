package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.Permission;
import java.util.Arrays;

import static org.junit.Assert.*;

public class InetAddressUtilitiesTest {

    // ------------------------------------------------------------------------
    // 1.  Public method signatures extracted from InetAddressUtilities
    // ------------------------------------------------------------------------
    // public static InetAddress getLocalHost() throws UnknownHostException
    // public static byte[] getIpAddress()
    // public static String getHostName()

    // ------------------------------------------------------------------------
    // Helper fields for restoring the original SecurityManager after tests that
    // deliberately replace it.
    // ------------------------------------------------------------------------
    private SecurityManager originalSecurityManager;

    @Before
    public void saveOriginalSecurityManager() {
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void restoreSecurityManager() {
        System.setSecurityManager(originalSecurityManager);
    }

    // ------------------------------------------------------------------------
    // 2.  Basic functionality tests
    // ------------------------------------------------------------------------

    /**
     * Verify that {@code getLocalHost()} returns the same value as
     * {@link InetAddress#getLocalHost()}.
     */
    @Test
    public void testGetLocalHost_ReturnsSystemLocalHost() throws UnknownHostException {
        InetAddress expected = InetAddress.getLocalHost();
        InetAddress actual = InetAddressUtilities.getLocalHost();
        assertEquals("InetAddressUtilities.getLocalHost() should equal InetAddress.getLocalHost()", expected, actual);
    }

    /**
     * Verify that {@code getIpAddress()} returns the raw address bytes of the
     * local host.
     */
    @Test
    public void testGetIpAddress_ReturnsLocalHostAddress() throws UnknownHostException {
        byte[] expected = InetAddress.getLocalHost().getAddress();
        byte[] actual = InetAddressUtilities.getIpAddress();

        assertArrayEquals("IP address byte array should match the system's local host address", expected, actual);
    }

    /**
     * Verify that {@code getHostName()} returns the host name of the local host.
     */
    @Test
    public void testGetHostName_ReturnsLocalHostName() throws UnknownHostException {
        String expected = InetAddress.getLocalHost().getHostName();
        String actual = InetAddressUtilities.getHostName();

        assertEquals("Host name should match the system's local host name", expected, actual);
    }

    /**
     * The raw address can be IPv4 (4 bytes) or IPv6 (16 bytes) depending on the
     * JVM/OS configuration.  This test simply asserts that the length is one of the
     * two expected values.
     */
    @Test
    public void testGetIpAddress_LengthIsValid() {
        byte[] ip = InetAddressUtilities.getIpAddress();
        int len = ip.length;
        assertTrue("IP address length should be 4 (IPv4) or 16 (IPv6)", len == 4 || len == 16);
    }

    // ------------------------------------------------------------------------
    // 3.  Edge‑case / exception handling tests
    // ------------------------------------------------------------------------

    /**
     * Force an exception inside {@code getIpAddress()} by installing a
     * {@link SecurityManager} that denies all socket permissions.
     * The method should catch the exception and return a zero‑filled IPv4 array.
     */
    @Test
    public void testGetIpAddress_FallbackOnException() {
        // Install a restrictive SecurityManager
        System.setSecurityManager(new DenyAllSocketPermissionSecurityManager());

        byte[] ip = InetAddressUtilities.getIpAddress();

        // Expected fallback value is a 4‑byte array of zeros
        byte[] expected = new byte[] {0, 0, 0, 0};
        assertArrayEquals("When an exception occurs, getIpAddress() should return {0,0,0,0}", expected, ip);
    }

    /**
     * Similar to the previous test but for {@code getHostName()}.
     * When a security exception prevents the underlying call, the method
     * should return the literal string "localhost".
     */
    @Test
    public void testGetHostName_FallbackOnException() {
        System.setSecurityManager(new DenyAllSocketPermissionSecurityManager());

        String hostName = InetAddressUtilities.getHostName();

        assertEquals("When an exception occurs, getHostName() should return \"localhost\"", "localhost", hostName);
    }

    // ------------------------------------------------------------------------
    // 4.  Private helper SecurityManager used to provoke failures
    // ------------------------------------------------------------------------
    /**
     * SecurityManager that throws {@link SecurityException} for any {@link java.net.SocketPermission}.
     * This causes {@link InetAddress#getLocalHost()} (which performs a socket‑related permission
     * check) to fail, allowing us to test the fallback paths in the utility class.
     */
    private static class DenyAllSocketPermissionSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // Allow everything except socket permissions
            if (perm instanceof java.net.SocketPermission) {
                throw new SecurityException("Socket permission denied for testing");
            }
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }
}
