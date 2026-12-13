package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_containsValue_7_STest {

    @Test
    public void testContainsValue() {
        // Basic map with primitive wrapper values
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullValue", null);

        // values that are present
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));

        // value that is not present
        assertFalse("Map should not contain value 3", map.containsValue(3));

        // handling of null values
        assertTrue("Map should contain a null value", map.containsValue(null));
        assertFalse("Map should not contain a non‑null value when only null is stored", map.containsValue("not null"));

        // sealing the map must not affect read‑only operations like containsValue
        map.seal();
        assertTrue("Sealed map should still contain value 1", map.containsValue(1));
        assertFalse("Sealed map should not contain value 99", map.containsValue(99));

        // Custom object with proper equals/hashCode
        class Foo {
            final int id;
            Foo(int id) { this.id = id; }
            @Override public boolean equals(Object o) {
                return o instanceof Foo && ((Foo) o).id == this.id;
            }
            @Override public int hashCode() {
                return Integer.hashCode(id);
            }
        }

        SealableMap<String, Foo> objMap = new SealableMap<>();
        Foo fooA = new Foo(10);
        Foo fooB = new Foo(20);
        objMap.put("a", fooA);
        objMap.put("b", fooB);

        // containsValue must use Foo.equals()
        assertTrue("Object map should contain a Foo with id 10", objMap.containsValue(new Foo(10)));
        assertFalse("Object map should not contain a Foo with id 30", objMap.containsValue(new Foo(30)));
    }
}
