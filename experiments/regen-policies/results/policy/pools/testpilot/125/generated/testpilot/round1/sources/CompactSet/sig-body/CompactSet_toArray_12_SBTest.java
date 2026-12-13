package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class CompactSet_toArray_12_SBTest {

    @Test
    public void testToArray() {
        // Arrange – create a set with a few distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act – obtain the array representation
        Object[] firstArray = set.toArray();

        // Assert – array length matches set size
        assertEquals("Array length should equal set size", 3, firstArray.length);

        // Assert – array contains exactly the elements that were added (order is not important)
        List<Object> asList = Arrays.asList(firstArray);
        assertTrue("Array should contain 'alpha'", asList.contains("alpha"));
        assertTrue("Array should contain 'beta'",  asList.contains("beta"));
        assertTrue("Array should contain 'gamma'", asList.contains("gamma"));
        assertEquals("Array should contain exactly three distinct elements",
                     3, asList.stream().distinct().count());

        // Assert – each call returns a fresh array instance
        Object[] secondArray = set.toArray();
        assertNotSame("Each call to toArray should return a new array instance", firstArray, secondArray);

        // Assert – mutating the returned array does not affect the original set
        firstArray[0] = "tampered";
        assertFalse("Set should not contain the mutated value", set.contains("tampered"));
        assertTrue("Original element must still be present after array mutation", set.contains("alpha"));
    }
}
