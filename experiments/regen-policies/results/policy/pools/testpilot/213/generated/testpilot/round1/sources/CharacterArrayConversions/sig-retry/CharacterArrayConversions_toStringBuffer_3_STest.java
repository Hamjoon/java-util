package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link CharacterArrayConversions#toStringBuffer(Object, Converter)}.
 * <p>
 * The original test attempted to pass a primitive {@code char[]} to the
 * {@code toStringBuffer(Object, Converter)} overload.  That overload casts the
 * supplied array to {@code Character[]}, which results in a
 * {@code ClassCastException} at runtime.  The library provides a dedicated
 * overload for primitive {@code char[]} that does not require a {@link Converter}.
 * This test now uses the correct overloads:
 * <ul>
 *   <li>primitive {@code char[]} → {@code toStringBuffer(char[])}</li>
 *   <li>boxed {@code Character[]} → {@code toStringBuffer(Character[], Converter)}</li>
 * </ul>
 * The assertions verify the produced {@link StringBuffer} contents and that the
 * {@link Converter} is invoked only for the boxed array case.
 */
public class CharacterArrayConversions_toStringBuffer_3_STest {

    @Test
    public void testToStringBuffer() {
        // -------------------------------------------------
        // Arrange – a mock Converter that simply returns the
        // string representation of the supplied element.
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(any(), eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? null : arg.toString();
               });

        // -------------------------------------------------
        // Act & Assert – primitive char[] conversion.
        // -------------------------------------------------
        char[] primitiveChars = new char[] {'a', 'b', 'c'};
        // Use the overload that accepts a primitive char[] (no Converter needed)
        StringBuffer sbFromPrimitive = CharacterArrayConversions.toStringBuffer(primitiveChars);
        assertEquals(new StringBuffer("abc"), sbFromPrimitive);
        // The converter should not be invoked for a primitive char[].
        Mockito.verify(mockConverter, Mockito.never()).convert(any(), any());

        // -------------------------------------------------
        // Act & Assert – boxed Character[] conversion.
        // -------------------------------------------------
        Character[] boxedChars = new Character[] {'x', 'y', 'z'};
        // Use the overload that accepts a boxed Character[] together with a Converter
        StringBuffer sbFromBoxed = CharacterArrayConversions.toStringBuffer(boxedChars, mockConverter);
        assertEquals(new StringBuffer("xyz"), sbFromBoxed);
        // The converter should be called once per element.
        Mockito.verify(mockConverter, Mockito.times(3)).convert(any(), eq(String.class));
    }
}
