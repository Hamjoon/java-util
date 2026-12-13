package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Converter_convert_1_SDTest {

    // Simple enum used for conversion testing
    private enum TestEnum { VALUE1, VALUE2 }

    @Test
    public void testConvert() {
        // Obtain a Converter instance via the public factory method
        Converter converter = Converter.getInstance();

        // 1. Integer → String
        String fromInt = converter.convert(123, String.class);
        assertEquals("123", fromInt);

        // 2. String → Integer
        Integer fromString = converter.convert("456", Integer.class);
        assertEquals(Integer.valueOf(456), fromString);

        // 3. String → Boolean
        Boolean fromBool = converter.convert("true", Boolean.class);
        assertTrue(fromBool);

        // 4. Null handling – should return null for any target type
        Object fromNull = converter.convert(null, Object.class);
        assertNull(fromNull);

        // 5. Collection conversion – List → Set (duplicates removed)
        List<Integer> list = Arrays.asList(1, 2, 2, 3);
        Set<Integer> set = converter.convert(list, Set.class);
        assertEquals(new HashSet<>(Arrays.asList(1, 2, 3)), set);

        // 6. Enum conversion – String → Enum
        TestEnum fromEnum = converter.convert("VALUE1", TestEnum.class);
        assertEquals(TestEnum.VALUE1, fromEnum);
    }
}
