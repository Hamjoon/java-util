package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigInteger;

/**
 * Tests for {@link MapConversions#toBigInteger(Object, Converter)}.
 */
public class MapConversions_toBigInteger_10_STest {

    @Test
    public void testToBigInteger() {
        // Create a mock Converter – the implementation of toBigInteger should not need it for the
        // simple cases we are exercising, but we provide it to avoid NPEs if the method checks for null.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Input is already a BigInteger – should be returned unchanged (or equal).
        BigInteger fromBigInt = BigInteger.valueOf(12345L);
        BigInteger resultFromBigInt = MapConversions.toBigInteger(fromBigInt, mockConverter);
        assertEquals("BigInteger input should be returned unchanged", fromBigInt, resultFromBigInt);

        // 2. Input is a numeric String – should be parsed to a BigInteger.
        String numericString = "67890";
        BigInteger expectedFromString = new BigInteger(numericString);
        BigInteger resultFromString = MapConversions.toBigInteger(numericString, mockConverter);
        assertEquals("String numeric input should be parsed to BigInteger", expectedFromString, resultFromString);

        // 3. Input is a Long – should be converted to a BigInteger with the same value.
        Long fromLong = 42L;
        BigInteger expectedFromLong = BigInteger.valueOf(fromLong);
        BigInteger resultFromLong = MapConversions.toBigInteger(fromLong, mockConverter);
        assertEquals("Long input should be converted to BigInteger", expectedFromLong, resultFromLong);

        // 4. Input is an Integer – should be converted to a BigInteger with the same value.
        Integer fromInt = 7;
        BigInteger expectedFromInt = BigInteger.valueOf(fromInt);
        BigInteger resultFromInt = MapConversions.toBigInteger(fromInt, mockConverter);
        assertEquals("Integer input should be converted to BigInteger", expectedFromInt, resultFromInt);

        // 5. Input is null – the method should return null rather than throwing.
        assertNull("Null input should result in null output", MapConversions.toBigInteger(null, mockConverter));
    }
}
