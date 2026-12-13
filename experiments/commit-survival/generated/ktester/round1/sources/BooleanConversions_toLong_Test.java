package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toLong_Test {

    /**
     * The Converter is not used by {@code BooleanConversions.toLong}, but the method signature requires it.
     */
    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the mock is clean before each test.
        reset(mockConverter);
    }

    private static Stream<Arguments> provideBooleanValuesAndConverters() {
        // a dummy Converter implementation – the mock does not need any behaviour
        Converter dummyConverter = mock(Converter.class);
        // a mock that throws on any method call – proves the method never touches the converter
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        return Stream.of(// true cases
        arguments(Boolean.TRUE, null, CommonValues.LONG_ONE), arguments(Boolean.TRUE, dummyConverter, CommonValues.LONG_ONE), arguments(Boolean.TRUE, throwingConverter, CommonValues.LONG_ONE), // false cases
        arguments(Boolean.FALSE, null, CommonValues.LONG_ZERO), arguments(Boolean.FALSE, dummyConverter, CommonValues.LONG_ZERO), arguments(Boolean.FALSE, throwingConverter, CommonValues.LONG_ZERO));
    }

    @Test
    void toLong_returnsOneWhenBooleanTrue() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        Long result = BooleanConversions.toLong(source, mockConverter);
        // then
        assertEquals(1L, result, "Boolean true should be converted to Long value 1");
    }

    @Test
    void toLong_returnsZeroWhenBooleanFalse() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        Long result = BooleanConversions.toLong(source, mockConverter);
        // then
        assertEquals(0L, result, "Boolean false should be converted to Long value 0");
    }

    @Test
    void toLong_throwsClassCastExceptionWhenSourceIsNotBoolean() {
        // given
        Object notABoolean = Integer.valueOf(5);
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toLong(notABoolean, mockConverter), "Non‑Boolean source should cause a ClassCastException");
    }

    @Test
    void toLong_throwsClassCastExceptionWhenSourceIsNull() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toLong(nullSource, mockConverter), "Null source should cause a ClassCastException because of the cast to Boolean");
    }

    /**
     * Parameterized test covering all combinations where the source is a
     * {@link Boolean} and the expected result is a {@link Long}.
     *
     * <p>The test verifies that the {@code Converter} argument is truly ignored
     * by using three different values: {@code null}, a dummy instance and a
     * mock that would throw if used.</p>
     */
    @ParameterizedTest(name = "{index} => from={0}, converter={1}, expected={2}")
    @MethodSource("provideBooleanValuesAndConverters")
    void toLong_returnsExpectedLong(Boolean from, Converter converter, Long expected) {
        // when
        Long result = BooleanConversions.toLong(from, converter);
        // then
        assertEquals(expected, result, () -> "Boolean " + from + " should be converted to Long value " + expected);
    }

    /**
     * Verifies that a {@code null} source leads to a {@link NullPointerException}
     * because the cast yields {@code null} and the subsequent call to
     * {@code booleanValue()} dereferences it.
     */
    @Test
    void toLong_throwsNullPointerExceptionWhenSourceIsNull() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toLong(nullSource, mockConverter), "Casting null to Boolean and invoking booleanValue() should throw NPE");
    }
}
