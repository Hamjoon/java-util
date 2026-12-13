package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class NumberConversions_toAtomicInteger_18_SBTest {

    @Test
    public void testToAtomicIntegerFromInteger() {
        // Direct conversion of an Integer (no Converter needed)
        AtomicInteger fromInt = NumberConversions.toAtomicInteger(7, null);
        assertEquals("AtomicInteger should contain the same int value", 7, fromInt.get());
    }

    @Test
    public void testToAtomicIntegerFromNull() {
        // Null input should result in an AtomicInteger with value 0 (default int conversion)
        AtomicInteger fromNull = NumberConversions.toAtomicInteger(null, null);
        assertEquals("AtomicInteger from null should be 0", 0, fromNull.get());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicIntegerWithStringThrowsClassCastException() {
        // The current implementation casts the source to Number before checking its type,
        // so passing a String results in a ClassCastException.
        NumberConversions.toAtomicInteger("123", null);
    }
}
