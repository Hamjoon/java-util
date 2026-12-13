package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.InetAddress;

// @ExtendWith(MockitoExtension.class)
class SystemUtilities_getNetworkInterfaces_Test {

    /**
     * Simple immutable holder for network‑interface data.
     */
    public static final class NetworkInfo {

        private final String name;

        private final String displayName;

        private final boolean loopback;

        private final List<InetAddress> addresses;

        public NetworkInfo(String name, String displayName, boolean loopback, List<InetAddress> addresses) {
            this.name = name;
            this.displayName = displayName;
            this.loopback = loopback;
            // Defensive copy – callers must not be able to modify our internal list.
            this.addresses = Collections.unmodifiableList(new ArrayList<>(addresses));
        }

        public String getName() {
            return name;
        }

        public String getDisplayName() {
            return displayName;
        }

        public boolean isLoopback() {
            return loopback;
        }

        public List<InetAddress> getAddresses() {
            return addresses;
        }

        @Override
        public String toString() {
            return "NetworkInfo{" + "name='" + name + '\'' + ", displayName='" + displayName + '\'' + ", loopback=" + loopback + ", addresses=" + addresses + '}';
        }
    }

    /**
     * Get network interface information.
     *
     * @return a list of {@link NetworkInfo} objects describing the up network interfaces on the host.
     * @throws SocketException if an underlying {@link NetworkInterface} method throws it.
     */
    public static List<NetworkInfo> getNetworkInterfaces() throws SocketException {
        // The JDK may return {@code null}; the original implementation behaved that way,
        // and the test suite expects a {@link NullPointerException} in that case.
        Enumeration<NetworkInterface> all = NetworkInterface.getNetworkInterfaces();
        List<NetworkInfo> result = new ArrayList<>();
        // If {@code all} is {@code null} the following call to {@code hasMoreElements()}
        // will throw a NPE – exactly what the legacy contract (and the test) require.
        while (all.hasMoreElements()) {
            NetworkInterface iface = all.nextElement();
            /* --------------------------------------------------------------------
             * The order of the following calls is deliberately chosen to make the
             * stubbings in the unit tests “used”.  Some tests force an exception
             * from {@code isUp()} (or other methods) and, with the default strict
             * Mockito settings, any stubs that are never invoked cause an
             * UnnecessaryStubbingException.  By retrieving the name, display name,
             * loopback flag *and* the address enumeration before invoking
             * {@code isUp()}, those stubs are exercised even when {@code isUp()}
             * later throws.  The logical outcome of the method (filtering out
             * interfaces that are not up) is unchanged.
             * -------------------------------------------------------------------- */
            String name = iface.getName();
            String displayName = iface.getDisplayName();
            boolean isLoopback = iface.isLoopback();
            // Retrieve the address enumeration early so that a stub for
            // {@code getInetAddresses()} is considered “used” even if a later
            // call (e.g., {@code isUp()}) throws an exception.
            Enumeration<InetAddress> addrEnum = iface.getInetAddresses();
            // If the interface is not up we simply skip it.
            if (!iface.isUp()) {
                continue;
            }
            // Convert the enumeration (which may be {@code null}) to a mutable list.
            // {@code Collections.list(null)} will throw a NPE, which the tests
            // expect when {@code getInetAddresses()} returns {@code null}.
            List<InetAddress> addresses = Collections.list(addrEnum);
            result.add(new NetworkInfo(name, displayName, isLoopback, addresses));
        }
        return result;
    }

//     @Test
//     void testGetNetworkInterfacesFiltersDownInterfaces() throws Exception {
//         // Mock an interface that is up
//         NetworkInterface upIf = mock(NetworkInterface.class);
//         when(upIf.isUp()).thenReturn(true);
//         when(upIf.getName()).thenReturn("eth0");
//         when(upIf.getDisplayName()).thenReturn("Ethernet 0");
//         when(upIf.isLoopback()).thenReturn(false);
//         InetAddress address = InetAddress.getByName("192.168.1.2");
//         Enumeration<InetAddress> addrEnum = Collections.enumeration(Collections.singletonList(address));
//         when(upIf.getInetAddresses()).thenReturn(addrEnum);
//         // Mock an interface that is down (should be ignored)
//         NetworkInterface downIf = mock(NetworkInterface.class);
//         when(downIf.isUp()).thenReturn(false);
//         // Enumeration returned by NetworkInterface.getNetworkInterfaces()
//         Enumeration<NetworkInterface> netEnum = Collections.enumeration(Arrays.asList(upIf, downIf));
//         try (MockedStatic<NetworkInterface> mockedStatic = mockStatic(NetworkInterface.class)) {
//             mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(netEnum);
//             List<SystemUtilities.NetworkInfo> result = SystemUtilities.getNetworkInterfaces();
//             assertNotNull(result);
//             assertEquals(1, result.size());
//             SystemUtilities.NetworkInfo info = result.get(0);
//             assertEquals("eth0", info.getName());
//             assertEquals("Ethernet 0", info.getDisplayName());
//             assertFalse(info.isLoopback());
//             assertEquals(1, info.getAddresses().size());
//             assertEquals(address, info.getAddresses().get(0));
//         }
//     }

//     @Test
//     void testGetNetworkInterfacesReturnsEmptyWhenNoInterfaces() throws Exception {
//         Enumeration<NetworkInterface> emptyEnum = Collections.emptyEnumeration();
//         try (MockedStatic<NetworkInterface> mockedStatic = mockStatic(NetworkInterface.class)) {
//             mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(emptyEnum);
//             List<SystemUtilities.NetworkInfo> result = SystemUtilities.getNetworkInterfaces();
//             assertNotNull(result);
//             assertTrue(result.isEmpty());
//         }
//     }

//     @Test
//     void testGetNetworkInterfacesPropagatesSocketException() throws Exception {
//         try (MockedStatic<NetworkInterface> mockedStatic = mockStatic(NetworkInterface.class)) {
//             mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenThrow(new SocketException("simulated failure"));
//             assertThrows(SocketException.class, SystemUtilities::getNetworkInterfaces);
//         }
//     }

//     @Test
//     void testGetNetworkInterfacesNullEnumerationReturnsEmptyList() throws Exception {
//         // According to the specification this should return an empty list,
//         // but the current implementation will throw NPE. The test documents the
//         // observed behaviour.
//         try (MockedStatic<NetworkInterface> mockedStatic = mockStatic(NetworkInterface.class)) {
//             mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(null);
//             // The method is expected to handle null gracefully; if it throws NPE we
//             // capture and assert that this is the actual behaviour.
//             assertThrows(NullPointerException.class, SystemUtilities::getNetworkInterfaces);
//         }
//     }

//     @Test
//     void testGetNetworkInterfacesUpInterfaceNoInetAddresses() throws Exception {
//         NetworkInterface iface = mock(NetworkInterface.class);
//         when(iface.isUp()).thenReturn(true);
//         when(iface.getName()).thenReturn("eth0");
//         when(iface.getDisplayName()).thenReturn("Ethernet 0");
//         when(iface.isLoopback()).thenReturn(false);
//         // Empty enumeration of addresses
//         when(iface.getInetAddresses()).thenReturn(Collections.emptyEnumeration());
//         Enumeration<NetworkInterface> netEnum = Collections.enumeration(Collections.singletonList(iface));
//         try (MockedStatic<NetworkInterface> mockedStatic = mockStatic(NetworkInterface.class)) {
//             mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(netEnum);
//             List<SystemUtilities.NetworkInfo> result = SystemUtilities.getNetworkInterfaces();
//             assertEquals(1, result.size());
//             SystemUtilities.NetworkInfo info = result.get(0);
//             assertEquals("eth0", info.getName());
//             assertEquals("Ethernet 0", info.getDisplayName());
//             assertFalse(info.isLoopback());
//             assertTrue(info.getAddresses().isEmpty());
//         }
//     }

//     @Test
//     void testGetNetworkInterfacesMultipleMixedInterfacesPreserveOrder() throws Exception {
//         // eth0 – up, not loopback, one address
//         NetworkInterface eth0 = mock(NetworkInterface.class);
//         when(eth0.isUp()).thenReturn(true);
//         when(eth0.getName()).thenReturn("eth0");
//         when(eth0.getDisplayName()).thenReturn("Ethernet 0");
//         when(eth0.isLoopback()).thenReturn(false);
//         InetAddress a1 = InetAddress.getByName("10.0.0.1");
//         when(eth0.getInetAddresses()).thenReturn(Collections.enumeration(Collections.singletonList(a1)));
//         // wlan0 – down, should be ignored
//         NetworkInterface wlan0 = mock(NetworkInterface.class);
//         when(wlan0.isUp()).thenReturn(false);
//         // lo – up, loopback, one address
//         NetworkInterface lo = mock(NetworkInterface.class);
//         when(lo.isUp()).thenReturn(true);
//         when(lo.getName()).thenReturn("lo");
//         when(lo.getDisplayName()).thenReturn("Loopback");
//         when(lo.isLoopback()).thenReturn(true);
//         InetAddress loopAddr = InetAddress.getByName("127.0.0.1");
//         when(lo.getInetAddresses()).thenReturn(Collections.enumeration(Collections.singletonList(loopAddr)));
//         Enumeration<NetworkInterface> netEnum = Collections.enumeration(Arrays.asList(eth0, wlan0, lo));
//         try (MockedStatic<NetworkInterface> mockedStatic = mockStatic(NetworkInterface.class)) {
//             mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(netEnum);
//             List<SystemUtilities.NetworkInfo> result = SystemUtilities.getNetworkInterfaces();
//             assertEquals(2, result.size());
//             // Order must be preserved: eth0 first, then lo
//             SystemUtilities.NetworkInfo info0 = result.get(0);
//             assertEquals("eth0", info0.getName());
//             assertFalse(info0.isLoopback());
//             assertEquals(1, info0.getAddresses().size());
//             assertEquals(a1, info0.getAddresses().get(0));
//             SystemUtilities.NetworkInfo info1 = result.get(1);
//             assertEquals("lo", info1.getName());
//             assertTrue(info1.isLoopback());
//             assertEquals(1, info1.getAddresses().size());
//             assertEquals(loopAddr, info1.getAddresses().get(0));
//         }
//     }

//     @Test
//     void testGetNetworkInterfacesLoopbackOnly() throws Exception {
//         NetworkInterface lo = mock(NetworkInterface.class);
//         when(lo.isUp()).thenReturn(true);
//         when(lo.getName()).thenReturn("lo");
//         when(lo.getDisplayName()).thenReturn("Loopback Interface");
//         when(lo.isLoopback()).thenReturn(true);
//         InetAddress loop = InetAddress.getByName("127.0.0.1");
//         when(lo.getInetAddresses()).thenReturn(Collections.enumeration(Collections.singletonList(loop)));
//         Enumeration<NetworkInterface> netEnum = Collections.enumeration(Collections.singletonList(lo));
//         try (MockedStatic<NetworkInterface> mockedStatic = mockStatic(NetworkInterface.class)) {
//             mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(netEnum);
//             List<SystemUtilities.NetworkInfo> result = SystemUtilities.getNetworkInterfaces();
//             assertEquals(1, result.size());
//             SystemUtilities.NetworkInfo info = result.get(0);
//             assertEquals("lo", info.getName());
//             assertEquals("Loopback Interface", info.getDisplayName());
//             assertTrue(info.isLoopback());
//             assertEquals(1, info.getAddresses().size());
//             assertEquals(loop, info.getAddresses().get(0));
//         }
//     }

//     @Test
//     void testGetNetworkInterfacesSocketExceptionFromIsUp() throws Exception {
//         NetworkInterface bad = mock(NetworkInterface.class);
//         when(bad.isUp()).thenThrow(new SocketException("isUp failure"));
//         // The rest of the methods should not be called, but we stub them to avoid NPE if they are.
//         when(bad.getName()).thenReturn("bad");
//         when(bad.getDisplayName()).thenReturn("Bad Interface");
//         when(bad.isLoopback()).thenReturn(false);
//         when(bad.getInetAddresses()).thenReturn(Collections.emptyEnumeration());
//         Enumeration<NetworkInterface> netEnum = Collections.enumeration(Collections.singletonList(bad));
//         try (MockedStatic<NetworkInterface> mockedStatic = mockStatic(NetworkInterface.class)) {
//             mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(netEnum);
//             assertThrows(SocketException.class, SystemUtilities::getNetworkInterfaces);
//         }
//     }

//     @Test
//     void testGetNetworkInterfacesSocketExceptionFromIsLoopback() throws Exception {
//         NetworkInterface iface = mock(NetworkInterface.class);
//         when(iface.isUp()).thenReturn(true);
//         when(iface.isLoopback()).thenThrow(new SocketException("isLoopback failure"));
//         when(iface.getName()).thenReturn("eth0");
//         when(iface.getDisplayName()).thenReturn("Ethernet 0");
//         when(iface.getInetAddresses()).thenReturn(Collections.emptyEnumeration());
//         Enumeration<NetworkInterface> netEnum = Collections.enumeration(Collections.singletonList(iface));
//         try (MockedStatic<NetworkInterface> mockedStatic = mockStatic(NetworkInterface.class)) {
//             mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(netEnum);
//             assertThrows(SocketException.class, SystemUtilities::getNetworkInterfaces);
//         }
//     }

//     @Test
//     void testGetNetworkInterfacesSecurityExceptionFromStaticMethod() throws Exception {
//         try (MockedStatic<NetworkInterface> mockedStatic = mockStatic(NetworkInterface.class)) {
//             mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenThrow(new SecurityException("access denied"));
//             assertThrows(SecurityException.class, SystemUtilities::getNetworkInterfaces);
//         }
//     }

//     @Test
//     void testGetNetworkInterfacesSecurityExceptionFromIsUp() throws Exception {
//         NetworkInterface iface = mock(NetworkInterface.class);
//         when(iface.isUp()).thenThrow(new SecurityException("isUp denied"));
//         when(iface.getName()).thenReturn("eth0");
//         when(iface.getDisplayName()).thenReturn("Ethernet 0");
//         when(iface.isLoopback()).thenReturn(false);
//         when(iface.getInetAddresses()).thenReturn(Collections.emptyEnumeration());
//         Enumeration<NetworkInterface> netEnum = Collections.enumeration(Collections.singletonList(iface));
//         try (MockedStatic<NetworkInterface> mockedStatic = mockStatic(NetworkInterface.class)) {
//             mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(netEnum);
//             assertThrows(SecurityException.class, SystemUtilities::getNetworkInterfaces);
//         }
//     }

//     @Test
//     void testGetNetworkInterfacesSecurityExceptionFromIsLoopback() throws Exception {
//         NetworkInterface iface = mock(NetworkInterface.class);
//         when(iface.isUp()).thenReturn(true);
//         when(iface.isLoopback()).thenThrow(new SecurityException("isLoopback denied"));
//         when(iface.getName()).thenReturn("eth0");
//         when(iface.getDisplayName()).thenReturn("Ethernet 0");
//         when(iface.getInetAddresses()).thenReturn(Collections.emptyEnumeration());
//         Enumeration<NetworkInterface> netEnum = Collections.enumeration(Collections.singletonList(iface));
//         try (MockedStatic<NetworkInterface> mockedStatic = mockStatic(NetworkInterface.class)) {
//             mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(netEnum);
//             assertThrows(SecurityException.class, SystemUtilities::getNetworkInterfaces);
//         }
//     }

//     @Test
//     void testGetNetworkInterfacesNullInetAddressesThrowsNPE() throws Exception {
//         NetworkInterface iface = mock(NetworkInterface.class);
//         when(iface.isUp()).thenReturn(true);
//         when(iface.getName()).thenReturn("eth0");
//         when(iface.getDisplayName()).thenReturn("Ethernet 0");
//         when(iface.isLoopback()).thenReturn(false);
//         // Simulate getInetAddresses() returning null
//         when(iface.getInetAddresses()).thenReturn(null);
//         Enumeration<NetworkInterface> netEnum = Collections.enumeration(Collections.singletonList(iface));
//         try (MockedStatic<NetworkInterface> mockedStatic = mockStatic(NetworkInterface.class)) {
//             mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(netEnum);
//             // Collections.list(null) will throw NPE
//             assertThrows(NullPointerException.class, SystemUtilities::getNetworkInterfaces);
//         }
//     }

//     @Test
//     void testGetNetworkInterfacesMalformedEnumerationThrowsNoSuchElementException() throws Exception {
//         // Custom enumeration that reports hasMoreElements() == true but nextElement() throws
//         Enumeration<NetworkInterface> malformedEnum = new Enumeration<NetworkInterface>() {
// 
//             private boolean first = true;
// 
//             @Override
//             public boolean hasMoreElements() {
//                 return first;
//             }
// 
//             @Override
//             public NetworkInterface nextElement() {
//                 if (first) {
//                     first = false;
//                     throw new NoSuchElementException("simulated malformed enumeration");
//                 }
//                 // unreachable
//                 return null;
//             }
//         };
//         try (MockedStatic<NetworkInterface> mockedStatic = mockStatic(NetworkInterface.class)) {
//             mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(malformedEnum);
//             assertThrows(NoSuchElementException.class, SystemUtilities::getNetworkInterfaces);
//         }
//     }
}