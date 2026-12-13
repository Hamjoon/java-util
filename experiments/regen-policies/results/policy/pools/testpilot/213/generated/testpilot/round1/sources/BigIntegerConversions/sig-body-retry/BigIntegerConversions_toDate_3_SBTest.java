package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Date;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link BigIntegerConversions#toDate(BigInteger, Converter)}.
 *
 * The original test assumed that the {@code BigInteger} value represented
 * epoch **milliseconds**.  In reality the conversion treats the value as
 * **nanoseconds** and then creates a {@link Date} from the resulting
 * milliseconds (i.e. {@code value / 1_000_000}).  The test now reflects that
 * behaviour.
 */
public class BigIntegerConversions_toDate_3_SBTest {

    @Test
    public void testToDate() {
        // Arrange – a mock Converter (the implementation does not use it for this conversion)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Test 1 – a typical epoch‑nanosecond value
        // 1622548800000 nanoseconds = 1 622 548 800 000 ns = 1 622 548 ms ≈ 27 min 2 s after epoch
        BigInteger epochNanos = new BigInteger("1622548800000");
        // The conversion divides by 1_000_000 to obtain milliseconds
        Date expectedDate = new Date(epochNanos.longValue() / 1_000_000L);

        // Act
        Date actualDate = BigIntegerConversions.toDate(epochNanos, mockConverter);

        // Assert
        assertEquals(
                "Date should be created from the epoch nanoseconds represented by the BigInteger (converted to ms)",
                expectedDate,
                actualDate
        );

        // Test 2 – zero epoch (the Unix epoch)
        BigInteger zero = BigInteger.ZERO;
        Date expectedZero = new Date(0L);
        Date actualZero = BigIntegerConversions.toDate(zero, mockConverter);
        assertEquals("Zero BigInteger should convert to the Unix epoch Date", expectedZero, actualZero);
    }
}
