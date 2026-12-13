package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class EnumConversions_toEnumSet_2_SBTest {

    // Simple enum used for testing
    private enum TestEnum { A, B, C }

    @Test
    public void testToEnumSet() {
        // ----- happy path: Collection input -----
        List<TestEnum> list = Arrays.asList(TestEnum.A, TestEnum.C);
        EnumSet<TestEnum> fromList = EnumConversions.toEnumSet(list, TestEnum.class);
        assertEquals(EnumSet.of(TestEnum.A, TestEnum.C), fromList);

        // ----- happy path: Array input -----
        TestEnum[] array = new TestEnum[] { TestEnum.B };
        EnumSet<TestEnum> fromArray = EnumConversions.toEnumSet(array, TestEnum.class);
        assertEquals(EnumSet.of(TestEnum.B), fromArray);

        // ----- error: target type not an enum -----
        try {
            EnumConversions.toEnumSet(list, String.class);
            fail("Expected IllegalArgumentException for non‑enum target type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be an Enum"));
        }

        // ----- error: source not a Collection nor an Array -----
        try {
            EnumConversions.toEnumSet("not a collection", TestEnum.class);
            fail("Expected IllegalArgumentException for invalid source type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Source must be a Collection or Array"));
        }
    }
}
