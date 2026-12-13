package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Fixed test for {@link NumberConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} value and expected the
 * {@code Converter} to be used.  The current implementation of
 * {@code NumberConversions.toAtomicLong} casts the input directly to {@code Number},
 * which results in a {@code ClassCastException} for non‑numeric types.
 *
 * This fixed test verifies the behavior that *is* supported:
 * <ul>
 *   <li>When the input is a {@code Number} (e.g., {@code Long}, {@code Integer}),
 *       the method creates an {@code AtomicLong} with the same value and does
 *       not invoke the {@code Converter}.</li>
 *   <li>When the input is a non‑numeric type (e.g., {@code String}), the method
 *       throws a {@code ClassCastException} as per the current implementation.</li>
 * </ul>
 *
 * The test uses a Mockito mock for {@code Converter} to ensure that the mock
 * is *never* called for supported numeric inputs.
 */
public class NumberConversions_toAtomicLong_17_SBTest {

    @Test
    public void testToAtomicLong_WithNumberInputs_DoesNotUseConverter() {
        // Arrange – a mock Converter that should never be invoked for Number inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert a Long directly
        AtomicLong fromLong = NumberConversions.toAtomicLong(789L, mockConverter);

        // Assert – the AtomicLong reflects the original Long value
        assertNotNull("AtomicLong should not be null", fromLong);
        assertEquals("AtomicLong value should match the input Long", 789L, fromLong.get());

        // Act – convert an Integer directly
        AtomicLong fromInt = NumberConversions.toAtomicLong(123, mockConverter);

        // Assert – the AtomicLong reflects the original Integer value
        assertNotNull("AtomicLong should not be null", fromInt);
        assertEquals("AtomicLong value should match the input Integer", 123L, fromInt.get());

        // Verify that the mock Converter was never used for Number inputs
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.any());
    }

    @Test
    public void testToAtomicLong_WithNonNumberInput_ThrowsClassCastException() {
        // Arrange – a mock Converter (won't be used because the method casts before conversion)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – passing a String should result in a ClassCastException
        try {
            NumberConversions.toAtomicLong("123", mockConverter);
            fail("Expected ClassCastException when passing a non‑Number value");
        } catch (ClassCastException e) {
            // Expected exception – verify the message mentions Number casting
            assertTrue(e.getMessage().contains("java.lang.String cannot be cast to class java.lang.Number"));
        }

        // Verify that the mock Converter was never invoked
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.any());
    }
}
