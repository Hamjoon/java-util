package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;

public class InetAddressUtilitiesTest {

    /**
     * Verify that the private constructor exists and cannot be invoked normally.
     * We use reflection to ensure it is indeed private and that it can be made
     * accessible without throwing an unexpected exception. This gives us coverage
     * of the defensive “utility‑class‑only” pattern.
     */
    @Test
    public void testPrivateConstructorIsNotPublic() throws Exception {
        Constructor<InetAddressUtilities> ctor = InetAddressUtilities.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", Modifier.isPrivate(ctor.getModifiers()));

        // The constructor should not throw when invoked via reflection (it does nothing but call super()).
        ctor.setAccessible(true);
        Object instance = ctor.newInstance();
        assertNotNull("Instance created via reflection should not be null", instance);
        assertTrue("Instance should be of type InetAddressUtilities", instance instanceof InetAddressUtilities);
    }

    /**
     * Ensure that getLocalHost() returns a non‑null InetAddress and that the
     * returned object is the same as InetAddress.getLocalHost().
     */
    @Test
    public void testGetLocalHost() throws UnknownHostException {
        InetAddress expected = InetAddress.getLocalHost();
        InetAddress actual = InetAddressUtilities.getLocalHost();

        assertNotNull("getLocalHost() must not return null", actual);
        assertEquals("Returned InetAddress should match InetAddress.getLocalHost()", expected, actual);
    }

    /**
     * Verify that getIpAddress() returns the raw byte representation of the
     * local host's IP address. In normal operation this should be identical to
     * getLocalHost().getAddress(). If, for any reason, the call fails, the method
     * returns a 4‑byte zero array – we assert that the length is either 4 or 16
     * (IPv4 or IPv6) and that the content matches the expected address when no
     * exception occurs.
     */
    @Test
    public void testGetIpAddress() throws UnknownHostException {
        byte[] ipFromUtility = InetAddressUtilities.getIpAddress();
        assertNotNull("IP address byte array must not be null", ipFromUtility);
        // IPv4 => 4 bytes, IPv6 => 16 bytes. Any other length would be unexpected.
        assertTrue("IP address length should be 4 (IPv4) or 16 (IPv6)",
                ipFromUtility.length == 4 || ipFromUtility.length == 16);

        // Normal path – compare with the address from InetAddress.getLocalHost()
        InetAddress localHost = InetAddress.getLocalHost();
        byte[] expected = localHost.getAddress();
        assertArrayEquals("Utility should return the same address bytes as InetAddress.getLocalHost()", expected, ipFromUtility);
    }

    /**
     * Verify that getHostName() returns the hostname of the local machine.
     * In the normal case it must be identical to getLocalHost().getHostName().
     */
    @Test
    public void testGetHostName() throws UnknownHostException {
        String hostNameFromUtility = InetAddressUtilities.getHostName();
        assertNotNull("Hostname must not be null", hostNameFromUtility);
        assertFalse("Hostname must not be empty", hostNameFromUtility.trim().isEmpty());

        String expected = InetAddress.getLocalHost().getHostName();
        assertEquals("Utility should return the same hostname as InetAddress.getLocalHost()", expected, hostNameFromUtility);
    }

    /**
     * Simulate a failure scenario for getIpAddress() and getHostName().
     * Because the static method InetAddress.getLocalHost() cannot be mocked
     * without a byte‑code manipulation library (which is disallowed), we
     * achieve a failure by temporarily installing a SecurityManager that
     * denies the permission required to resolve the local host name.
     *
     * The test confirms that the fallback values (0.0.0.0 for IP and
     * "localhost" for hostname) are returned when an exception is thrown.
     */
    @Test
    public void testFallbackWhenLocalHostFails() {
        SecurityManager original = System.getSecurityManager();

        // Install a restrictive SecurityManager that throws a SecurityException
        // when InetAddress.getLocalHost() tries to perform a DNS lookup.
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else
            }

            @Override
            public void checkConnect(String host, int port) {
                // Disallow any network connection attempts that InetAddress may perform.
                throw new SecurityException("Network access blocked for test");
            }
        });

        try {
            // The utility methods should catch the exception and return the defaults.
            byte[] ip = InetAddressUtilities.getIpAddress();
            assertArrayEquals("Fallback IP should be 0.0.0.0 when getLocalHost() fails",
                    new byte[]{0, 0, 0, 0}, ip);

            String host = InetAddressUtilities.getHostName();
            assertEquals("Fallback hostname should be 'localhost' when getLocalHost() fails",
                    "localhost", host);
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests.
            System.setSecurityManager(original);
        }
    }
}
