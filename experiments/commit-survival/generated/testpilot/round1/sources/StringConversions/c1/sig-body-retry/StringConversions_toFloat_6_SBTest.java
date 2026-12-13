package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringConversions_toFloat_6_SBTest {

    @Test
    public void testToFloat() {
        // null input should be treated as empty and return 0f
        Float resultNull = StringConversions.toFloat(null, null);
        assertEquals(Float.valueOf(0f), resultNull);

        // empty string should return 0f
        Float resultEmpty = StringConversions.toFloat("", null);
        assertEquals(Float.valueOf(0f), resultEmpty);

        // valid float string
        Float resultValid = StringConversions.toFloat("123.45", null);
        assertEquals(Float.valueOf(123.45f), resultValid);

        // valid integer string (still parsed as float)
        Float resultInt = StringConversions.toFloat("10", null);
        assertEquals(Float.valueOf(10f), resultInt);

        // invalid string must throw IllegalArgumentException with a helpful message
        try {
            StringConversions.toFloat("abc", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not parseable"));
        }

        // ensure the Converter argument is not used (mock should have zero interactions)
        Converter mockConverter = Mockito.mock(Converter.class);
        Float resultWithMock = StringConversions.toFloat("5.5", mockConverter);
        assertEquals(Float.valueOf(5.5f), resultWithMock);
        // Updated to the current Mockito API
        Mockito.verifyNoInteractions(mockConverter);
    }
}
