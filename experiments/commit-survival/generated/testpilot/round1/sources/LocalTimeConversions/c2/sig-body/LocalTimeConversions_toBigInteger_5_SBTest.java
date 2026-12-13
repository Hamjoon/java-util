package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.math.BigInteger;

/**
 * Tests for {@link LocalTimeConversions#toBigInteger(Object, Converter)}.
 */
public class LocalTimeConversions_toBigInteger_5_SBTest {

    @Test
    public void testToBigInteger() {
        // Normal conversion – a LocalTime should be converted to the number of nanoseconds
        // since the start of the day, wrapped in a BigInteger.
        LocalTime lt = LocalTime.of(12, 34, 56, 789_123_456);
        BigInteger expected = BigInteger.valueOf(lt.toNanoOfDay());

        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger actual = LocalTimeConversions.toBigInteger(lt, mockConverter);

        assertEquals("BigInteger conversion of LocalTime is incorrect", expected, actual);

        // Passing an object that is not a LocalTime should result in a ClassCastException.
        try {
            LocalTimeConversions.toBigInteger("not a time", mockConverter);
            fail("Expected ClassCastException when converting a non‑LocalTime object");
        } catch (ClassCastException ignored) {
            // Expected path
        }

        // Passing null should result in a NullPointerException because the method
        // dereferences the casted LocalTime.
        try {
            LocalTimeConversions.toBigInteger(null, mockConverter);
            fail("Expected NullPointerException when converting a null value");
        } catch (NullPointerException ignored) {
            // Expected path
        }
    }
}
