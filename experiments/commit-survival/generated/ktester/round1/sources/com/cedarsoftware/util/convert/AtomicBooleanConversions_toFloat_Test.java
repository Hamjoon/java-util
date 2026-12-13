package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toFloat_Test {

    /**
     * The Converter is not used by the method under test, but we provide a mock to satisfy the signature.
     */
    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito @Mock fields are initialised automatically by the extension.
        // Ensure the mock has no unexpected interactions.
        reset(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the mock was not used (the method under test does not call it).
        verifyNoInteractions(mockConverter);
    }

    /**
     * Successful conversion scenarios.
     *
     * <ul>
     *   <li>AtomicBoolean true → 1.0f</li>
     *   <li>AtomicBoolean false → 0.0f</li>
     *   <li>Both with a real (mocked) {@link Converter} – the converter must be ignored.</li>
     * </ul>
     */
    Stream<Arguments> successCases() {
        return Stream.of(Arguments.of(new AtomicBoolean(true), null, Float.valueOf(1f), "AtomicBoolean true, null converter"), Arguments.of(new AtomicBoolean(false), null, Float.valueOf(0f), "AtomicBoolean false, null converter"), Arguments.of(new AtomicBoolean(true), mockConverter, Float.valueOf(1f), "AtomicBoolean true, non‑null converter"), Arguments.of(new AtomicBoolean(false), mockConverter, Float.valueOf(0f), "AtomicBoolean false, non‑null converter"));
    }

    /**
     * Exceptional conversion scenarios.
     *
     * <ul>
     *   <li>Null source object – should raise {@link NullPointerException} because of the cast.</li>
     *   <li>Wrong source type (e.g., {@link Integer}) – should raise {@link ClassCastException}.</li>
     * </ul>
     */
    Stream<Arguments> exceptionCases() {
        return Stream.of(Arguments.of(null, null, NullPointerException.class, "Null source object"), Arguments.of(Integer.valueOf(5), null, ClassCastException.class, "Wrong source type (Integer)"));
    }

    @Test
    void toFloat_returnsOneWhenAtomicBooleanTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Float result = AtomicBooleanConversions.toFloat(source, mockConverter);
        // then
        assertEquals(Float.valueOf(1f), result, "Expected Float 1.0 when AtomicBoolean holds true");
    }

    @Test
    void toFloat_returnsZeroWhenAtomicBooleanFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Float result = AtomicBooleanConversions.toFloat(source, mockConverter);
        // then
        assertEquals(Float.valueOf(0f), result, "Expected Float 0.0 when AtomicBoolean holds false");
    }

    @Test
    void toFloat_throwsNullPointerExceptionWhenSourceIsNull() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toFloat(source, mockConverter), "A null source should cause a NullPointerException due to the cast");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("successCases")
    void toFloat_returnsExpectedValue(Object from, Converter converter, Float expected, String description) {
        // when
        Float result = AtomicBooleanConversions.toFloat(from, converter);
        // then
        assertEquals(expected, result, () -> "Unexpected Float value for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("exceptionCases")
    void toFloat_throwsExpectedException(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        // then
        assertThrows(expectedException, () -> AtomicBooleanConversions.toFloat(from, converter), () -> "Expected exception for case: " + description);
    }
}
