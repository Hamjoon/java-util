package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toBoolean_Test {

    @Mock
    private Converter // not used by the method but required by signature
    converter;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        mocks.close();
    }

    private static Stream<Arguments> provideNormalBehavior() {
        // Case 1: true value, null converter (allowed by signature)
        // Case 2: false value, a dummy converter (mock) – should be ignored
        return Stream.of(Arguments.of(new AtomicBoolean(true), null, true), Arguments.of(new AtomicBoolean(false), mock(Converter.class), false));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Null source – the cast to AtomicBoolean triggers NPE when dereferenced
        Arguments.of(null, NullPointerException.class), // Wrong type – ClassCastException during the cast
        Arguments.of(Integer.valueOf(5), ClassCastException.class));
    }

    @Test
    void toBoolean_returnsTrueWhenAtomicBooleanTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        boolean result = AtomicBooleanConversions.toBoolean(source, converter);
        assertTrue(result, "Expected true when source AtomicBoolean is true");
        verifyNoInteractions(converter);
    }

    @Test
    void toBoolean_returnsFalseWhenAtomicBooleanFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        boolean result = AtomicBooleanConversions.toBoolean(source, converter);
        assertFalse(result, "Expected false when source AtomicBoolean is false");
        verifyNoInteractions(converter);
    }

    @Test
    void toBoolean_throwsNullPointerExceptionWhenSourceIsNull() {
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toBoolean(null, converter), "Expected NullPointerException when source is null");
    }

    @Test
    void toBoolean_throwsClassCastExceptionWhenSourceIsNotAtomicBoolean() {
        // Passing a plain Boolean should cause a ClassCastException during the cast.
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toBoolean(Boolean.TRUE, converter), "Expected ClassCastException when source is not an AtomicBoolean");
    }

    /* -------------------------------------------------------------
     *  Normal behaviour – true / false values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}, expected={2}")
    @MethodSource("provideNormalBehavior")
    void toBoolean_normalBehavior(AtomicBoolean from, Converter suppliedConverter, boolean expected) {
        // Act
        boolean result = AtomicBooleanConversions.toBoolean(from, suppliedConverter);
        // Assert
        assertEquals(expected, result, () -> "Expected conversion of " + from.get() + " to be " + expected);
        // The method must never touch the converter.
        verifyNoInteractions(suppliedConverter);
    }

    /* -------------------------------------------------------------
     *  Exception handling – null source or wrong type
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} ({1}), expected={2}")
    @MethodSource("provideExceptionCases")
    void toBoolean_exceptionHandling(Object from, Class<? extends Throwable> expectedException) {
        // Act & Assert
        assertThrows(expectedException, () -> AtomicBooleanConversions.toBoolean(from, mock(Converter.class)), () -> "Expected " + expectedException.getSimpleName() + " when converting " + from);
    }

    /* -------------------------------------------------------------
     *  Converter is ignored even when it throws
     * ------------------------------------------------------------- */
    @Test
    void toBoolean_ignoresThrowingConverter_whenTrue() {
        // A mock Converter that throws on any method invocation.
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be used");
        });
        AtomicBoolean source = new AtomicBoolean(true);
        // Act
        boolean result = AtomicBooleanConversions.toBoolean(source, throwingConverter);
        // Assert
        assertTrue(result, "Expected true when source AtomicBoolean is true, even with a throwing converter");
        // No interaction should have occurred; the exception-throwing behaviour is never triggered.
        verifyNoInteractions(throwingConverter);
    }

    @Test
    void toBoolean_ignoresThrowingConverter_whenFalse() {
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be used");
        });
        AtomicBoolean source = new AtomicBoolean(false);
        // Act
        boolean result = AtomicBooleanConversions.toBoolean(source, throwingConverter);
        // Assert
        assertFalse(result, "Expected false when source AtomicBoolean is false, even with a throwing converter");
        verifyNoInteractions(throwingConverter);
    }
}
