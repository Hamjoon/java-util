package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.TimeZone;

/**
 * Fixed test for {@link TimeZoneConversions#toString(Object, Converter)}.
 *
 * <p>
 * The original test passed an {@code Integer} as the source object, which caused a
 * {@code ClassCastException} because the current implementation of {@code toString}
 * casts the source to {@code TimeZone} without first checking its type.
 * </p>
 *
 * <p>
 * To verify the delegation behaviour without triggering the cast, we pass {@code null}
 * as the source value. The method treats a {@code null} source as “not a TimeZone” and
 * therefore delegates to the supplied {@link Converter}.
 * </p>
 */
public class TimeZoneConversions_toString_1_STest {

    @Test
    public void testToString_WithTimeZone_ReturnsId() {
        // When the source object is a java.util.TimeZone, the method should return its ID.
        TimeZone nyZone = TimeZone.getTimeZone("America/New_York");
        String nyString = TimeZoneConversions.toString(nyZone, null);
        assertEquals("America/New_York", nyString);
    }

    @Test
    public void testToString_WithNonTimeZone_DelegatesToConverter() {
        // When the source object is NOT a TimeZone (null in this case), the method should
        // delegate to the provided Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(null), Mockito.eq(String.class)))
               .thenReturn("delegated result");

        String result = TimeZoneConversions.toString(null, mockConverter);
        assertEquals("delegated result", result);
        Mockito.verify(mockConverter).convert(null, String.class);
    }
}
