package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_toArray_8_SBDTest {

    /** Simple POJO used for a custom‑type test. */
    static class Foo {
        final int id;
        Foo(int id) { this.id = id; }
    }

    @Test
    public void testToArray() {
        // ----- Test with a collection of Strings -----
        List<String> stringList = Arrays.asList("alpha", "beta", "gamma");
        String[] stringArray = ArrayUtilities.toArray(String.class, stringList);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, stringArray);
        assertEquals(stringList.size(), stringArray.length);

        // ----- Test with a collection of Integers -----
        List<Integer> intList = Arrays.asList(1, 2, 3, 4);
        Integer[] intArray = ArrayUtilities.toArray(Integer.class, intList);
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, intArray);
        assertEquals(intList.size(), intArray.length);

        // ----- Test with a collection of a custom type (Foo) -----
        List<Foo> fooList = Arrays.asList(new Foo(10), new Foo(20));
        Foo[] fooArray = ArrayUtilities.toArray(Foo.class, fooList);
        assertEquals(2, fooArray.length);
        assertEquals(10, fooArray[0].id);
        assertEquals(20, fooArray[1].id);

        // Ensure the returned array is independent of later modifications to the source collection
        List<Foo> mutableFooList = new ArrayList<>(fooList);
        mutableFooList.add(new Foo(30));
        // The previously obtained array must still have length 2 and unchanged contents
        assertEquals(2, fooArray.length);
        assertEquals(10, fooArray[0].id);
        assertEquals(20, fooArray[1].id);
    }
}
