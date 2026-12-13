package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toAtomicInteger_Test {

    @Mock
    private Converter // the Converter is not used by the method but must be supplied
    converter;

    @Mock
    private Converter // injected by Mockito, not used by the method
    unusedConverter;

    private static Stream<Arguments> booleanAndConverterProvider() {
        // a dummy mock that does nothing
        Converter dummy = mock(Converter.class);
        // a mock that throws on any method call – we never call it, so it should be safe
        Converter throwing = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        return Stream.of(// plain Boolean literals with a null converter
        Arguments.of(Boolean.TRUE, 1, "true with null converter", null), Arguments.of(Boolean.FALSE, 0, "false with null converter", null), // explicit Boolean objects created via constructor
        Arguments.of(new Boolean(true), 1, "new Boolean(true) with null converter", null), Arguments.of(new Boolean(false), 0, "new Boolean(false) with null converter", null), // using a dummy (non‑null) converter – should have no effect
        Arguments.of(Boolean.TRUE, 1, "true with dummy converter", dummy), Arguments.of(Boolean.FALSE, 0, "false with dummy converter", dummy), // using a throwing converter – method must not invoke it
        Arguments.of(Boolean.TRUE, 1, "true with throwing converter", throwing), Arguments.of(Boolean.FALSE, 0, "false with throwing converter", throwing));
    }

    @Test
    void toAtomicInteger_true_returnsOne() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        AtomicInteger result = BooleanConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result);
        assertEquals(1, result.get());
    }

    @Test
    void toAtomicInteger_false_returnsZero() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        AtomicInteger result = BooleanConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result);
        assertEquals(0, result.get());
    }

    @Test
    void toAtomicInteger_null_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toAtomicInteger(source, converter));
    }

    @Test
    void toAtomicInteger_nonBoolean_throwsClassCastException() {
        // given
        Object source = "not a boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toAtomicInteger(source, converter));
    }

    @ParameterizedTest(name = "{index}: from={0}, converter={2}")
    @MethodSource("booleanAndConverterProvider")
    void toAtomicInteger_variousInputs(Object from, int expectedValue, String description, Converter converter) {
        // when
        AtomicInteger result = BooleanConversions.toAtomicInteger(from, converter);
        // then
        assertNotNull(result, description);
        assertEquals(expectedValue, result.get(), description);
        // Verify that the method never interacts with the supplied converter.
        if (converter != null) {
            verifyNoInteractions(converter);
        }
    }

    @Test
    void toAtomicInteger_twoCalls_returnDistinctInstances() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        AtomicInteger first = BooleanConversions.toAtomicInteger(source, unusedConverter);
        AtomicInteger second = BooleanConversions.toAtomicInteger(source, unusedConverter);
        // then
        assertNotNull(first);
        assertNotNull(second);
        assertEquals(1, first.get());
        assertEquals(1, second.get());
        assertNotSame(first, second, "Each invocation must return a new AtomicInteger instance");
    }
}