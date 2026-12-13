package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link NumberConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The original test attempted to pass {@link String} values, which caused a
 * {@code ClassCastException} because {@code NumberConversions.toAtomicBoolean}
 * casts the supplied object to {@link Number} before any conversion logic is
 * applied.  This test now only supplies {@link Number} instances, which is
 * compatible with the current implementation.
 */
public class NumberConversions_toAtomicBoolean_19_SBTest {

    @Test
    public void testToAtomicBoolean_WithNumericInputs() {
        // Create a mock Converter – it will not be used for numeric inputs,
        // but we still pass it to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Integer 0 should produce false.
        AtomicBoolean resultFalseFromIntZero = NumberConversions.toAtomicBoolean(0, mockConverter);
        assertThat(resultFalseFromIntZero.get(), Matchers.is(false));

        // 2. Integer 5 should produce true.
        AtomicBoolean resultTrueFromInt = NumberConversions.toAtomicBoolean(5, mockConverter);
        assertThat(resultTrueFromInt.get(), Matchers.is(true));

        // 3. Long 0L should produce false.
        AtomicBoolean resultFalseFromLongZero = NumberConversions.toAtomicBoolean(0L, mockConverter);
        assertThat(resultFalseFromLongZero.get(), Matchers.is(false));

        // 4. Long 123L should produce true.
        AtomicBoolean resultTrueFromLong = NumberConversions.toAtomicBoolean(123L, mockConverter);
        assertThat(resultTrueFromLong.get(), Matchers.is(true));

        // Verify that the mock converter was never invoked for numeric inputs.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
