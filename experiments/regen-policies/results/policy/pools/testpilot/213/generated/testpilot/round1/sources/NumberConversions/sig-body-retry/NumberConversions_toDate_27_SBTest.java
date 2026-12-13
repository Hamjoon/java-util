package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Date;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDate(Object, Converter)}.
 */
public class NumberConversions_toDate_27_SBTest {

    @Test
    public void testToDate() {
        // ------------------------------------------------------------
        // 1️⃣ Verify that the supplied Converter is consulted.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the converter is asked to convert anything to Long, return a fixed epoch value.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class))).thenReturn(123456789L);

        // The actual value we pass is irrelevant because the mock ignores it.
        Date fromConverter = NumberConversions.toDate("ignored‑value", mockConverter);

        assertNotNull("Resulting Date must not be null", fromConverter);
        assertEquals("Date should reflect the long value supplied by the mock converter",
                     123456789L, fromConverter.getTime());

        // ------------------------------------------------------------
        // 2️⃣ Verify the normal path when the object can be interpreted as a number
        //    without needing a custom Converter (null converter is allowed).
        // ------------------------------------------------------------
        // NumberConversions should be able to handle a Long directly.
        Long epoch = 987654321L;
        Date direct = NumberConversions.toDate(epoch, null);

        assertNotNull("Direct conversion result must not be null", direct);
        assertEquals("Date should be created from the supplied long value",
                     epoch.longValue(), direct.getTime());

        // ------------------------------------------------------------
        // 3️⃣ Additional sanity check using a numeric String (requires a Converter).
        // ------------------------------------------------------------
        Converter stringConverter = Mockito.mock(Converter.class);
        Mockito.when(stringConverter.convert(Mockito.any(), Mockito.eq(Long.class))).thenReturn(5555L);

        Date fromString = NumberConversions.toDate("5555", stringConverter);
        assertNotNull("String conversion result must not be null", fromString);
        assertThat("String \"5555\" should be parsed to a Date with matching epoch",
                   fromString.getTime(), is(5555L));
    }
}
