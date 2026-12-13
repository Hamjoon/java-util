package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class EnumConversions_toEnumSet_2_STest {

    // Simple enum used for the test cases
    private enum TestEnum { A, B, C }

    @Test
    public void testToEnumSet() {
        // 1. Convert from a comma‑separated String (split into a Collection first)
        List<String> stringParts = Arrays.asList("A", "B");   // equivalent to "A,B"
        EnumSet<TestEnum> fromString = EnumConversions.toEnumSet(stringParts, TestEnum.class);
        assertNotNull("Result should not be null", fromString);
        assertEquals("Should contain exactly two elements", 2, fromString.size());
        assertTrue("Should contain A", fromString.contains(TestEnum.A));
        assertTrue("Should contain B", fromString.contains(TestEnum.B));
        assertFalse("Should not contain C", fromString.contains(TestEnum.C));

        // 2. Convert from a Collection of Strings
        List<String> list = Arrays.asList("B", "C");
        EnumSet<TestEnum> fromCollection = EnumConversions.toEnumSet(list, TestEnum.class);
        assertNotNull("Result should not be null", fromCollection);
        assertEquals("Should contain exactly two elements", 2, fromCollection.size());
        assertTrue("Should contain B", fromCollection.contains(TestEnum.B));
        assertTrue("Should contain C", fromCollection.contains(TestEnum.C));
        assertFalse("Should not contain A", fromCollection.contains(TestEnum.A));

        // 3. Convert from a single Enum constant
        EnumSet<TestEnum> fromEnum = EnumConversions.toEnumSet(TestEnum.A, TestEnum.class);
        assertNotNull("Result should not be null", fromEnum);
        assertEquals("Should contain exactly one element", 1, fromEnum.size());
        assertTrue("Should contain A", fromEnum.contains(TestEnum.A));

        // 4. Convert from null – should yield an empty EnumSet (not null)
        EnumSet<TestEnum> fromNull = EnumConversions.toEnumSet(null, TestEnum.class);
        assertNotNull("Null input should return an empty EnumSet, not null", fromNull);
        assertTrue("EnumSet should be empty for null input", fromNull.isEmpty());
    }
}
