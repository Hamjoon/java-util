package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.Callable;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ExceptionUtilities_safelyIgnoreException_Test {

    @Mock
    private Callable<String> mockCallable;

    @Mock
    private Callable<String> // used for string‑based scenarios
    mockStringCallable;

    @Mock
    private Callable<Integer> // used for integer‑based scenarios
    mockIntegerCallable;

    private static Stream<Arguments> successfulExecutionProvider() throws Exception {
        // Callable returning integer 42
        Callable<Integer> int42 = mock(Callable.class);
        when(int42.call()).thenReturn(42);
        // Callable returning null (String)
        Callable<String> returnsNull = mock(Callable.class);
        when(returnsNull.call()).thenReturn(null);
        return Stream.of(Arguments.of("Callable returns integer 42 – default value should be ignored", int42, 0, 42), Arguments.of("Callable returns null – method must return null, not the default", returnsNull, "fallback", null));
    }

    private static Stream<Arguments> checkedExceptionProvider() throws Exception {
        Callable<Integer> throwsChecked = mock(Callable.class);
        when(throwsChecked.call()).thenThrow(new Exception("checked"));
        return Stream.of(Arguments.of("Checked Exception → default value 99 should be returned", throwsChecked, 99, 99));
    }

    private static Stream<Arguments> runtimeExceptionProvider() throws Exception {
        Callable<Integer> throwsRuntime = mock(Callable.class);
        when(throwsRuntime.call()).thenThrow(new IllegalStateException("illegal state"));
        return Stream.of(Arguments.of("RuntimeException → default value -1 should be returned", throwsRuntime, -1, -1));
    }

    private static Stream<Arguments> errorProvider() throws Exception {
        Callable<String> throwsError = mock(Callable.class);
        when(throwsError.call()).thenThrow(new AssertionError("assertion error"));
        return Stream.of(Arguments.of("Error (AssertionError) → default value \"fallback\" should be returned", throwsError, "fallback", "fallback"));
    }

    @Test
    void safelyIgnoreException_returnsCallableResult_whenNoException() throws Exception {
        // given
        String expected = "success";
        when(mockCallable.call()).thenReturn(expected);
        String defaultValue = "fallback";
        // when
        String actual = ExceptionUtilities.safelyIgnoreException(mockCallable, defaultValue);
        // then
        assertEquals(expected, actual, "The method should return the Callable's result when no exception is thrown");
        verify(mockCallable, times(1)).call();
    }

    @Test
    void safelyIgnoreException_returnsDefault_whenCallableThrowsRuntimeException() throws Exception {
        // given
        when(mockCallable.call()).thenThrow(new RuntimeException("boom"));
        String defaultValue = "fallback";
        // when
        String actual = ExceptionUtilities.safelyIgnoreException(mockCallable, defaultValue);
        // then
        assertEquals(defaultValue, actual, "The method should return the default value when a RuntimeException is thrown");
        verify(mockCallable, times(1)).call();
    }

    @Test
    void safelyIgnoreException_returnsDefault_whenCallableThrowsCheckedException() throws Exception {
        // given
        when(mockCallable.call()).thenThrow(new Exception("checked"));
        String defaultValue = "fallback";
        // when
        String actual = ExceptionUtilities.safelyIgnoreException(mockCallable, defaultValue);
        // then
        assertEquals(defaultValue, actual, "The method should return the default value when a checked Exception is thrown");
        verify(mockCallable, times(1)).call();
    }

    @Test
    void safelyIgnoreException_returnsDefault_whenCallableThrowsError() throws Exception {
        // given
        when(mockCallable.call()).thenThrow(new OutOfMemoryError("oom"));
        String defaultValue = "fallback";
        // when
        String actual = ExceptionUtilities.safelyIgnoreException(mockCallable, defaultValue);
        // then
        assertEquals(defaultValue, actual, "The method should return the default value when an Error is thrown");
        verify(mockCallable, times(1)).call();
    }

    @Test
    void safelyIgnoreException_throwsNullPointerException_whenCallableIsNull() {
        // given
        Callable<String> nullCallable = null;
        String defaultValue = "fallback";
        // when / then
        assertThrows(NullPointerException.class, () -> ExceptionUtilities.safelyIgnoreException(nullCallable, defaultValue), "Passing a null Callable should result in a NullPointerException");
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("successfulExecutionProvider")
//     void safelyIgnoreException_returnsCallableResult_whenSuccessful(String description, Callable<?> callable, Object defaultValue, Object expected) throws Exception {
//         // when
//         Object actual = ExceptionUtilities.safelyIgnoreException(callable, defaultValue);
//         // then
//         assertEquals(expected, actual, description);
//         verify(callable, times(1)).call();
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("checkedExceptionProvider")
//     void safelyIgnoreException_returnsDefault_whenCheckedExceptionThrown(String description, Callable<?> callable, Object defaultValue, Object expected) throws Exception {
//         // when
//         Object actual = ExceptionUtilities.safelyIgnoreException(callable, defaultValue);
//         // then
//         assertEquals(expected, actual, description);
//         verify(callable, times(1)).call();
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("runtimeExceptionProvider")
//     void safelyIgnoreException_returnsDefault_whenRuntimeExceptionThrown(String description, Callable<?> callable, Object defaultValue, Object expected) throws Exception {
//         // when
//         Object actual = ExceptionUtilities.safelyIgnoreException(callable, defaultValue);
//         // then
//         assertEquals(expected, actual, description);
//         verify(callable, times(1)).call();
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("errorProvider")
//     void safelyIgnoreException_returnsDefault_whenErrorThrown(String description, Callable<?> callable, Object defaultValue, Object expected) throws Exception {
//         // when
//         Object actual = ExceptionUtilities.safelyIgnoreException(callable, defaultValue);
//         // then
//         assertEquals(expected, actual, description);
//         verify(callable, times(1)).call();
//     }

    @Test
    void safelyIgnoreException_throwsIllegalArgumentException_whenCallableIsNull() {
        // given
        Callable<String> nullCallable = null;
        String defaultValue = "fallback";
        // when / then
        assertThrows(IllegalArgumentException.class, () -> ExceptionUtilities.safelyIgnoreException(nullCallable, defaultValue), "A null Callable should cause IllegalArgumentException per method contract");
    }

    @Test
    void safelyIgnoreException_returnsNullDefault_whenExceptionAndDefaultIsNull() throws Exception {
        // given
        Callable<Integer> throwsChecked = mock(Callable.class);
        when(throwsChecked.call()).thenThrow(new Exception("checked"));
        Integer defaultValue = null;
        // when
        Integer actual = ExceptionUtilities.safelyIgnoreException(throwsChecked, defaultValue);
        // then
        assertNull(actual, "When the Callable throws and default is null, the method must return null");
        verify(throwsChecked, times(1)).call();
    }

//     @Test
//     void safelyIgnoreException_returnsStringDefault_whenCallableThrowsRuntimeException() throws Exception {
//         // given
//         Callable<Integer> throwsRuntime = mock(Callable.class);
//         when(throwsRuntime.call()).thenThrow(new IllegalStateException("boom"));
//         String defaultValue = "stringDefault";
//         // when
//         String actual = ExceptionUtilities.safelyIgnoreException(throwsRuntime, defaultValue);
//         // then
//         assertEquals(defaultValue, actual, "The method should return the supplied string default when an exception occurs");
//         verify(throwsRuntime, times(1)).call();
//     }

    @Test
    void safelyIgnoreException_returnsCallableResult_whenNoException_original() throws Exception {
        // given
        String expected = "success";
        when(mockStringCallable.call()).thenReturn(expected);
        String defaultValue = "fallback";
        // when
        String actual = ExceptionUtilities.safelyIgnoreException(mockStringCallable, defaultValue);
        // then
        assertEquals(expected, actual, "The method should return the Callable's result when no exception is thrown");
        verify(mockStringCallable, times(1)).call();
    }

    @Test
    void safelyIgnoreException_returnsDefault_whenCallableThrowsRuntimeException_original() throws Exception {
        // given
        when(mockStringCallable.call()).thenThrow(new RuntimeException("boom"));
        String defaultValue = "fallback";
        // when
        String actual = ExceptionUtilities.safelyIgnoreException(mockStringCallable, defaultValue);
        // then
        assertEquals(defaultValue, actual, "The method should return the default value when a RuntimeException is thrown");
        verify(mockStringCallable, times(1)).call();
    }

    @Test
    void safelyIgnoreException_returnsDefault_whenCallableThrowsCheckedException_original() throws Exception {
        // given
        when(mockStringCallable.call()).thenThrow(new Exception("checked"));
        String defaultValue = "fallback";
        // when
        String actual = ExceptionUtilities.safelyIgnoreException(mockStringCallable, defaultValue);
        // then
        assertEquals(defaultValue, actual, "The method should return the default value when a checked Exception is thrown");
        verify(mockStringCallable, times(1)).call();
    }

    @Test
    void safelyIgnoreException_returnsDefault_whenCallableThrowsError_original() throws Exception {
        // given
        when(mockStringCallable.call()).thenThrow(new OutOfMemoryError("oom"));
        String defaultValue = "fallback";
        // when
        String actual = ExceptionUtilities.safelyIgnoreException(mockStringCallable, defaultValue);
        // then
        assertEquals(defaultValue, actual, "The method should return the default value when an Error is thrown");
        verify(mockStringCallable, times(1)).call();
    }
}