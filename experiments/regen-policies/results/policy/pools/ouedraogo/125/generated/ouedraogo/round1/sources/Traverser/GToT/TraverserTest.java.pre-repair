package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser.NodeVisit;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;

import static org.junit.Assert.*;

public class TraverserTest {

    /* --------------------------------------------------------------
     * Helper classes used in the tests
     * -------------------------------------------------------------- */
    static class Simple {
        int id;
        String name;
        Simple child;

        Simple(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    static class WithArray {
        String[] strings;
        int[] ints;

        WithArray(String[] strings, int[] ints) {
            this.strings = strings;
            this.ints = ints;
        }
    }

    static class WithCollection {
        List<Object> list = new ArrayList<>();
        Set<Object> set = new HashSet<>();
    }

    static class WithMap {
        Map<Object, Object> map = new HashMap<>();
    }

    /* --------------------------------------------------------------
     * 1.  Public API extraction (for documentation / sanity)
     * --------------------------------------------------------------
     *
     * Traverser public static methods:
     *   - void traverse(Object root, Consumer<NodeVisit> visitor, Set<Class<?>> classesToSkip)
     *   - void traverse(Object root, Visitor visitor)                     // deprecated
     *   - void traverse(Object root, Class<?>[] skip, Visitor visitor)   // deprecated
     *
     * Traverser.NodeVisit public instance methods:
     *   - Object getNode()
     *   - Map<Field, Object> getFields()
     *   - Class<?> getNodeClass()
     *
     * Traverser.Visitor (deprecated) public method:
     *   - void process(Object o)
     */

    /* --------------------------------------------------------------
     * 2.  Basic functionality tests
     * -------------------------------------------------------------- */

    @Test
    public void testBasicTraversalVisitsRootAndChild() {
        Simple root = new Simple(1, "root");
        Simple child = new Simple(2, "child");
        root.child = child;

        List<Object> visited = new ArrayList<>();
        Consumer<NodeVisit> consumer = nv -> visited.add(nv.getNode());

        Traverser.traverse(root, consumer, null);

        // Expect exactly two nodes: root and child (order: root first, then child)
        assertEquals(2, visited.size());
        assertSame(root, visited.get(0));
        assertSame(child, visited.get(1));
    }

    @Test
    public void testNodeVisitProvidesCorrectMetadata() {
        Simple root = new Simple(10, "meta");
        List<Object> visited = new ArrayList<>();

        Traverser.traverse(root, nv -> {
            visited.add(nv);
        }, null);

        assertEquals(1, visited.size());
        NodeVisit nv = (NodeVisit) visited.get(0);

        // Node object
        assertSame(root, nv.getNode());

        // Node class
        assertEquals(Simple.class, nv.getNodeClass());

        // Fields map contains all declared fields (including private if any)
        Map<Field, Object> fields = nv.getFields();
        assertNotNull(fields);
        // Verify that we have at least the three declared fields
        Set<String> fieldNames = new HashSet<>();
        for (Field f : fields.keySet()) {
            fieldNames.add(f.getName());
        }
        assertTrue(fieldNames.containsAll(Arrays.asList("id", "name", "child")));

        // Verify values
        for (Map.Entry<Field, Object> e : fields.entrySet()) {
            if (e.getKey().getName().equals("id")) {
                assertEquals(10, e.getValue());
            } else if (e.getKey().getName().equals("name")) {
                assertEquals("meta", e.getValue());
            } else if (e.getKey().getName().equals("child")) {
                assertNull(e.getValue());
            }
        }
    }

    /* --------------------------------------------------------------
     * 3.  Edge case / exception handling tests
     * -------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testTraverseNullVisitorThrows() {
        Traverser.traverse(new Object(), (Consumer<NodeVisit>) null, null);
    }

    @Test
    public void testTraverseNullRootDoesNotVisitAnything() {
        List<Object> visited = new ArrayList<>();
        Traverser.traverse(null, nv -> visited.add(nv.getNode()), null);
        assertTrue("No nodes should be visited when root is null", visited.isEmpty());
    }

    @Test
    public void testDeprecatedVisitorOverloadDelegatesCorrectly() {
        Simple root = new Simple(5, "old");
        List<Object> visited = new ArrayList<>();

        Visitor visitor = visited::add; // simple lambda implementing Visitor
        Traverser.traverse(root, visitor);

        assertEquals(1, visited.size());
        assertSame(root, visited.get(0));
    }

    @Test
    public void testDeprecatedVisitorWithSkipArrayDelegatesCorrectly() {
        Simple root = new Simple(7, "skip");
        List<Object> visited = new ArrayList<>();

        Visitor visitor = visited::add;
        Traverser.traverse(root, new Class<?>[]{String.class}, visitor);

        assertEquals(1, visited.size());
        assertSame(root, visited.get(0));
    }

    /* --------------------------------------------------------------
     * 4.  Skipping classes tests
     * -------------------------------------------------------------- */

    @Test
    public void testSkipStringClassDoesNotVisitStringObjects() {
        Simple root = new Simple(1, "rootName");
        root.child = new Simple(2, "childName");

        Set<Class<?>> skip = new HashSet<>();
        skip.add(String.class);

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(root, nv -> visited.add(nv.getNode()), skip);

        // Only Simple instances should be visited; the two String field values are skipped.
        assertEquals(2, visited.size());
        assertTrue(visited.contains(root));
        assertTrue(visited.contains(root.child));
        // Ensure that no String instance appears in the visited list
        for (Object o : visited) {
            assertFalse(o instanceof String);
        }
    }

    /* --------------------------------------------------------------
     * 5.  Array handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testPrimitiveArrayIsNotExpanded() {
        WithArray root = new WithArray(new String[]{"a", "b"}, new int[]{1, 2, 3});

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(root, nv -> visited.add(nv.getNode()), null);

        // We should only see the WithArray instance; primitive int[] is not visited,
        // and String[] elements are visited only if they are not skipped.
        assertEquals(1, visited.size());
        assertSame(root, visited.get(0));
    }

    @Test
    public void testObjectArrayElementsAreVisitedWhenNotSkipped() {
        String[] strings = new String[]{"x", "y"};
        WithArray root = new WithArray(strings, new int[]{});

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(root, nv -> visited.add(nv.getNode()), null);

        // WithArray + each distinct String element (but strings are of type String,
        // which are not skipped by default)
        assertEquals(3, visited.size());
        assertTrue(visited.contains(root));
        assertTrue(visited.contains(strings[0]));
        assertTrue(visited.contains(strings[1]));
    }

    @Test
    public void testObjectArrayElementsAreSkippedWhenClassIsSkipped() {
        String[] strings = new String[]{"skip1", "skip2"};
        WithArray root = new WithArray(strings, new int[]{});

        Set<Class<?>> skip = new HashSet<>();
        skip.add(String.class);

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(root, nv -> visited.add(nv.getNode()), skip);

        // Only the WithArray instance should be visited
        assertEquals(1, visited.size());
        assertSame(root, visited.get(0));
    }

    /* --------------------------------------------------------------
     * 6.  Collection handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testCollectionElementsAreVisited() {
        WithCollection root = new WithCollection();
        Simple s1 = new Simple(1, "c1");
        Simple s2 = new Simple(2, "c2");
        root.list.add(s1);
        root.list.add(null); // null should be ignored
        root.set.add(s2);

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(root, nv -> visited.add(nv.getNode()), null);

        // Expected nodes: root, s1, s2 (order may vary because Set order is undefined)
        assertEquals(3, visited.size());
        assertTrue(visited.contains(root));
        assertTrue(visited.contains(s1));
        assertTrue(visited.contains(s2));
    }

    @Test
    public void testCollectionWithSkippedClass() {
        WithCollection root = new WithCollection();
        root.list.add("string1");
        root.list.add("string2");

        Set<Class<?>> skip = new HashSet<>();
        skip.add(String.class);

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(root, nv -> visited.add(nv.getNode()), skip);

        // Only the WithCollection instance should be visited
        assertEquals(1, visited.size());
        assertSame(root, visited.get(0));
    }

    /* --------------------------------------------------------------
     * 7.  Map handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testMapKeysAndValuesAreVisited() {
        WithMap root = new WithMap();
        Simple key = new Simple(1, "k");
        Simple value = new Simple(2, "v");
        root.map.put(key, value);
        root.map.put("stringKey", "stringValue"); // both should be visited unless skipped

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(root, nv -> visited.add(nv.getNode()), null);

        // Expected nodes: root, key, value, "stringKey", "stringValue"
        assertEquals(5, visited.size());
        assertTrue(visited.contains(root));
        assertTrue(visited.contains(key));
        assertTrue(visited.contains(value));
        assertTrue(visited.contains("stringKey"));
        assertTrue(visited.contains("stringValue"));
    }

    @Test
    public void testMapSkippingStringClass() {
        WithMap root = new WithMap();
        Simple key = new Simple(1, "k");
        Simple value = new Simple(2, "v");
        root.map.put(key, value);
        root.map.put("stringKey", "stringValue");

        Set<Class<?>> skip = new HashSet<>();
        skip.add(String.class);

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(root, nv -> visited.add(nv.getNode()), skip);

        // Only root, key, and value should be visited; strings are skipped
        assertEquals(3, visited.size());
        assertTrue(visited.contains(root));
        assertTrue(visited.contains(key));
        assertTrue(visited.contains(value));
        assertFalse(visited.contains("stringKey"));
        assertFalse(visited.contains("stringValue"));
    }

    /* --------------------------------------------------------------
     * 8.  Cycle detection tests
     * -------------------------------------------------------------- */

    @Test
    public void testCyclicReferencesDoNotCauseInfiniteLoop() {
        Simple a = new Simple(1, "A");
        Simple b = new Simple(2, "B");
        a.child = b;
        b.child = a; // cycle

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(a, nv -> visited.add(nv.getNode()), null);

        // Both objects should be visited exactly once
        assertEquals(2, visited.size());
        assertTrue(visited.contains(a));
        assertTrue(visited.contains(b));
    }

    @Test
    public void testSelfReferencingObjectIsHandledGracefully() {
        Simple self = new Simple(1, "self");
        self.child = self; // self reference

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(self, nv -> visited.add(nv.getNode()), null);

        // Only one visit should occur
        assertEquals(1, visited.size());
        assertSame(self, visited.get(0));
    }

    /* --------------------------------------------------------------
     * 9.  Verify that fields that are inaccessible are represented
     * -------------------------------------------------------------- */

    static class PrivateFieldClass {
        private final String secret = "top-secret";
    }

    @Test
    public void testInaccessibleFieldsAreRepresentedAsPlaceholder() {
        PrivateFieldClass obj = new PrivateFieldClass();

        List<NodeVisit> visits = new ArrayList<>();
        Traverser.traverse(obj, visits::add, null);

        assertEquals(1, visits.size());
        NodeVisit nv = visits.get(0);
        Map<Field, Object> fields = nv.getFields();

        // The private field should be present and its value should be the actual value
        // (ReflectionUtils makes fields accessible; if not, we would see "<inaccessible>")
        boolean found = false;
        for (Map.Entry<Field, Object> e : fields.entrySet()) {
            if (e.getKey().getName().equals("secret")) {
                found = true;
                assertEquals("top-secret", e.getValue());
            }
        }
        assertTrue("Private field 'secret' should be present", found);
    }
}
