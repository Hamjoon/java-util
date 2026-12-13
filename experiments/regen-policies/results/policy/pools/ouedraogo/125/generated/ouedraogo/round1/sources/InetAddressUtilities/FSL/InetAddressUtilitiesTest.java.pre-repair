package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * JUnit 4 test cases for {@link InetAddressUtilities}.
 *
 * The tests verify the normal (non‑exceptional) behaviour of the utility methods.
 * Because the methods delegate to {@link java.net.InetAddress#getLocalHost()},
 * the expected values are derived from the same call and therefore remain
 * valid on any host where the tests run.
 */
public class InetAddressUtilitiesTest
{
    /**
     * Verify that {@code getLocalHost()} returns the same instance as
     * {@link java.net.InetAddress#getLocalHost()}.
     */
    @Test
    public void testGetLocalHost() throws UnknownHostException
    {
        InetAddress expected = InetAddress.getLocalHost();
        InetAddress actual   = InetAddressUtilities.getLocalHost();

        // The two objects should be equal (they represent the same host address)
        assertEquals("InetAddressUtilities.getLocalHost() should match InetAddress.getLocalHost()", expected, actual);
    }

    /**
     * Verify that {@code getIpAddress()} returns the byte array of the local host
     * address and that its length corresponds to the address family (IPv4 or IPv6).
     */
    @Test
    public void testGetIpAddress() throws UnknownHostException
    {
        byte[] expected = InetAddress.getLocalHost().getAddress();
        byte[] actual   = InetAddressUtilities.getIpAddress();

        assertNotNull("Returned IP byte array must not be null", actual);
        assertArrayEquals("IP address bytes should match those from InetAddress", expected, actual);

        // The length should be either 4 (IPv4) or 16 (IPv6). Anything else would be unexpected.
        assertTrue("IP address length should be 4 or 16 bytes",
                actual.length == 4 || actual.length == 16);
    }

    /**
     * Verify that {@code getHostName()} returns the same host name as
     * {@link java.net.InetAddress#getHostName()}.
     */
    @Test
    public void testGetHostName()
    {
        String expected = null;
        String actual   = null;

        try
        {
            expected = InetAddress.getLocalHost().getHostName();
        }
        catch (Exception e)
        {
            // If the system cannot resolve the host name, the utility method is expected
            // to fall back to "localhost". Replicate that behaviour for comparison.
            expected = "localhost";
        }

        actual = InetAddressUtilities.getHostName();

        assertNotNull("Host name must not be null", actual);
        assertEquals("Host name should match InetAddress.getHostName() or fallback value", expected, actual);
    }

    /**
     * Simulate an unexpected failure in {@code getIpAddress()} by provoking a
     * security exception.  The test installs a restrictive {@link SecurityManager}
     * that denies the call to {@code InetAddress.getLocalHost()}.  After the test
     * the original security manager is restored.
     *
     * This exercise confirms that the utility method returns the
     * default {@code {0,0,0,0}} array when it cannot obtain the real address.
     */
    @Test
    public void testGetIpAddressWhenExceptionOccurs()
    {
        SecurityManager original = System.getSecurityManager();

        // Install a SecurityManager that throws a SecurityException for any
        // attempt to resolve the local host.
        System.setSecurityManager(new SecurityManager()
        {
            @Override
            public void checkPermission(java.security.Permission perm)
            {
                // Allow everything except the specific permission used by InetAddress.getLocalHost()
                // The permission name is "inetAddress" (implementation specific).  To be safe we
                // deny all network related checks after delegating to the default implementation.
                if (perm instanceof java.net.SocketPermission ||
                    perm.getName().startsWith("resolve"))
                {
                    throw new SecurityException("Denied for test");
                }
                // otherwise allow
            }
        });

        try
        {
            byte[] ip = InetAddressUtilities.getIpAddress();
            assertNotNull("Fallback IP array must not be null", ip);
            assertArrayEquals("When an exception occurs, fallback IP should be {0,0,0,0}",
                    new byte[] {0,0,0,0}, ip);
        }
        finally
        {
            // Restore the original security manager so other tests are not affected.
            System.setSecurityManager(original);
        }
    }

    /**
     * Simulate a failure in {@code getHostName()} by causing {@code getLocalHost()}
     * to throw an exception.  As with the previous test, a custom {@link SecurityManager}
     * is used to block the lookup.  The expected fallback value is "localhost".
     */
    @Test
    public void testGetHostNameWhenExceptionOccurs()
    {
        SecurityManager original = System.getSecurityManager();

        System.setSecurityManager(new SecurityManager()
        {
            @Override
            public void checkPermission(java.security.Permission perm)
            {
                if (perm instanceof java.net.SocketPermission ||
                    perm.getName().startsWith("resolve"))
                {
                    throw new SecurityException("Denied for test");
                }
            }
        });

        try
        {
            String host = InetAddressUtilities.getHostName();
            assertEquals("When an exception occurs, fallback hostname should be 'localhost'",
                    "localhost", host);
        }
        finally
        {
            System.setSecurityManager(original);
        }
    }
}
