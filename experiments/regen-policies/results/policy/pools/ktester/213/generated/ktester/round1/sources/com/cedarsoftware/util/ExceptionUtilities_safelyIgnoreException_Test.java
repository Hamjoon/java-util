package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.Callable;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ExceptionUtilities_safelyIgnoreException_Test {

    private static Stream<Arguments> successfulCases() {
        return Stream.of(// Callable returns 42, default is 0 → expect 42
        Arguments.of((Callable<Integer>) () -> 42, 0, 42), // Callable returns "hello", default is "default" → expect "hello"
        Arguments.of((Callable<String>) () -> "hello", "default", "hello"), // Callable returns null, default is "fallback" → expect null
        Arguments.of((Callable<Object>) () -> null, "fallback", null));
    }

    private static Stream<Arguments> checkedExceptionCases() {
        return Stream.of(Arguments.of((Callable<Integer>) () -> {
            throw new IOException("IO failure");
        }, 0, 0));
    }

    private static Stream<Arguments> uncheckedExceptionCases() {
        return Stream.of(Arguments.of((Callable<String>) () -> {
            throw new IllegalArgumentException("bad argument");
        }, "fallback", "fallback"));
    }

    private static Stream<Arguments> errorCases() {
        return Stream.of(Arguments.of((Callable<Object>) () -> {
            throw new AssertionError("assertion failed");
        }, "errorHandled", "errorHandled"));
    }

    private static Stream<Arguments> nullCallableCases() {
        return Stream.of(// default is a non‑null string
        Arguments.of(null, "nullCallableDefault", "nullCallableDefault"), // both callable and default are null
        Arguments.of(null, null, null));
    }

    @Test
    void safelyIgnoreException_returnsCallableResultWhenNoException() throws Exception {
        // given
        @SuppressWarnings("unchecked")
        Callable<String> callable = mock(Callable.class);
        when(callable.call()).thenReturn("actual");
        String defaultValue = "default";
        // when
        String result = ExceptionUtilities.safelyIgnoreException(callable, defaultValue);
        // then
        assertEquals("actual", result, "The method should return the Callable's result when no exception is thrown");
        verify(callable, times(1)).call();
    }

    @Test
    void safelyIgnoreException_returnsDefaultWhenCallableThrowsCheckedException() throws Exception {
        // given
        @SuppressWarnings("unchecked")
        Callable<Integer> callable = mock(Callable.class);
        when(callable.call()).thenThrow(new Exception("checked exception"));
        Integer defaultValue = 42;
        // when
        Integer result = ExceptionUtilities.safelyIgnoreException(callable, defaultValue);
        // then
        assertEquals(defaultValue, result, "The method should return the default value when the Callable throws");
        verify(callable, times(1)).call();
    }

    @Test
    void safelyIgnoreException_returnsDefaultWhenCallableThrowsError() throws Exception {
        // given
        @SuppressWarnings("unchecked")
        Callable<String> callable = mock(Callable.class);
        when(callable.call()).thenThrow(new OutOfMemoryError("oom"));
        String defaultValue = "fallback";
        // when
        String result = ExceptionUtilities.safelyIgnoreException(callable, defaultValue);
        // then
        assertEquals(defaultValue, result, "The method should also swallow Errors and return the default");
        verify(callable, times(1)).call();
    }

    @Test
    void safelyIgnoreException_returnsNullDefaultWhenCallableThrowsAndDefaultIsNull() throws Exception {
        // given
        @SuppressWarnings("unchecked")
        Callable<Object> callable = mock(Callable.class);
        when(callable.call()).thenThrow(new RuntimeException("runtime"));
        Object defaultValue = null;
        // when
        Object result = ExceptionUtilities.safelyIgnoreException(callable, defaultValue);
        // then
        assertNull(result, "When the default value is null, the method should return null after swallowing the exception");
        verify(callable, times(1)).call();
    }

    /**
     * Successful callable executions – the callable's result should be returned,
     * even when it is {@code null} or when the default value is different.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulCases")
    void safelyIgnoreException_successfulCallable(Callable<?> callable, Object defaultValue, Object expected) {
        @SuppressWarnings("unchecked")
        Object result = ExceptionUtilities.safelyIgnoreException((Callable) callable, defaultValue);
        assertEquals(expected, result, "Expected the callable's result to be returned");
    }

    /**
     * Callable throws a checked exception (e.g., {@link IOException}).
     * The method must swallow it and return the supplied default.
     */
    @ParameterizedTest(name = "[{index}] Checked exception")
    @MethodSource("checkedExceptionCases")
    void safelyIgnoreException_checkedException(Callable<?> callable, Object defaultValue, Object expected) {
        @SuppressWarnings("unchecked")
        Object result = ExceptionUtilities.safelyIgnoreException((Callable) callable, defaultValue);
        assertEquals(expected, result, "When a checked exception is thrown, the default value should be returned");
    }

    /**
     * Callable throws an unchecked exception (e.g., {@link IllegalArgumentException}).
     * The method must swallow it and return the default.
     */
    @ParameterizedTest(name = "[{index}] Unchecked exception")
    @MethodSource("uncheckedExceptionCases")
    void safelyIgnoreException_uncheckedException(Callable<?> callable, Object defaultValue, Object expected) {
        @SuppressWarnings("unchecked")
        Object result = ExceptionUtilities.safelyIgnoreException((Callable) callable, defaultValue);
        assertEquals(expected, result, "When an unchecked exception is thrown, the default value should be returned");
    }

    /**
     * Callable throws an {@link Error} (sub‑class of {@link Throwable}).
     * The method must still catch it and return the default.
     */
    @ParameterizedTest(name = "[{index}] Error thrown")
    @MethodSource("errorCases")
    void safelyIgnoreException_errorThrown(Callable<?> callable, Object defaultValue, Object expected) {
        @SuppressWarnings("unchecked")
        Object result = ExceptionUtilities.safelyIgnoreException((Callable) callable, defaultValue);
        assertEquals(expected, result, "When an Error is thrown, the default value should be returned");
    }

    /**
     * Callable reference is {@code null}. The attempt to invoke {@code call()}
     * throws a {@link NullPointerException}, which is caught and the default is returned.
     */
    @ParameterizedTest(name = "[{index}] Null callable")
    @MethodSource("nullCallableCases")
    void safelyIgnoreException_nullCallable(Callable<?> callable, Object defaultValue, Object expected) {
        @SuppressWarnings("unchecked")
        Object result = ExceptionUtilities.safelyIgnoreException((Callable) callable, defaultValue);
        assertEquals(expected, result, "When callable is null, the method should return the default value");
    }

    /**
     * Callable throws a {@link RuntimeException} while the supplied default is {@code null}.
     * The method must return {@code null}.
     */
    @Test
    void safelyIgnoreException_defaultNullWhenCallableThrows() {
        Callable<Double> callable = () -> {
            throw new RuntimeException("runtime");
        };
        Double result = ExceptionUtilities.safelyIgnoreException(callable, null);
        assertNull(result, "With a null default and a throwing callable, the result should be null");
    }

    /**
     * The default value is a mutable object (e.g., a {@link List}). When an exception occurs,
     * the exact same instance must be returned (no copy is made).
     */
    @Test
    void safelyIgnoreException_returnsSameMutableDefaultInstance() {
        List<Integer> defaultList = new ArrayList<>(Arrays.asList(1, 2));
        Callable<List<Integer>> callable = () -> {
            throw new Exception("forced failure");
        };
        List<Integer> result = ExceptionUtilities.safelyIgnoreException(callable, defaultList);
        assertSame(defaultList, result, "The method should return the exact default object instance");
        // Mutability check – modifying the returned list should affect the original default.
        result.add(3);
        assertEquals(Arrays.asList(1, 2, 3), defaultList, "Returned list should be the same mutable instance");
    }

    /**
     * Callable throws a raw {@link Throwable} (neither {@link Exception} nor {@link Error}).
     * The method must catch it and return the default.
     */
    @Test
    void safelyIgnoreException_rawThrowableIsCaught() {
        Callable<Integer> callable = () -> {
            // Simulate a raw Throwable being thrown
            throw new RuntimeException(new Throwable("raw"));
        };
        Integer result = ExceptionUtilities.safelyIgnoreException(callable, 99);
        assertEquals(99, result, "When a raw Throwable is thrown, the default value should be returned");
    }
}
