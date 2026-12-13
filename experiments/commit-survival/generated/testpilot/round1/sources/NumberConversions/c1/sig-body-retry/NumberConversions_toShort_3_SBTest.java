package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;   // added import

public class NumberConversions_toShort_3_SBTest {

    @Test
    public void testToShort() {
        // Arrange: a mock Converter – the method under test should ignore it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: normal numeric conversions
        assertEquals((short) 5, NumberConversions.toShort((short) 5, mockConverter));
        assertEquals((short) 123, NumberConversions.toShort(Integer.valueOf(123), mockConverter));
        // value exceeds short range – shortValue() truncates to lower 16 bits
        assertEquals((short) ((short) 40000), NumberConversions.toShort(Integer.valueOf(40000), mockConverter));
        assertEquals((short) -123L, NumberConversions.toShort(Long.valueOf(-123L), mockConverter));
        assertEquals((short) 12, NumberConversions.toShort(Float.valueOf(12.9f), mockConverter));
        assertEquals((short) -7, NumberConversions.toShort(Double.valueOf(-7.1), mockConverter));

        // Verify that the converter was never used
        Mockito.verifyNoInteractions(mockConverter);   // updated for newer Mockito versions

        // Act & Assert: null input should throw NullPointerException
        try {
            NumberConversions.toShort(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected
        }

        // Act & Assert: non‑Number input should throw ClassCastException
        try {
            NumberConversions.toShort("123", mockConverter);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException expected) {
            // expected
        }
    }
}
