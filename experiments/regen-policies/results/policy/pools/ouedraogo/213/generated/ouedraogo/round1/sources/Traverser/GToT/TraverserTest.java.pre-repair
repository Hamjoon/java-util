package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser.NodeVisit;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TraverserTest {

    /* -------------------------------------------------
     * Helper POJO classes used in many tests
     * ------------------------------------------------- */
    static class Simple {
        String name;
        int value;

        Simple(String name, int value) {
            this.name = name;
            this.value = value;
        }
    }

    static class NodeA {
        NodeB b;
        String label;

        NodeA(NodeB b, String label) {
            this.b = b;
            this.label = label;
        }
    }

    static class NodeB {
        NodeA a;
        List<String> list;

        NodeB(NodeA a, List<String> list) {
            this.a = a;
            this.list = list;
        }
    }

    static class Cycle {
        Cycle next;
    }

    /* -------------------------------------------------
     * 1. Tests for Traverser.NodeVisit public API
     * ------------------------------------------------- */

    @Test
    public void testNodeVisitGettersAndImmutability() throws Exception {
        Simple simple = new Simple("test", 42);
        Field nameField = Simple.class.getDeclaredField("name");
        Field valueField = Simple.class.getDeclaredField("value");
        Map<Field, Object> fieldMap = new HashMap<>();
        fieldMap.put(nameField, simple.name);
        fieldMap.put(valueField, simple.value);

        NodeVisit visit = new NodeVisit(simple, fieldMap);

        // verify node getter
        assertSame(simple, visit.getNode());

        // verify class getter
        assertEquals(Simple.class, visit.getNodeClass());

        // verify fields map is unmodifiable and contains expected entries
        Map<Field, Object> fields = visit.getFields();
        assertEquals(2, fields.size());
        assertThat(fields, hasEntry(is(nameField), (Object) "test"));
        assertThat(fields, hasEntry(is(valueField), (Object) 42));

        // attempt to modify should throw UnsupportedOperationException
        try {
            fields.put(nameField, "changed");
            fail("Expected UnsupportedOperationException when modifying fields map");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    /* -------------------------------------------------
     * 2. Tests for the modern API: traverse(Object, Consumer<NodeVisit>, Set<Class<?>>)
     * ------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testTraverseModern_nullVisitor_throws() {
        Traverser.traverse(new Object(), null, null);
    }

    @Test
    public void testTraverseModern_nullRoot_noVisit() {
        final List<Object> visited = new ArrayList<>();
        Consumer<NodeVisit> consumer = visit -> visited.add(visit.getNode());

        Traverser.traverse(null, consumer, null);
        assertTrue("Visitor must not be called for null root", visited.isEmpty());
    }

    @Test
    public void testTraverseModern_simpleObject_visitsRootOnly() {
        Simple root = new Simple("root", 1);
        List<Object> visited = new ArrayList<>();
        Traverser.traverse(root, visit -> visited.add(visit.getNode()), null);

        assertEquals(1, visited.size());
        assertSame(root, visited.get(0));
    }

    @Test
    public void testTraverseModern_visitsObjectGraphIncludingCollectionsAndMaps() {
        Simple leaf1 = new Simple("leaf1", 10);
        Simple leaf2 = new Simple("leaf2", 20);
        List<Simple> list = Arrays.asList(leaf1, leaf2);
        Map<String, Simple> map = new HashMap<>();
        map.put("first", leaf1);
        map.put("second", leaf2);
        Simple root = new Simple("root", 0);

        // create a container object that holds the list, map and root
        class Container {
            Simple root;
            List<Simple> list;
            Map<String, Simple> map;

            Container(Simple root, List<Simple> list, Map<String, Simple> map) {
                this.root = root;
                this.list = list;
                this.map = map;
            }
        }
        Container container = new Container(root, list, map);

        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Traverser.traverse(container, visit -> visited.add(visit.getNode()), null);

        // Expected visited nodes: container, root, leaf1, leaf2, list, map, map keys (String), map values (leaf1, leaf2)
        // Strings are not skipped, so they should also be visited.
        assertThat(visited, hasItems(container, root, leaf1, leaf2, list, map));
        // Verify that the two String keys are visited
        assertTrue(visited.contains("first"));
        assertTrue(visited.contains("second"));
        // Total count should be 9 (container, root, leaf1, leaf2, list, map, "first", "second", plus possible internal map entry objects)
        assertEquals(9, visited.size());
    }

    @Test
    public void testTraverseModern_skipSpecifiedClasses() {
        Simple root = new Simple("root", 0);
        Simple child = new Simple("child", 1);
        root.name = "root"; // keep reference
        // create a wrapper that holds a String (which we will skip) and an object
        class Wrapper {
            String ignored;
            Simple payload;

            Wrapper(String ignored, Simple payload) {
                this.ignored = ignored;
                this.payload = payload;
            }
        }
        Wrapper wrapper = new Wrapper("skipMe", child);

        Set<Class<?>> skip = new HashSet<>();
        skip.add(String.class); // skip all strings

        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Traverser.traverse(wrapper, visit -> visited.add(visit.getNode()), skip);

        // String "skipMe" must not be visited
        assertFalse(visited.contains("skipMe"));
        // The wrapper and its Simple payload must be visited
        assertTrue(visited.contains(wrapper));
        assertTrue(visited.contains(child));
    }

    @Test
    public void testTraverseModern_arrayProcessing_nonPrimitive() {
        Simple s1 = new Simple("a", 1);
        Simple s2 = new Simple("b", 2);
        Simple[] array = new Simple[]{s1, null, s2};

        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Traverser.traverse(array, visit -> visited.add(visit.getNode()), null);

        // array object itself, plus the two non‑null elements
        assertTrue(visited.contains(array));
        assertTrue(visited.contains(s1));
        assertTrue(visited.contains(s2));
        // null element is ignored
        assertEquals(3, visited.size());
    }

    @Test
    public void testTraverseModern_arrayProcessing_primitive() {
        int[] primitives = new int[]{1, 2, 3};

        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Traverser.traverse(primitives, visit -> visited.add(visit.getNode()), null);

        // Primitive arrays are visited but their elements are not traversed
        assertTrue(visited.contains(primitives));
        assertEquals(1, visited.size());
    }

    @Test
    public void testTraverseModern_collectionProcessing() {
        Simple s1 = new Simple("c1", 1);
        Simple s2 = new Simple("c2", 2);
        List<Simple> list = new ArrayList<>(Arrays.asList(s1, null, s2));

        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Traverser.traverse(list, visit -> visited.add(visit.getNode()), null);

        // List object + the two non‑null elements
        assertTrue(visited.contains(list));
        assertTrue(visited.contains(s1));
        assertTrue(visited.contains(s2));
        assertEquals(3, visited.size());
    }

    @Test
    public void testTraverseModern_mapProcessing() {
        Simple key1 = new Simple("k1", 1);
        Simple val1 = new Simple("v1", 10);
        Simple key2 = new Simple("k2", 2);
        Simple val2 = new Simple("v2", 20);
        Map<Simple, Simple> map = new HashMap<>();
        map.put(key1, val1);
        map.put(key2, null); // null value should be ignored

        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Traverser.traverse(map, visit -> visited.add(visit.getNode()), null);

        // map object, both keys, both non‑null values
        assertTrue(visited.contains(map));
        assertTrue(visited.contains(key1));
        assertTrue(visited.contains(key2));
        assertTrue(visited.contains(val1));
        // null value not visited
        assertEquals(5, visited.size());
    }

    @Test
    public void testTraverseModern_cycleDetection() {
        Cycle c1 = new Cycle();
        Cycle c2 = new Cycle();
        c1.next = c2;
        c2.next = c1; // creates a cycle

        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Traverser.traverse(c1, visit -> visited.add(visit.getNode()), null);

        // Both objects should be visited exactly once, the traversal must terminate
        assertTrue(visited.contains(c1));
        assertTrue(visited.contains(c2));
        assertEquals(2, visited.size());
    }

    /* -------------------------------------------------
     * 3. Tests for the legacy API overloads (deprecated)
     * ------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testLegacyTraverse_nullVisitor_throws() {
        Traverser.traverse(new Object(), (Visitor) null);
    }

    @Test
    public void testLegacyTraverse_visitsAllNodes() {
        Simple root = new Simple("root", 0);
        Simple child = new Simple("child", 1);
        root.name = child.name; // just to have a reference

        List<Object> visited = new ArrayList<>();
        Visitor v = visited::add;

        Traverser.traverse(root, v);
        // Visitor receives only the node objects (no NodeVisit wrapper)
        assertEquals(1, visited.size());
        assertSame(root, visited.get(0));
    }

    @Test
    public void testLegacyTraverse_withSkipArray() {
        Simple root = new Simple("root", 0);
        Simple child = new Simple("child", 1);
        root.name = "skipMe";

        Visitor v = visited -> {
            // do nothing – we only care that no exception is thrown
        };

        // Skip String.class via the array overload
        Traverser.traverse(root, new Class<?>[]{String.class}, v);
        // No explicit assertions; test passes if no IllegalArgumentException is thrown
    }

    /* -------------------------------------------------
     * 4. Additional edge‑case tests
     * ------------------------------------------------- */

    @Test
    public void testTraverseModern_multipleSkipClasses_hierarchy() {
        class Base {}
        class Derived extends Base {}

        Derived derived = new Derived();
        Base base = new Base();

        class Container {
            Base baseField;
            Derived derivedField;
            Container(Base b, Derived d) {
                this.baseField = b;
                this.derivedField = d;
            }
        }
        Container container = new Container(base, derived);

        // Skip Base should also skip Derived because it is assignable to Base
        Set<Class<?>> skip = new HashSet<>();
        skip.add(Base.class);

        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Traverser.traverse(container, visit -> visited.add(visit.getNode()), skip);

        assertTrue(visited.contains(container));
        // Both fields should be skipped
        assertFalse(visited.contains(base));
        assertFalse(visited.contains(derived));
    }

    @Test
    public void testTraverseModern_nullClassesToSkip_isHandledGracefully() {
        Simple root = new Simple("root", 0);
        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Traverser.traverse(root, visit -> visited.add(visit.getNode()), null);
        assertTrue(visited.contains(root));
    }

    @Test
    public void testTraverseModern_nullElementsInCollectionAndMapAreIgnored() {
        Simple s = new Simple("s", 1);
        List<Object> list = new ArrayList<>(Arrays.asList(s, null));
        Map<Object, Object> map = new HashMap<>();
        map.put(null, s);
        map.put(s, null);

        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Traverser.traverse(list, visit -> visited.add(visit.getNode()), null);
        Traverser.traverse(map, visit -> visited.add(visit.getNode()), null);

        // s must be visited, but nulls must not cause extra entries
        assertTrue(visited.contains(s));
        // list and map themselves are also visited
        assertTrue(visited.contains(list));
        assertTrue(visited.contains(map));
        assertEquals(3, visited.size());
    }
}
