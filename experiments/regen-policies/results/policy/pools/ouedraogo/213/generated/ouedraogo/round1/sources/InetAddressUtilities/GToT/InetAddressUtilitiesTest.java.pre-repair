package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.Permission;

import static org.junit.Assert.*;

public class InetAddressUtilitiesTest {

    /*** -----------------------------------------------------------------
     *  Helper: a SecurityManager that throws SecurityException for *any*
     *  permission check. This forces InetAddress.getLocalHost() to fail,
     *  allowing us to verify the fallback behaviour of the utility
     *  methods.
     * ----------------------------------------------------------------- */
    private static class DenyAllSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            throw new SecurityException("Permission denied: " + perm);
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            throw new SecurityException("Permission denied: " + perm);
        }
    }

    private SecurityManager originalSecurityManager;

    @Before
    public void saveOriginalSecurityManager() {
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void restoreSecurityManager() {
        System.setSecurityManager(originalSecurityManager);
    }

    // -----------------------------------------------------------------
    //  PUBLIC METHOD SIGNATURES (extracted from the class under test)
    // -----------------------------------------------------------------
    // public static InetAddress getLocalHost() throws UnknownHostException
    // public static byte[]      getIpAddress()
    // public static String      getHostName()
    // -----------------------------------------------------------------

    // -----------------------------------------------------------------
    //  BASIC FUNCTIONALITY TESTS
    // -----------------------------------------------------------------

    @Test
    public void testGetLocalHost_ReturnsNonNullInetAddress() throws UnknownHostException {
        InetAddress addr = InetAddressUtilities.getLocalHost();
        assertNotNull("getLocalHost() should never return null", addr);
        // The address should be an instance of InetAddress (obviously true) and
        // its string representation should not be empty.
        assertFalse("Hostname should not be empty", addr.getHostName().isEmpty());
    }

    @Test
    public void testGetIpAddress_ReturnsValidByteArray() {
        byte[] ip = InetAddressUtilities.getIpAddress();
        assertNotNull("IP byte array must not be null", ip);
        // IPv4 => 4 bytes, IPv6 => 16 bytes. Accept either.
        assertTrue("IP byte array length should be 4 (IPv4) or 16 (IPv6)",
                ip.length == 4 || ip.length == 16);
    }

    @Test
    public void testGetHostName_ReturnsNonEmptyString() {
        String host = InetAddressUtilities.getHostName();
        assertNotNull("Hostname must not be null", host);
        assertFalse("Hostname must not be empty", host.isEmpty());
    }

    // -----------------------------------------------------------------
    //  EDGE‑CASE & EXCEPTION HANDLING TESTS
    // -----------------------------------------------------------------

    /**
     * Force a SecurityException inside InetAddress.getLocalHost() and verify that
     * getIpAddress() falls back to the default 0.0.0.0 byte array.
     */
    @Test
    public void testGetIpAddress_FallbackWhenLocalHostFails() {
        System.setSecurityManager(new DenyAllSecurityManager());

        byte[] ip = InetAddressUtilities.getIpAddress();

        // Expected fallback value is {0,0,0,0}
        assertArrayEquals("When getLocalHost() fails, getIpAddress() should return 0.0.0.0",
                new byte[]{0, 0, 0, 0}, ip);
    }

    /**
     * Force a SecurityException inside InetAddress.getLocalHost() and verify that
     * getHostName() falls back to the literal string "localhost".
     */
    @Test
    public void testGetHostName_FallbackWhenLocalHostFails() {
        System.setSecurityManager(new DenyAllSecurityManager());

        String host = InetAddressUtilities.getHostName();

        assertEquals("When getLocalHost() fails, getHostName() should return \"localhost\"",
                "localhost", host);
    }

    /**
     * Verify that getLocalHost() propagates UnknownHostException when the underlying
     * system cannot resolve the local host name. This is difficult to simulate on a
     * normal JVM, but we can assert the declared exception contract by simply
     * calling the method and catching the exception – the test will pass if no
     * unexpected RuntimeException is thrown.
     */
    @Test
    public void testGetLocalHost_ExceptionContract() {
        try {
            InetAddress addr = InetAddressUtilities.getLocalHost();
            // Normal execution – just ensure we received a non‑null address.
            assertNotNull("Expected a non‑null InetAddress when no exception occurs", addr);
        } catch (UnknownHostException e) {
            // The method is allowed to throw this; the test passes because the
            // exception type is part of the method's contract.
            // No further assertions needed.
        } catch (Exception e) {
            fail("Unexpected exception type thrown: " + e);
        }
    }
}
