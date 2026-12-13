package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.Permission;

/**
 * Comprehensive unit tests for {@link InetAddressUtilities}.
 *
 * <p>Each public method is exercised in its normal path and in an error path
 * where {@code InetAddress.getLocalHost()} throws an exception.  The error
 * path is simulated by installing a restrictive {@link SecurityManager}
 * that denies the permission required by {@code InetAddress.getLocalHost()}.
 * The original security manager (if any) is restored after each test.</p>
 */
public class InetAddressUtilitiesTest {

    /*======================================================================
     *  Normal‑operation tests – the utility should simply delegate to the
     *  corresponding InetAddress methods.
     *====================================================================*/

    @Test
    public void testGetLocalHostReturnsSameInstanceAsInetAddress() throws UnknownHostException {
        InetAddress expected = InetAddress.getLocalHost();
        InetAddress actual   = InetAddressUtilities.getLocalHost();
        assertEquals("InetAddressUtilities.getLocalHost() should return the same InetAddress as InetAddress.getLocalHost()",
                     expected, actual);
    }

    @Test
    public void testGetIpAddressMatchesInetAddress() throws UnknownHostException {
        byte[] expected = InetAddress.getLocalHost().getAddress();
        byte[] actual   = InetAddressUtilities.getIpAddress();
        assertArrayEquals("InetAddressUtilities.getIpAddress() must return the same byte[] as InetAddress.getLocalHost().getAddress()",
                          expected, actual);
    }

    @Test
    public void testGetHostNameMatchesInetAddress() throws UnknownHostException {
        String expected = InetAddress.getLocalHost().getHostName();
        String actual   = InetAddressUtilities.getHostName();
        assertEquals("InetAddressUtilities.getHostName() must return the same name as InetAddress.getLocalHost().getHostName()",
                     expected, actual);
    }

    /*======================================================================
     *  Error‑scenario tests – force InetAddress.getLocalHost() to fail.
     *  The utility methods catch the exception and return the documented
     *  fallback values.
     *====================================================================*/

    @Test
    public void testGetIpAddressFallbackWhenLocalHostFails() {
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {
            // Allow everything except the permission checked by InetAddress.getLocalHost()
            @Override
            public void checkPermission(Permission perm) {
                // No restriction for generic permissions
            }

            @Override
            public void checkConnect(String host, int port) {
                // InetAddress.getLocalHost() performs a connect check; deny it.
                throw new SecurityException("Artificial denial of network access");
            }
        });

        try {
            byte[] ip = InetAddressUtilities.getIpAddress();
            assertArrayEquals("When InetAddress.getLocalHost() throws, getIpAddress() must return {0,0,0,0}",
                              new byte[] {0, 0, 0, 0}, ip);
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }

    @Test
    public void testGetHostNameFallbackWhenLocalHostFails() {
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // Permit everything else
            }

            @Override
            public void checkConnect(String host, int port) {
                // Cause InetAddress.getLocalHost() to fail
                throw new SecurityException("Artificial denial of network access");
            }
        });

        try {
            String host = InetAddressUtilities.getHostName();
            assertEquals("When InetAddress.getLocalHost() throws, getHostName() must return \"localhost\"",
                         "localhost", host);
        } finally {
            System.setSecurityManager(original);
        }
    }

    /*======================================================================
     *  Defensive test – ensure the utility class cannot be instantiated.
     *====================================================================*/

    @Test(expected = IllegalAccessError.class)
    public void testUtilityClassConstructorIsPrivate() throws Exception {
        // Attempt to invoke the private constructor via reflection.
        java.lang.reflect.Constructor<InetAddressUtilities> ctor =
                InetAddressUtilities.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
        } catch (java.lang.reflect.InvocationTargetException e) {
            // The private constructor throws IllegalAccessError via the implicit super() call.
            throw (Error) e.getCause();
        }
    }
}
