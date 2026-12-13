package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toBigDecimal(Object, Converter)}.
 */
public class StringConversions_toBigDecimal_14_STest {

    @Test
    public void testToBigDecimal() {
        // --------------------------------------------------------------------
        // 1. Null input should return null (no conversion attempted)
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        assertNull("null input must produce null", StringConversions.toBigDecimal(null, mockConverter));
        Mockito.verifyZeroInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 2. Input already a BigDecimal should be returned unchanged
        // --------------------------------------------------------------------
        BigDecimal original = new BigDecimal("12345.6789");
        BigDecimal result = StringConversions.toBigDecimal(original, mockConverter);
        assertSame("BigDecimal instance should be returned as‑is", original, result);
        Mockito.verifyZeroInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 3. Numeric types are converted via BigDecimal constructor
        // --------------------------------------------------------------------
        assertEquals(new BigDecimal("42"), StringConversions.toBigDecimal(Integer.valueOf(42), mockConverter));
        assertEquals(new BigDecimal("3.1415"), StringConversions.toBigDecimal(Double.valueOf(3.1415), mockConverter));
        assertEquals(new BigDecimal("99"), StringConversions.toBigDecimal(Long.valueOf(99L), mockConverter));

        // --------------------------------------------------------------------
        // 4. String values are parsed (trimmed) into BigDecimal
        // --------------------------------------------------------------------
        assertEquals(new BigDecimal("123.45"), StringConversions.toBigDecimal(" 123.45 ", mockConverter));
        assertEquals(new BigDecimal("-0.001"), StringConversions.toBigDecimal("-0.001", mockConverter));

        // --------------------------------------------------------------------
        // 5. When the value cannot be handled directly, the supplied Converter
        //    should be consulted.  We mock a Converter that knows how to turn
        //    the string "magic" into a specific BigDecimal.
        // --------------------------------------------------------------------
        Converter delegatingConverter = Mockito.mock(Converter.class);
        BigDecimal magicValue = new BigDecimal("9999.99");
        Mockito.when(delegatingConverter.convert(Mockito.eq("magic"), Mockito.eq(BigDecimal.class)))
               .thenReturn(magicValue);

        BigDecimal delegated = StringConversions.toBigDecimal("magic", delegatingConverter);
        assertSame("Delegated conversion should return the mock's result", magicValue, delegated);
        Mockito.verify(delegatingConverter, Mockito.times(1))
               .convert(Mockito.eq("magic"), Mockito.eq(BigDecimal.class));
    }
}
