package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toBigInteger(Object, Converter)}.
 */
public class StringConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // 1. Direct conversion from a numeric String
        Object fromString = "12345678901234567890";
        BigInteger expectedFromString = new BigInteger("12345678901234567890");
        assertEquals(expectedFromString, StringConversions.toBigInteger(fromString, null));

        // 2. Direct conversion from a Number (Long)
        Object fromLong = Long.valueOf(42L);
        BigInteger expectedFromLong = BigInteger.valueOf(42L);
        assertEquals(expectedFromLong, StringConversions.toBigInteger(fromLong, null));

        // 3. Direct conversion from a Number (Double) – should truncate the fractional part
        Object fromDouble = Double.valueOf(3.99);
        BigInteger expectedFromDouble = BigInteger.valueOf(3L);
        assertEquals(expectedFromDouble, StringConversions.toBigInteger(fromDouble, null));

        // 4. Null input should return null
        assertNull(StringConversions.toBigInteger(null, null));

        // 5. Conversion via a custom Converter (mocked with Mockito)
        //    The mock will be asked to convert a custom object; we make it return a String that can be parsed.
        class CustomObject {}
        CustomObject custom = new CustomObject();

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the mock's convert method is called with our custom object, return a parsable String.
        Mockito.when(mockConverter.convert(custom, String.class)).thenReturn("987654321");

        BigInteger expectedFromConverter = new BigInteger("987654321");
        assertEquals(expectedFromConverter, StringConversions.toBigInteger(custom, mockConverter));

        // Verify that the mock was indeed invoked.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(custom, String.class);

        // 6. Ensure that a non‑numeric String causes a NumberFormatException.
        Object badString = "not-a-number";
        try {
            StringConversions.toBigInteger(badString, null);
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException e) {
            // Expected exception – test passes.
            assertThat(e.getMessage(), containsString("not-a-number"));
        }
    }
}
