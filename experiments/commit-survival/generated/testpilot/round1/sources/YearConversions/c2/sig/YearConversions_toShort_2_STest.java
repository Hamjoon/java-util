package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class YearConversions_toShort_2_STest {

    @Test
    public void testToShort() {
        // Arrange – a mock Converter (not used by the implementation but required by the signature)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – various supported source types
        short fromYear = YearConversions.toShort(Year.of(2021), converter);
        assertEquals((short) 2021, fromYear);

        short fromInteger = YearConversions.toShort(Integer.valueOf(1999), converter);
        assertEquals((short) 1999, fromInteger);

        short fromLong = YearConversions.toShort(Long.valueOf(2010L), converter);
        assertEquals((short) 2010, fromLong);

        short fromString = YearConversions.toShort("2005", converter);
        assertEquals((short) 2005, fromString);

        // Act & Assert – overflow should result in an IllegalArgumentException (short range is -32768..32767)
        try {
            YearConversions.toShort(Integer.valueOf(40000), converter);
            fail("Expected IllegalArgumentException for value outside short range");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }

        // Act & Assert – null input should also be handled (implementation returns 0 for null)
        short fromNull = YearConversions.toShort(null, converter);
        assertEquals((short) 0, fromNull);
    }
}
