package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_getNetworkInterfaces_Test {

    /**
     * Parameterized source that builds two different orderings of interfaces.
     */
    private static Stream<Arguments> multipleInterfaceOrders() throws Exception {
        // First ordering: eth0 then lo
        NetworkInterface eth0 = mock(NetworkInterface.class);
        when(eth0.isUp()).thenReturn(true);
        when(eth0.getName()).thenReturn("eth0");
        when(eth0.getDisplayName()).thenReturn("Ethernet 0");
        when(eth0.isLoopback()).thenReturn(false);
        when(eth0.getInetAddresses()).thenReturn(Collections.enumeration(Collections.singletonList(InetAddress.getByName("10.0.0.1"))));
        NetworkInterface lo = mock(NetworkInterface.class);
        when(lo.isUp()).thenReturn(true);
        when(lo.getName()).thenReturn("lo");
        when(lo.getDisplayName()).thenReturn("Loopback");
        when(lo.isLoopback()).thenReturn(true);
        when(lo.getInetAddresses()).thenReturn(Collections.enumeration(Collections.singletonList(InetAddress.getLoopbackAddress())));
        // Second ordering: lo then eth0
        NetworkInterface eth0Copy = mock(NetworkInterface.class);
        when(eth0Copy.isUp()).thenReturn(true);
        when(eth0Copy.getName()).thenReturn("eth0");
        when(eth0Copy.getDisplayName()).thenReturn("Ethernet 0");
        when(eth0Copy.isLoopback()).thenReturn(false);
        when(eth0Copy.getInetAddresses()).thenReturn(Collections.enumeration(Collections.singletonList(InetAddress.getByName("10.0.0.1"))));
        NetworkInterface loCopy = mock(NetworkInterface.class);
        when(loCopy.isUp()).thenReturn(true);
        when(loCopy.getName()).thenReturn("lo");
        when(loCopy.getDisplayName()).thenReturn("Loopback");
        when(loCopy.isLoopback()).thenReturn(true);
        when(loCopy.getInetAddresses()).thenReturn(Collections.enumeration(Collections.singletonList(InetAddress.getLoopbackAddress())));
        return Stream.of(Arguments.of(Collections.enumeration(Arrays.asList(eth0, lo)), List.of("eth0", "lo")), Arguments.of(Collections.enumeration(Arrays.asList(loCopy, eth0Copy)), List.of("lo", "eth0")));
    }

    /**
     * Verify that only interfaces that are {@code up} are returned and that the
     * {@link SystemUtilities.NetworkInfo} objects contain the expected data.
     */
    @Test
    void testGetNetworkInterfacesFiltersAndMapsCorrectly() throws SocketException {
        // ----- Arrange ---------------------------------------------------------
        // Mock a "up" interface with a single address.
        NetworkInterface upInterface = mock(NetworkInterface.class);
        when(upInterface.isUp()).thenReturn(true);
        when(upInterface.getName()).thenReturn("eth0");
        when(upInterface.getDisplayName()).thenReturn("Ethernet 0");
        when(upInterface.isLoopback()).thenReturn(false);
        // any address works
        InetAddress address = InetAddress.getLoopbackAddress();
        Enumeration<InetAddress> addressEnum = Collections.enumeration(Collections.singletonList(address));
        when(upInterface.getInetAddresses()).thenReturn(addressEnum);
        // Mock a "down" interface – it must be ignored by the method.
        NetworkInterface downInterface = mock(NetworkInterface.class);
        when(downInterface.isUp()).thenReturn(false);
        // The remaining methods are irrelevant because the interface is filtered out.
        // Create an enumeration that contains both mocks.
        List<NetworkInterface> interfaceList = Arrays.asList(upInterface, downInterface);
        Enumeration<NetworkInterface> networkEnum = Collections.enumeration(interfaceList);
        // Mock the static call NetworkInterface.getNetworkInterfaces()
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(networkEnum);
            // ----- Act -----------------------------------------------------------
            List<SystemUtilities.NetworkInfo> result = SystemUtilities.getNetworkInterfaces();
            // ----- Assert --------------------------------------------------------
            assertNotNull(result, "Result list must not be null");
            assertEquals(1, result.size(), "Only the interface that is up should be returned");
            SystemUtilities.NetworkInfo info = result.get(0);
            assertEquals("eth0", info.getName());
            assertEquals("Ethernet 0", info.getDisplayName());
            assertEquals(Collections.singletonList(address), info.getAddresses(), "Addresses should match the mocked enumeration");
            assertFalse(info.isLoopback(), "Loopback flag must reflect the mocked value");
        }
    }

    /**
     * When {@link NetworkInterface#getNetworkInterfaces()} throws a {@link SocketException},
     * the same exception should propagate from {@code getNetworkInterfaces()}.
     */
    @Test
    void testGetNetworkInterfacesPropagatesSocketException() throws SocketException {
        // ----- Arrange ---------------------------------------------------------
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenThrow(new SocketException("simulated failure"));
            // ----- Act & Assert --------------------------------------------------
            SocketException thrown = assertThrows(SocketException.class, SystemUtilities::getNetworkInterfaces, "SocketException should be propagated");
            assertEquals("simulated failure", thrown.getMessage());
        }
    }

    /**
     * When the system reports no network interfaces, an empty list should be returned.
     */
    @Test
    void testGetNetworkInterfacesEmptyResult() throws SocketException {
        // ----- Arrange ---------------------------------------------------------
        Enumeration<NetworkInterface> emptyEnum = Collections.emptyEnumeration();
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(emptyEnum);
            // ----- Act -----------------------------------------------------------
            List<SystemUtilities.NetworkInfo> result = SystemUtilities.getNetworkInterfaces();
            // ----- Assert --------------------------------------------------------
            assertNotNull(result, "Result list must not be null even when no interfaces exist");
            assertTrue(result.isEmpty(), "Result list should be empty when there are no interfaces");
        }
    }

    /**
     * When {@link NetworkInterface#getNetworkInterfaces()} returns {@code null},
     * the method should throw a {@link NullPointerException}.
     */
    @Test
    void testGetNetworkInterfacesNullEnumerationThrowsNPE() {
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(null);
            assertThrows(NullPointerException.class, SystemUtilities::getNetworkInterfaces, "Method should NPE when the underlying static call returns null");
        }
    }

    /**
     * Interface is up but has no IP addresses – the returned {@link NetworkInfo}
     * must contain an empty address list.
     */
    @Test
    void testUpInterfaceWithNoAddresses() throws SocketException {
        NetworkInterface upNoAddr = mock(NetworkInterface.class);
        when(upNoAddr.isUp()).thenReturn(true);
        when(upNoAddr.getName()).thenReturn("eth0");
        when(upNoAddr.getDisplayName()).thenReturn("Ethernet 0");
        when(upNoAddr.isLoopback()).thenReturn(false);
        when(upNoAddr.getInetAddresses()).thenReturn(Collections.emptyEnumeration());
        Enumeration<NetworkInterface> enumMock = Collections.enumeration(Collections.singletonList(upNoAddr));
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(enumMock);
            List<SystemUtilities.NetworkInfo> result = SystemUtilities.getNetworkInterfaces();
            assertEquals(1, result.size());
            SystemUtilities.NetworkInfo info = result.get(0);
            assertEquals("eth0", info.getName());
            assertEquals("Ethernet 0", info.getDisplayName());
            assertTrue(info.getAddresses().isEmpty(), "Address list must be empty");
            assertFalse(info.isLoopback());
        }
    }

    /**
     * Loopback interface that is up should be included with {@code loopback=true}.
     */
    @Test
    void testLoopbackInterfaceUp() throws SocketException {
        NetworkInterface lo = mock(NetworkInterface.class);
        when(lo.isUp()).thenReturn(true);
        when(lo.getName()).thenReturn("lo");
        when(lo.getDisplayName()).thenReturn("Loopback");
        when(lo.isLoopback()).thenReturn(true);
        InetAddress loopAddr = InetAddress.getLoopbackAddress();
        when(lo.getInetAddresses()).thenReturn(Collections.enumeration(Collections.singletonList(loopAddr)));
        Enumeration<NetworkInterface> enumMock = Collections.enumeration(Collections.singletonList(lo));
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(enumMock);
            List<SystemUtilities.NetworkInfo> result = SystemUtilities.getNetworkInterfaces();
            assertEquals(1, result.size());
            SystemUtilities.NetworkInfo info = result.get(0);
            assertEquals("lo", info.getName());
            assertEquals("Loopback", info.getDisplayName());
            assertEquals(Collections.singletonList(loopAddr), info.getAddresses());
            assertTrue(info.isLoopback(), "Loopback flag must be true");
        }
    }

    /**
     * Interface with a {@code null} display name – the {@link NetworkInfo}
     * should preserve the {@code null} value.
     */
    @Test
    void testInterfaceWithNullDisplayName() throws Exception {
        NetworkInterface iface = mock(NetworkInterface.class);
        when(iface.isUp()).thenReturn(true);
        when(iface.getName()).thenReturn("eth0");
        when(iface.getDisplayName()).thenReturn(null);
        when(iface.isLoopback()).thenReturn(false);
        InetAddress addr = InetAddress.getByName("192.168.1.10");
        when(iface.getInetAddresses()).thenReturn(Collections.enumeration(Collections.singletonList(addr)));
        Enumeration<NetworkInterface> enumMock = Collections.enumeration(Collections.singletonList(iface));
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(enumMock);
            List<SystemUtilities.NetworkInfo> result = SystemUtilities.getNetworkInterfaces();
            assertEquals(1, result.size());
            SystemUtilities.NetworkInfo info = result.get(0);
            assertEquals("eth0", info.getName());
            assertNull(info.getDisplayName(), "Display name should be null");
            assertEquals(Collections.singletonList(addr), info.getAddresses());
            assertFalse(info.isLoopback());
        }
    }

    /**
     * Verify that the order of the underlying {@link Enumeration} is preserved
     * in the returned {@link List}.
     */
    @Test
    void testPreserveEnumerationOrder() throws Exception {
        // eth1 first, then eth0
        NetworkInterface eth1 = mock(NetworkInterface.class);
        when(eth1.isUp()).thenReturn(true);
        when(eth1.getName()).thenReturn("eth1");
        when(eth1.getDisplayName()).thenReturn("Ethernet 1");
        when(eth1.isLoopback()).thenReturn(false);
        InetAddress addr1 = InetAddress.getByName("10.0.0.2");
        when(eth1.getInetAddresses()).thenReturn(Collections.enumeration(Collections.singletonList(addr1)));
        NetworkInterface eth0 = mock(NetworkInterface.class);
        when(eth0.isUp()).thenReturn(true);
        when(eth0.getName()).thenReturn("eth0");
        when(eth0.getDisplayName()).thenReturn("Ethernet 0");
        when(eth0.isLoopback()).thenReturn(false);
        InetAddress addr0 = InetAddress.getByName("10.0.0.1");
        when(eth0.getInetAddresses()).thenReturn(Collections.enumeration(Collections.singletonList(addr0)));
        Enumeration<NetworkInterface> enumMock = Collections.enumeration(Arrays.asList(eth1, eth0));
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(enumMock);
            List<SystemUtilities.NetworkInfo> result = SystemUtilities.getNetworkInterfaces();
            assertEquals(2, result.size());
            SystemUtilities.NetworkInfo first = result.get(0);
            SystemUtilities.NetworkInfo second = result.get(1);
            assertEquals("eth1", first.getName());
            assertEquals(Collections.singletonList(addr1), first.getAddresses());
            assertEquals("eth0", second.getName());
            assertEquals(Collections.singletonList(addr0), second.getAddresses());
        }
    }

    /**
     * Multiple interfaces where one is up and the other is down – only the up
     * interface should be returned.
     */
    @Test
    void testMixedUpAndDownInterfaces() throws SocketException {
        NetworkInterface up = mock(NetworkInterface.class);
        when(up.isUp()).thenReturn(true);
        when(up.getName()).thenReturn("eth0");
        when(up.getDisplayName()).thenReturn("Ethernet 0");
        when(up.isLoopback()).thenReturn(false);
        when(up.getInetAddresses()).thenReturn(Collections.emptyEnumeration());
        NetworkInterface down = mock(NetworkInterface.class);
        when(down.isUp()).thenReturn(false);
        // other methods are irrelevant for a down interface
        Enumeration<NetworkInterface> enumMock = Collections.enumeration(Arrays.asList(up, down));
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(enumMock);
            List<SystemUtilities.NetworkInfo> result = SystemUtilities.getNetworkInterfaces();
            assertEquals(1, result.size());
            assertEquals("eth0", result.get(0).getName());
        }
    }

    /**
     * Propagation of {@link SocketException} thrown from {@code NetworkInterface.isUp()}.
     */
    @Test
    void testIsUpThrowsSocketExceptionPropagates() throws SocketException {
        NetworkInterface bad = mock(NetworkInterface.class);
        when(bad.isUp()).thenThrow(new SocketException("isUp failure"));
        Enumeration<NetworkInterface> enumMock = Collections.enumeration(Collections.singletonList(bad));
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(enumMock);
            SocketException thrown = assertThrows(SocketException.class, SystemUtilities::getNetworkInterfaces);
            assertEquals("isUp failure", thrown.getMessage());
        }
    }

    /**
     * Propagation of {@link SocketException} thrown from {@code NetworkInterface.isLoopback()}.
     */
    @Test
    void testIsLoopbackThrowsSocketExceptionPropagates() throws SocketException {
        NetworkInterface iface = mock(NetworkInterface.class);
        when(iface.isUp()).thenReturn(true);
        when(iface.getName()).thenReturn("eth0");
        when(iface.getDisplayName()).thenReturn("Ethernet 0");
        when(iface.getInetAddresses()).thenReturn(Collections.emptyEnumeration());
        when(iface.isLoopback()).thenThrow(new SocketException("isLoopback failure"));
        Enumeration<NetworkInterface> enumMock = Collections.enumeration(Collections.singletonList(iface));
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(enumMock);
            SocketException thrown = assertThrows(SocketException.class, SystemUtilities::getNetworkInterfaces);
            assertEquals("isLoopback failure", thrown.getMessage());
        }
    }

    /**
     * Propagation of {@link SecurityException} thrown from the static call.
     */
    @Test
    void testSecurityExceptionPropagates() {
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenThrow(new SecurityException("access denied"));
            SecurityException thrown = assertThrows(SecurityException.class, SystemUtilities::getNetworkInterfaces);
            assertEquals("access denied", thrown.getMessage());
        }
    }

    /**
     * Propagation of {@link NoSuchElementException} thrown from
     * {@code Enumeration.nextElement()} when the enumeration lies.
     */
    @Test
    void testEnumerationNextElementThrowsNoSuchElementException() throws SocketException {
        // Build a custom Enumeration that pretends to have an element but throws.
        Enumeration<NetworkInterface> badEnum = new Enumeration<NetworkInterface>() {

            @Override
            public boolean hasMoreElements() {
                return true;
            }

            @Override
            public NetworkInterface nextElement() {
                throw new NoSuchElementException("bogus");
            }
        };
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(badEnum);
            assertThrows(NoSuchElementException.class, SystemUtilities::getNetworkInterfaces);
        }
    }

    /**
     * Propagation of {@link NullPointerException} when {@code getInetAddresses()}
     * returns {@code null}.
     */
    @Test
    void testGetInetAddressesReturnsNullThrowsNPE() throws SocketException {
        NetworkInterface iface = mock(NetworkInterface.class);
        when(iface.isUp()).thenReturn(true);
        when(iface.getName()).thenReturn("eth0");
        when(iface.getDisplayName()).thenReturn("Ethernet 0");
        when(iface.isLoopback()).thenReturn(false);
        // <-- trigger NPE inside Collections.list
        when(iface.getInetAddresses()).thenReturn(null);
        Enumeration<NetworkInterface> enumMock = Collections.enumeration(Collections.singletonList(iface));
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(enumMock);
            assertThrows(NullPointerException.class, SystemUtilities::getNetworkInterfaces);
        }
    }

    @ParameterizedTest
    @MethodSource("multipleInterfaceOrders")
    void testMultipleInterfacesPreserveOrder(Enumeration<NetworkInterface> enumMock, List<String> expectedNames) throws SocketException {
        try (MockedStatic<NetworkInterface> mockedStatic = Mockito.mockStatic(NetworkInterface.class)) {
            mockedStatic.when(NetworkInterface::getNetworkInterfaces).thenReturn(enumMock);
            List<SystemUtilities.NetworkInfo> result = SystemUtilities.getNetworkInterfaces();
            assertEquals(expectedNames.size(), result.size());
            for (int i = 0; i < expectedNames.size(); i++) {
                assertEquals(expectedNames.get(i), result.get(i).getName(), "Order mismatch at position " + i);
            }
        }
    }
}