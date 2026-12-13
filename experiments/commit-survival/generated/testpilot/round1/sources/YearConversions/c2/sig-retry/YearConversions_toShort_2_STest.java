package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed test for {@link YearConversions#toShort(Year, Converter)}.
 *
 * The original test attempted to pass {@code Integer}, {@code Long} and {@code String}
 * directly to {@code YearConversions.toShort}, which expects a {@code Year} instance.
 * This caused a {@code ClassCastException}. The test now creates a {@code Year}
 * instance from those values before invoking the conversion method.
 */
public class YearConversions_toShort_2_STest {

    @Test
    public void testToShort() {
        // Arrange – a mock Converter (not used by the implementation but required by the signature)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – Year instance
        short fromYear = YearConversions.toShort(Year.of(2021), converter);
        assertEquals((short) 2021, fromYear);

        // Act & Assert – Integer source converted to Year first
        short fromInteger = YearConversions.toShort(Year.of(Integer.valueOf(1999)), converter);
        assertEquals((short) 1999, fromInteger);

        // Act & Assert – Long source converted to Year first
        short fromLong = YearConversions.toShort(Year.of(Long.valueOf(2010L).intValue()), converter);
        assertEquals((short) 2010, fromLong);

        // Act & Assert – String source converted to Year first
        short fromString = YearConversions.toShort(Year.of(Integer.parseInt("2005")), converter);
        assertEquals((short) 2005, fromString);

        // Act & Assert – overflow should result in an IllegalArgumentException
        // (short range is -32768..32767). The Year value itself is valid, but the
        // conversion to short should fail.
        try {
            YearConversions.toShort(Year.of(40000), converter);
            fail("Expected IllegalArgumentException for value outside short range");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }

        // Act & Assert – null input should be handled (implementation returns 0 for null)
        short fromNull = YearConversions.toShort(null, converter);
        assertEquals((short) 0, fromNull);
    }
}
