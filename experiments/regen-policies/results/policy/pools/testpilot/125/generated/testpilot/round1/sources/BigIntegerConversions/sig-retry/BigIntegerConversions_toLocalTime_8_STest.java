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
        // The implementation treats the BigInteger value as a number of nanoseconds since midnight.
        // 3,661 nanoseconds = 00:00:00.000003661
        BigInteger nanosSinceMidnight = new BigInteger("3661");
        LocalTime expected = LocalTime.ofNanoOfDay(3661L);

        // The converter is not used by the implementation, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        LocalTime actual = BigIntegerConversions.toLocalTime(nanosSinceMidnight, mockConverter);

        assertEquals("The LocalTime conversion from BigInteger nanoseconds should match the expected time",
                     expected, actual);
    }
}
