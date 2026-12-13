package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringConversions_toFloat_6_SBTest {

    @Test
    public void testToFloat() {
        // Arrange – a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Normal float string
        Float result = StringConversions.toFloat("3.14", mockConverter);
        assertEquals(Float.valueOf(3.14f), result);

        // 2. Empty string should return 0f
        assertEquals(Float.valueOf(0f), StringConversions.toFloat("", mockConverter));

        // 3. Null input should also be treated as empty and return 0f
        assertEquals(Float.valueOf(0f), StringConversions.toFloat(null, mockConverter));

        // 4. Invalid numeric string must throw IllegalArgumentException with the expected message
        try {
            StringConversions.toFloat("not-a-number", mockConverter);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Value 'not-a-number' not parseable as a float value"));
        }
    }
}
