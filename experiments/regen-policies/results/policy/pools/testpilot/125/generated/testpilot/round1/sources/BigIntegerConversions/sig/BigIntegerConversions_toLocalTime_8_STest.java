package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.LocalTime;
import org.mockito.Mockito;

/**
 * Tests for {@link BigIntegerConversions#toLocalTime(Object, Converter)}.
 */
public class BigIntegerConversions_toLocalTime_8_STest {

    @Test
    public void testToLocalTime() {
        // 1 hour, 1 minute, 1 second = 3661 seconds since midnight
        BigInteger secondsSinceMidnight = new BigInteger("3661");
        LocalTime expected = LocalTime.of(1, 1, 1);

        // The converter is not used by the implementation, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        LocalTime actual = BigIntegerConversions.toLocalTime(secondsSinceMidnight, mockConverter);

        assertEquals("The LocalTime conversion from BigInteger seconds should match the expected time",
                     expected, actual);
    }
}
