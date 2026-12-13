package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toAtomicBoolean_Test {

    /**
     * Mocked Converter – the method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock state before each test.
        reset(converter);
    }

    @Test
    void toAtomicBoolean_copiesTrueValue_andCreatesNewInstance() {
        // given
        AtomicBoolean original = new AtomicBoolean(true);
        // when
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(original, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertNotSame(original, result, "Result should be a new AtomicBoolean instance");
        assertTrue(result.get(), "Result should contain the same true value as the original");
        // The converter is not used – ensure no interaction.
        verifyNoInteractions(converter);
    }

    @Test
    void toAtomicBoolean_copiesFalseValue_andCreatesNewInstance() {
        // given
        AtomicBoolean original = new AtomicBoolean(false);
        // when
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(original, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertNotSame(original, result, "Result should be a new AtomicBoolean instance");
        assertFalse(result.get(), "Result should contain the same false value as the original");
        verifyNoInteractions(converter);
    }

    @Test
    void toAtomicBoolean_nullFrom_throwsNullPointerException() {
        // given
        Object nullFrom = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toAtomicBoolean(nullFrom, converter), "Passing null as the source should throw NPE");
        verifyNoInteractions(converter);
    }

    /**
     * Parameterized test that verifies conversion works when the {@code converter}
     * argument itself is {@code null}. The method must still create a new instance
     * with the same boolean value.
     */
    @ParameterizedTest(name = "toAtomicBoolean(null converter) with value={0}")
    @CsvSource({ "true", "false" })
    void toAtomicBoolean_nullConverter_returnsNewInstance(boolean value) {
        // given
        AtomicBoolean original = new AtomicBoolean(value);
        // explicit null
        Converter nullConverter = null;
        // when
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(original, nullConverter);
        // then
        assertNotNull(result, "Result must not be null even when converter is null");
        assertNotSame(original, result, "Result must be a new instance");
        assertEquals(value, result.get(), "Result must preserve the original boolean value");
        // No converter to verify – just ensure no NPE was thrown.
    }

    /**
     * Verify that a source object of an incompatible type triggers a
     * {@link ClassCastException}. The method performs an unchecked cast to
     * {@link AtomicBoolean}, so the exception is thrown before any other logic.
     */
    @Test
    void toAtomicBoolean_wrongSourceType_throwsClassCastException() {
        // given
        Integer notAnAtomicBoolean = Integer.valueOf(5);
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toAtomicBoolean(notAnAtomicBoolean, converter), "Supplying a non‑AtomicBoolean source should raise ClassCastException");
        verifyNoInteractions(converter);
    }

    /**
     * Pass a {@link Converter} implementation that throws {@link UnsupportedOperationException}
     * on **any** method call. The conversion method must ignore the converter entirely,
     * therefore no exception should be propagated.
     */
    @Test
    void toAtomicBoolean_throwingConverter_isIgnored() {
        // given
        AtomicBoolean original = new AtomicBoolean(true);
        // Create a mock that throws on every interaction.
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new UnsupportedOperationException("Converter method should not be called");
        });
        // when
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(original, throwingConverter);
        // then
        assertNotNull(result, "Result must not be null even with a throwing converter");
        assertNotSame(original, result, "Result should be a new instance");
        assertTrue(result.get(), "Result must preserve the true value");
        // No interaction should have happened; verify that the mock was never invoked.
        verifyNoInteractions(throwingConverter);
    }

    /**
     * Ensure that a non‑null mock {@link Converter} does not affect conversion.
     * This mirrors the existing tests but makes the intention explicit.
     */
    @Test
    void toAtomicBoolean_nonNullMockConverter_isIgnored() {
        // given
        AtomicBoolean original = new AtomicBoolean(false);
        // 'converter' mock is already injected by @Mock
        // when
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(original, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertNotSame(original, result, "Result should be a new instance");
        assertFalse(result.get(), "Result must preserve the false value");
        verifyNoInteractions(converter);
    }
}
