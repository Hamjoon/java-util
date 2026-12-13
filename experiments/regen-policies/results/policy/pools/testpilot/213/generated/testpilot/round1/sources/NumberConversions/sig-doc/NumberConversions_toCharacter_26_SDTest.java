package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toCharacter(Object, Converter)}.
 */
public class NumberConversions_toCharacter_26_SDTest {

    @Test
    public void testToCharacter() {
        // Arrange – a mock Converter (the method does not need to call it for numeric inputs)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal conversions within the char range
        char fromInt = NumberConversions.toCharacter(Integer.valueOf(65), mockConverter);
        assertEquals('A', fromInt);

        char fromLong = NumberConversions.toCharacter(Long.valueOf(66L), mockConverter);
        assertEquals('B', fromLong);

        char fromDouble = NumberConversions.toCharacter(Double.valueOf(67.0), mockConverter);
        assertEquals('C', fromDouble);

        // Verify that the mock Converter was never used (conversion is purely numeric)
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert – value outside the char range must throw IllegalArgumentException
        try {
            NumberConversions.toCharacter(Integer.valueOf(70000), mockConverter);
            fail("Expected IllegalArgumentException for value exceeding Character.MAX_VALUE");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Also test a negative value (below 0) which is illegal
        try {
            NumberConversions.toCharacter(Short.valueOf((short) -1), mockConverter);
            fail("Expected IllegalArgumentException for negative value");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
