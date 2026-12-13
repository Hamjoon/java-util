package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toCharacter(Object, Converter)}.
 */
public class BooleanConversions_toCharacter_12_STest {

    @Test
    public void testToCharacter() {
        // Create a mock Converter – the implementation of BooleanConversions does not use it for the
        // simple cases we are exercising, but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Boolean values
        assertEquals('Y', BooleanConversions.toCharacter(Boolean.TRUE, mockConverter));
        assertEquals('N', BooleanConversions.toCharacter(Boolean.FALSE, mockConverter));

        // String representations (case‑insensitive)
        assertEquals('Y', BooleanConversions.toCharacter("true", mockConverter));
        assertEquals('N', BooleanConversions.toCharacter("false", mockConverter));
        assertEquals('Y', BooleanConversions.toCharacter("TRUE", mockConverter));
        assertEquals('N', BooleanConversions.toCharacter("FALSE", mockConverter));

        // Numeric representations (1 → true, 0 → false)
        assertEquals('Y', BooleanConversions.toCharacter(Integer.valueOf(1), mockConverter));
        assertEquals('N', BooleanConversions.toCharacter(Integer.valueOf(0), mockConverter));
        assertEquals('Y', BooleanConversions.toCharacter(Long.valueOf(1L), mockConverter));
        assertEquals('N', BooleanConversions.toCharacter(Long.valueOf(0L), mockConverter));

        // Direct character values – should be returned unchanged if they are already Y/N (or y/n)
        assertEquals('Y', BooleanConversions.toCharacter('Y', mockConverter));
        assertEquals('N', BooleanConversions.toCharacter('N', mockConverter));
        assertEquals('Y', BooleanConversions.toCharacter('y', mockConverter));
        assertEquals('N', BooleanConversions.toCharacter('n', mockConverter));

        // An unsupported value should result in an IllegalArgumentException
        try {
            BooleanConversions.toCharacter("maybe", mockConverter);
            fail("Expected IllegalArgumentException for unsupported input");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
