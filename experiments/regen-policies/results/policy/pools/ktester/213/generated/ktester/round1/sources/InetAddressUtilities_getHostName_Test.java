package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.InetAddress;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InetAddressUtilities_getHostName_Test {

    private static Stream<Arguments> provideNormalHostNames() {
        return Stream.of(Arguments.of("Typical non‑empty hostname", "testhost", "testhost"), Arguments.of("Empty hostname should be propagated", "", ""));
    }

    private static Stream<Arguments> provideExceptionsForFallback() {
        return Stream.of(Arguments.of(UnknownHostException.class, "UnknownHostException should trigger fallback"), Arguments.of(RuntimeException.class, "RuntimeException should also trigger fallback"));
    }

    @Test
    void testGetHostNameReturnsLocalHostName() throws UnknownHostException {
        // Arrange: mock InetAddress returned by InetAddressUtilities.getLocalHost()
        InetAddress mockInet = mock(InetAddress.class);
        when(mockInet.getHostName()).thenReturn("my-test-host");
        try (MockedStatic<InetAddressUtilities> utilitiesMock = mockStatic(InetAddressUtilities.class)) {
            // Mock the static getLocalHost() method to return our mock InetAddress
            utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
            // Act
            String result = InetAddressUtilities.getHostName();
            // Assert
            assertEquals("my-test-host", result);
        }
    }

    @Test
    void testGetHostNameFallsBackWhenExceptionThrown() throws UnknownHostException {
        // Arrange: make getLocalHost() throw an exception
        try (MockedStatic<InetAddressUtilities> utilitiesMock = mockStatic(InetAddressUtilities.class)) {
            utilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new UnknownHostException("simulated failure"));
            // Act
            String result = InetAddressUtilities.getHostName();
            // Assert: fallback value should be "localhost"
            assertEquals("localhost", result);
        }
    }

    /**
     * Normal behaviour – host name is returned (including empty string) **
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalHostNames")
    void testGetHostName_Normal(String description, String mockedHostName, String expected) throws UnknownHostException {
        // Arrange
        InetAddress mockInet = mock(InetAddress.class);
        when(mockInet.getHostName()).thenReturn(mockedHostName);
        try (MockedStatic<InetAddressUtilities> utilitiesMock = mockStatic(InetAddressUtilities.class)) {
            utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
            // Act
            String result = InetAddressUtilities.getHostName();
            // Assert
            assertEquals(expected, result, description);
        }
    }

    /**
     * Exception handling – any exception leads to fallback "localhost" **
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideExceptionsForFallback")
    void testGetHostName_Exception(Class<? extends Exception> exceptionClass, String description) throws Exception {
        // Capture System.err to verify that an error message is printed
        PrintStream originalErr = System.err;
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));
        try (MockedStatic<InetAddressUtilities> utilitiesMock = mockStatic(InetAddressUtilities.class)) {
            utilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(exceptionClass.getDeclaredConstructor(String.class).newInstance("simulated failure"));
            // Act
            String result = InetAddressUtilities.getHostName();
            // Assert fallback value
            assertEquals("localhost", result, description);
            // Verify that something was printed to System.err (exact text not asserted)
            assertTrue(errContent.size() > 0, "Expected an error message on System.err");
        } finally {
            // Restore original System.err
            System.setErr(originalErr);
        }
    }

    /**
     * Null return from getLocalHost() – should be caught and fallback used **
     */
    @Test
    void testGetHostName_NullLocalHost() throws UnknownHostException {
        // Capture System.err to ensure the error path is exercised
        PrintStream originalErr = System.err;
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));
        try (MockedStatic<InetAddressUtilities> utilitiesMock = mockStatic(InetAddressUtilities.class)) {
            // Simulate getLocalHost() returning null
            utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(null);
            // Act
            String result = InetAddressUtilities.getHostName();
            // Assert fallback value
            assertEquals("localhost", result, "Null InetAddress should result in fallback");
            assertTrue(errContent.size() > 0, "Expected an error message on System.err for null host");
        } finally {
            System.setErr(originalErr);
        }
    }
}
