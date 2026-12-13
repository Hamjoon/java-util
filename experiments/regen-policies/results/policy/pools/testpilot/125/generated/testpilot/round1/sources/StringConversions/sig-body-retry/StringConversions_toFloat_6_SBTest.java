package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toFloat_6_SBTest {

    @Test
    public void testToFloat() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should be treated as empty and return 0f
        Float resultNull = StringConversions.toFloat(null, mockConverter);
        assertEquals(Float.valueOf(0f), resultNull);

        // 2. Empty string should return 0f
        Float resultEmpty = StringConversions.toFloat("", mockConverter);
        assertEquals(Float.valueOf(0f), resultEmpty);

        // 3. Valid numeric string should be parsed correctly
        Float resultValid = StringConversions.toFloat("3.14", mockConverter);
        assertEquals(Float.valueOf(3.14f), resultValid);

        // 4. String with leading/trailing spaces is trimmed by the method and should be parsed correctly
        Float resultTrimmed = StringConversions.toFloat(" 2.5 ", mockConverter);
        assertEquals(Float.valueOf(2.5f), resultTrimmed);

        // 5. Completely non‑numeric string should throw IllegalArgumentException
        try {
            StringConversions.toFloat("not-a-number", mockConverter);
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException e) {
            // Expected exception – verify the cause is a NumberFormatException
            assertTrue(e.getCause() instanceof NumberFormatException);
        }
    }
}
