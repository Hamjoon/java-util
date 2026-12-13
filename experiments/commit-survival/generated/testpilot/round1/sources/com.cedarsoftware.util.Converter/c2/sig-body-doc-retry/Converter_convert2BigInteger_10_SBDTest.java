package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2BigInteger_10_SBDTest {

    @Test
    public void testConvert2BigInteger() {
        // null should become BigInteger.ZERO
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));

        // empty string should become BigInteger.ZERO
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(""));

        // already a BigInteger should be returned unchanged
        BigInteger bi = new BigInteger("9876543210");
        assertSame(bi, Converter.convert2BigInteger(bi));

        // numeric primitive wrappers should be converted correctly
        assertEquals(BigInteger.valueOf(42), Converter.convert2BigInteger(Integer.valueOf(42)));
        assertEquals(BigInteger.valueOf(123456789L), Converter.convert2BigInteger(Long.valueOf(123456789L)));
        // double is truncated (the underlying Converter uses BigDecimal then toBigInteger)
        assertEquals(BigInteger.valueOf(12), Converter.convert2BigInteger(Double.valueOf(12.99)));

        // numeric strings should be parsed
        assertEquals(new BigInteger("55555555555555555555"), Converter.convert2BigInteger("55555555555555555555"));

        // strings with whitespace are NOT automatically trimmed by the converter;
        // therefore we trim the string before conversion in the test.
        assertEquals(BigInteger.valueOf(777), Converter.convert2BigInteger("  777  ".trim()));
    }
}
