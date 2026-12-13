package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toAtomicBoolean_Test {

    @Mock
    private Converter // Converter is not used by the method but required for the signature
    mockConverter;

    private static Stream<Boolean> independentInstanceProvider() {
        return Stream.of(true, false);
    }

    @Test
    void toAtomicBoolean_copiesTrueValue() {
        // given
        AtomicBoolean original = new AtomicBoolean(true);
        // when
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(original, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertTrue(result.get(), "Result should hold true");
        assertNotSame(original, result, "Result should be a new instance, not the original");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toAtomicBoolean_copiesFalseValue() {
        // given
        AtomicBoolean original = new AtomicBoolean(false);
        // when
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(original, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertFalse(result.get(), "Result should hold false");
        assertNotSame(original, result, "Result should be a new instance, not the original");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toAtomicBoolean_nullInput_throwsNullPointerException() {
        // given
        Object nullInput = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toAtomicBoolean(nullInput, mockConverter), "Passing null should result in NullPointerException");
    }

    @Test
    void toAtomicBoolean_incompatibleSource_throwsClassCastException() {
        // given
        Integer notAnAtomicBoolean = Integer.valueOf(42);
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toAtomicBoolean(notAnAtomicBoolean, mockConverter), "Passing a non‑AtomicBoolean should throw ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] source value = {0}")
    @MethodSource("independentInstanceProvider")
    void toAtomicBoolean_returnedInstanceIsIndependent(boolean sourceValue) {
        // given
        AtomicBoolean original = new AtomicBoolean(sourceValue);
        // when
        // converter ignored
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(original, null);
        // then: result reflects the original value at conversion time
        assertEquals(sourceValue, result.get(), "Result should contain the same boolean value as the source at conversion time");
        assertNotSame(original, result, "Result must be a distinct instance");
        // mutate the original after conversion
        original.set(!sourceValue);
        // result must remain unchanged
        assertEquals(sourceValue, result.get(), "Result must remain independent of subsequent changes to the source");
    }

    @Test
    void toAtomicBoolean_ignoresConverterArgument() {
        // given
        AtomicBoolean original = new AtomicBoolean(true);
        // when
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(original, mockConverter);
        // then
        assertNotNull(result);
        assertTrue(result.get());
        // Ensure the mock converter was never interacted with
        verifyNoInteractions(mockConverter);
    }
}
