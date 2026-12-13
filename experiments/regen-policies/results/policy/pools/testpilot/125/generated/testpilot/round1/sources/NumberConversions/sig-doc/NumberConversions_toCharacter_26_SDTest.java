package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toCharacter(Object, Converter)}.
 */
public class NumberConversions_toCharacter_26_SDTest {

    @Test
    public void testToCharacter() {
        // Create a mock Converter – the current implementation of toCharacter does not
        // invoke any methods on the Converter, but we provide one to satisfy the API.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Normal conversions – values within the char range.
        assertEquals('A', NumberConversions.toCharacter(Integer.valueOf(65), mockConverter));
        assertEquals('a', NumberConversions.toCharacter(Long.valueOf(97L), mockConverter));
        assertEquals('0', NumberConversions.toCharacter(Double.valueOf(48.0), mockConverter));
        assertEquals('\0', NumberConversions.toCharacter(Byte.valueOf((byte) 0), mockConverter));
        assertEquals('\uffff', NumberConversions.toCharacter(Integer.valueOf(65535), mockConverter));

        // Out‑of‑range conversion – should throw IllegalArgumentException.
        try {
            NumberConversions.toCharacter(Integer.valueOf(70000), mockConverter);
            fail("Expected IllegalArgumentException for value exceeding Character.MAX_VALUE");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes.
        }
    }
}
