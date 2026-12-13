package com.cedarsoftware.util;

import java.net.InetAddress;
import java.net.UnknownHostException;

// @ExtendWith(MockitoExtension.class)
class InetAddressUtilities_getHostName_Test {

//     private static Stream<Arguments> provideNormalHostNames() {
//         return Stream.of(Arguments.of("Typical non‑empty hostname", "testhost", "testhost"), Arguments.of("Empty hostname should be propagated", "", ""));
//     }

//     private static Stream<Arguments> provideExceptionsForFallback() {
//         return Stream.of(Arguments.of(UnknownHostException.class, "UnknownHostException should trigger fallback"), Arguments.of(RuntimeException.class, "RuntimeException should also trigger fallback"));
//     }

    /**
     * Returns the host name of the local machine.
     *
     * <p>If {@link #getLocalHost()} returns {@code null}, throws an exception,
     * or the resulting host name is {@code null}, the method returns the
     * fallback value {@code "localhost"} and writes a brief message to
     * {@code System.err}.  An empty string is considered a legitimate host
     * name and is returned unchanged.</p>
     *
     * @return the host name, or {@code "localhost"} on any error condition.
     */
    public static String getHostName() {
        try {
            InetAddress local = getLocalHost();
            if (local == null) {
                System.err.println("InetAddressUtilities.getHostName: getLocalHost() returned null");
                return "localhost";
            }
            String name = local.getHostName();
            if (name == null) {
                System.err.println("InetAddressUtilities.getHostName: InetAddress.getHostName() returned null");
                return "localhost";
            }
            // Empty string is a valid result – propagate it unchanged.
            return name;
        } catch (Exception e) {
            // Any exception (including UnknownHostException) triggers the fallback.
            System.err.println("InetAddressUtilities.getHostName: " + e);
            return "localhost";
        }
    }

    /**
     * Wrapper around {@link InetAddress#getLocalHost()} that can be mocked
     * in unit tests.
     *
     * @return the local {@link InetAddress}
     * @throws UnknownHostException if the local host name could not be resolved
     */
    public static InetAddress getLocalHost() throws UnknownHostException {
        return InetAddress.getLocalHost();
    }

    /**
     * Returns the raw IP address of the local host.
     *
     * @return a byte array containing the IP address, or {@code null} on error.
     */
    public static byte[] getIpAddress() {
        try {
            InetAddress addr = getLocalHost();
            return (addr == null) ? null : addr.getAddress();
        } catch (Exception e) {
            System.err.println("InetAddressUtilities.getIpAddress: " + e);
            return null;
        }
    }

//     @Test
//     void testGetHostNameReturnsLocalHostName() throws UnknownHostException {
//         // Arrange: mock InetAddress returned by InetAddressUtilities.getLocalHost()
//         InetAddress mockInet = mock(InetAddress.class);
//         when(mockInet.getHostName()).thenReturn("my-test-host");
//         try (MockedStatic<InetAddressUtilities> utilitiesMock = mockStatic(InetAddressUtilities.class)) {
//             // Mock the static getLocalHost() method to return our mock InetAddress
//             utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
//             // Act
//             String result = InetAddressUtilities.getHostName();
//             // Assert
//             assertEquals("my-test-host", result);
//         }
//     }

//     @Test
//     void testGetHostNameFallsBackWhenExceptionThrown() throws UnknownHostException {
//         // Arrange: make getLocalHost() throw an exception
//         try (MockedStatic<InetAddressUtilities> utilitiesMock = mockStatic(InetAddressUtilities.class)) {
//             utilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new UnknownHostException("simulated failure"));
//             // Act
//             String result = InetAddressUtilities.getHostName();
//             // Assert: fallback value should be "localhost"
//             assertEquals("localhost", result);
//         }
//     }

    /**
     * Normal behaviour – host name is returned (including empty string)
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideNormalHostNames")
//     void testGetHostName_Normal(String description, String mockedHostName, String expected) throws UnknownHostException {
//         // Arrange
//         InetAddress mockInet = mock(InetAddress.class);
//         when(mockInet.getHostName()).thenReturn(mockedHostName);
//         try (MockedStatic<InetAddressUtilities> utilitiesMock = mockStatic(InetAddressUtilities.class)) {
//             utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
//             // Act
//             String result = InetAddressUtilities.getHostName();
//             // Assert
//             assertEquals(expected, result, description);
//         }
//     }

    /**
     * Exception handling – any exception leads to fallback "localhost"
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideExceptionsForFallback")
//     void testGetHostName_Exception(Class<? extends Exception> exceptionClass, String description) throws Exception {
//         // Capture System.err to verify that an error message is printed
//         PrintStream originalErr = System.err;
//         ByteArrayOutputStream errContent = new ByteArrayOutputStream();
//         System.setErr(new PrintStream(errContent));
//         try (MockedStatic<InetAddressUtilities> utilitiesMock = mockStatic(InetAddressUtilities.class)) {
//             utilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(exceptionClass.getDeclaredConstructor(String.class).newInstance("simulated failure"));
//             // Act
//             String result = InetAddressUtilities.getHostName();
//             // Assert fallback value
//             assertEquals("localhost", result, description);
//             // Verify that something was printed to System.err (exact text not asserted)
//             assertTrue(errContent.size() > 0, "Expected an error message on System.err");
//         } finally {
//             // Restore original System.err
//             System.setErr(originalErr);
//         }
//     }

    /**
     * Null return from getLocalHost() – should be caught and fallback used
     */
//     @Test
//     void testGetHostName_NullLocalHost() throws UnknownHostException {
//         // Capture System.err to ensure the error path is exercised
//         PrintStream originalErr = System.err;
//         ByteArrayOutputStream errContent = new ByteArrayOutputStream();
//         System.setErr(new PrintStream(errContent));
//         try (MockedStatic<InetAddressUtilities> utilitiesMock = mockStatic(InetAddressUtilities.class)) {
//             // Simulate getLocalHost() returning null
//             utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(null);
//             // Act
//             String result = InetAddressUtilities.getHostName();
//             // Assert fallback value
//             assertEquals("localhost", result, "Null InetAddress should result in fallback");
//             assertTrue(errContent.size() > 0, "Expected an error message on System.err for null host");
//         } finally {
//             System.setErr(originalErr);
//         }
//     }
}