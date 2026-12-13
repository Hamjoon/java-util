package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;

import java.util.EnumSet;
import java.util.List;

import static org.junit.Assert.*;

public class Converter_convert_1_SDUTest {

    // Simple enum used for EnumSet conversion tests
    private enum Day { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }

    // Simple POJO used for custom‑converter tests
    private static class CustomType {
        final String value;
        CustomType(String value) { this.value = value; }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CustomType)) return false;
            return value.equals(((CustomType) o).value);
        }
        @Override public int hashCode() { return value.hashCode(); }
        @Override public String toString() { return "CustomType{" + value + '}'; }
    }

    @Test
    public void testConvert() {
        // -----------------------------------------------------------------
        // 1. Static conversion – simple built‑in conversions
        // -----------------------------------------------------------------
        Long l = Converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), l);

        int i = Converter.convert(45.0, int.class);
        assertEquals(45, i);

        // -----------------------------------------------------------------
        // 2. Null handling for object and primitive targets
        // -----------------------------------------------------------------
        Integer nullObj = Converter.convert(null, Integer.class);
        assertNull(nullObj);

        int nullPrim = Converter.convert(null, int.class);
        assertEquals(0, nullPrim);               // default value for primitive int

        // -----------------------------------------------------------------
        // 3. Instance based conversion – custom converter registration
        // -----------------------------------------------------------------
        // Converter has a no‑arg constructor; the options object is not required here.
        Converter instance = new Converter();
        instance.addConversion(String.class, CustomType.class,
                (from, conv) -> new CustomType((String) from));

        CustomType ct = instance.convert("myValue", CustomType.class);
        assertEquals(new CustomType("myValue"), ct);

        // -----------------------------------------------------------------
        // 4. EnumSet conversion from mixed array (enum, String, ordinal)
        // -----------------------------------------------------------------
        Object[] mixed = { Day.MONDAY, "TUESDAY", 3 }; // 3 -> THURSDAY (ordinal)
        @SuppressWarnings("unchecked")
        EnumSet<Day> days = (EnumSet<Day>) (Object) instance.convert(mixed, EnumSet.class);
        assertNotNull(days);
        assertEquals(3, days.size());
        assertTrue(days.contains(Day.MONDAY));
        assertTrue(days.contains(Day.TUESDAY));
        assertTrue(days.contains(Day.THURSDAY));

        // -----------------------------------------------------------------
        // 5. Collection conversion – array to List
        // -----------------------------------------------------------------
        String[] arr = {"a", "b", "c"};
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) instance.convert(arr, List.class);
        assertEquals(3, list.size());
        assertEquals("a", list.get(0));
        assertEquals("b", list.get(1));
        assertEquals("c", list.get(2));
    }
}
