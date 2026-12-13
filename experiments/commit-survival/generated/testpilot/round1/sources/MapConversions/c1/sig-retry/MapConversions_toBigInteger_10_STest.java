package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;

import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toBigInteger(Object, Converter)}.
 *
 * The {@code MapConversions.toBigInteger} method expects its first argument to be a {@code Map}
 * that contains the value to be converted under the key {@code "value"}.  The original test
 * passed raw values directly, which caused a {@code ClassCastException} because the method
 * attempted to cast the argument to a {@code Map}.  This fixed test wraps each test value in a
 * {@link CompactLinkedMap} with the required key, allowing the conversion logic to be exercised
 * correctly.
 */
public class MapConversions_toBigInteger_10_STest {

    private static final String KEY = "value";

    @Test
    public void testToBigInteger() {
        // Create a mock Converter – the implementation of toBigInteger should not need it for the
        // simple cases we are exercising, but we provide it to avoid NPEs if the method checks for null.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Input is already a BigInteger – should be returned unchanged (or equal).
        BigInteger fromBigInt = BigInteger.valueOf(12345L);
        CompactLinkedMap mapFromBigInt = new CompactLinkedMap();
        mapFromBigInt.put(KEY, fromBigInt);
        BigInteger resultFromBigInt = MapConversions.toBigInteger(mapFromBigInt, mockConverter);
        assertEquals("BigInteger input should be returned unchanged", fromBigInt, resultFromBigInt);

        // 2. Input is a numeric String – should be parsed to a BigInteger.
        String numericString = "67890";
        CompactLinkedMap mapFromString = new CompactLinkedMap();
        mapFromString.put(KEY, numericString);
        BigInteger expectedFromString = new BigInteger(numericString);
        BigInteger resultFromString = MapConversions.toBigInteger(mapFromString, mockConverter);
        assertEquals("String numeric input should be parsed to BigInteger", expectedFromString, resultFromString);

        // 3. Input is a Long – should be converted to a BigInteger with the same value.
        Long fromLong = 42L;
        CompactLinkedMap mapFromLong = new CompactLinkedMap();
        mapFromLong.put(KEY, fromLong);
        BigInteger expectedFromLong = BigInteger.valueOf(fromLong);
        BigInteger resultFromLong = MapConversions.toBigInteger(mapFromLong, mockConverter);
        assertEquals("Long input should be converted to BigInteger", expectedFromLong, resultFromLong);

        // 4. Input is an Integer – should be converted to a BigInteger with the same value.
        Integer fromInt = 7;
        CompactLinkedMap mapFromInt = new CompactLinkedMap();
        mapFromInt.put(KEY, fromInt);
        BigInteger expectedFromInt = BigInteger.valueOf(fromInt);
        BigInteger resultFromInt = MapConversions.toBigInteger(mapFromInt, mockConverter);
        assertEquals("Integer input should be converted to BigInteger", expectedFromInt, resultFromInt);

        // 5. Input is null – the method should return null rather than throwing.
        assertNull("Null input should result in null output", MapConversions.toBigInteger(null, mockConverter));
    }
}
