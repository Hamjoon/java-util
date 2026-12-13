package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link CharacterArrayConversions#toStringBuffer(Object, Converter)}.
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
        StringBuffer sbFromPrimitive = CharacterArrayConversions.toStringBuffer(primitiveChars, mockConverter);
        assertEquals(new StringBuffer("abc"), sbFromPrimitive);
        // The converter should not be invoked for a primitive char[].
        Mockito.verify(mockConverter, Mockito.never()).convert(any(), any());

        // -------------------------------------------------
        // Act & Assert – boxed Character[] conversion.
        // -------------------------------------------------
        Character[] boxedChars = new Character[] {'x', 'y', 'z'};
        StringBuffer sbFromBoxed = CharacterArrayConversions.toStringBuffer(boxedChars, mockConverter);
        assertEquals(new StringBuffer("xyz"), sbFromBoxed);
        // The converter should be called once per element.
        Mockito.verify(mockConverter, Mockito.times(3)).convert(any(), eq(String.class));
    }
}
