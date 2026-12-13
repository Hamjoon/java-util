package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.math.BigInteger;

public class DateConversions_toBigInteger_14_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: a known Date instance (epoch milliseconds = 123456789)
        Date date = new Date(123456789L);

        // Act: invoke the method under test
        BigInteger actual = DateConversions.toBigInteger(date, null);

        // Assert: the result must be identical to the result produced by InstantConversions
        // when the same instant is supplied.
        BigInteger expected = InstantConversions.toBigInteger(date.toInstant(), null);
        assertEquals("BigInteger conversion of Date should match InstantConversions result", expected, actual);
    }
}
