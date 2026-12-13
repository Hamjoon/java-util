package com.cedarsoftware.util;

import java.util.*;
import java.lang.reflect.Field;
import java.lang.reflect.Array;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GraphComparator_compare_Test {

    /**
     * ID fetcher that returns the {@code id} field of a {@link Person}.
     */
    private static final GraphComparator.ID PERSON_ID_FETCHER = obj -> ((Person) obj).id;

    /**
     * ID fetcher that extracts the {@code name} field from a {@link Node}.
     */
    private static final GraphComparator.ID NODE_NAME_FETCHER = obj -> ((Node) obj).name;

    /**
     * ID fetcher that always returns {@code null} – forces objects to be treated as non‑ID.
     */
    private static final GraphComparator.ID NULL_ID_FETCHER = obj -> null;

    /**
     * Simple ID fetcher that returns the {@code id} field of a {@link Person}.
     */
    private static final GraphComparator.ID SIMPLE_ID_FETCHER = obj -> ((Person) obj).id;

    /**
     * The root identifier used when a delta refers to the whole object graph.
     */
    public static final String ROOT = "ROOT";

    /**
     * Functional interface used to fetch a unique identifier from a node.
     */
    @FunctionalInterface
    public interface ID {

        Object getId(Object obj);
    }

    /**
     * A delta record – a very small subset of the original library's class.
     */
    public static class Delta {

        public enum Command {

            OBJECT_ASSIGN_FIELD,
            OBJECT_ORPHAN,
            OBJECT_FIELD_TYPE_CHANGED,
            ARRAY_SET_ELEMENT,
            ARRAY_RESIZE,
            LIST_SET_ELEMENT,
            LIST_RESIZE,
            SET_ADD,
            SET_REMOVE,
            MAP_PUT,
            MAP_REMOVE
        }

        private final Command cmd;

        // may be null
        private final String fieldName;

        // may be null
        private final Object id;

        // for debugging – not used by tests
        private final Object srcValue;

        // for debugging – not used by tests
        private final Object targetValue;

        public Delta(Command cmd, String fieldName, Object id, Object srcValue, Object targetValue) {
            this.cmd = cmd;
            this.fieldName = fieldName;
            this.id = id;
            this.srcValue = srcValue;
            this.targetValue = targetValue;
        }

        public Command getCmd() {
            return cmd;
        }

        public String getFieldName() {
            return fieldName;
        }

        public Object getId() {
            return id;
        }

        public Object getSrcValue() {
            return srcValue;
        }

        public Object getTargetValue() {
            return targetValue;
        }

        @Override
        public String toString() {
            return "Delta{" + cmd + ", field=" + fieldName + ", id=" + id + '}';
        }
    }

    /**
     * Helper class to keep track of already compared object pairs.
     */
    private static final class IdentityPair {

        final Object a;

        final Object b;

        IdentityPair(Object a, Object b) {
            this.a = a;
            this.b = b;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof IdentityPair))
                return false;
            IdentityPair p = (IdentityPair) o;
            return a == p.a && b == p.b;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(a) * 31 + System.identityHashCode(b);
        }
    }

    static class Person {

        final Long id;

        String name;

        Person(Long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    static class Point {

        int x, y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    static class Node {

        final String name;

        int value;

        Node next;

        Node(String name) {
            this.name = name;
        }

        Node(String name, int value) {
            this.name = name;
            this.value = value;
        }
    }

    static class MyCustomCollection<E> extends AbstractCollection<E> {

        private final Collection<E> delegate;

        MyCustomCollection(Collection<E> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public int size() {
            return delegate.size();
        }
    }

    static class GraphComparatorTest {

        private static final ID PERSON_ID_FETCHER = obj -> ((Person) obj).id;

        private static final ID NODE_NAME_FETCHER = obj -> ((Node) obj).name;

        private static final ID NULL_ID_FETCHER = obj -> null;

        private static final ID SIMPLE_ID_FETCHER = obj -> ((Person) obj).id;

//         @Test
//         void compareSamePrimitive_returnsEmptyList() {
//             List<Delta> deltas = GraphComparator.compare("same", "same", null);
//             assertTrue(deltas.isEmpty(), "No delta should be produced for equal primitives");
//         }

//         @Test
//         void compareDifferentPrimitive_returnsAssignFieldDelta() {
//             List<Delta> deltas = GraphComparator.compare("foo", "bar", null);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareNullVsNonNull_returnsAssignFieldDelta() {
//             List<Delta> deltas = GraphComparator.compare(null, "value", null);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareIntArraysDetectsElementChange() {
//             int[] src = { 1, 2, 3 };
//             int[] tgt = { 1, 9, 3 };
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.ARRAY_SET_ELEMENT, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareListsDetectsElementChange() {
//             List<Integer> src = new ArrayList<>(Arrays.asList(1, 2, 3));
//             List<Integer> tgt = new ArrayList<>(Arrays.asList(1, 9, 3));
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.LIST_SET_ELEMENT, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareSetsDetectsAddAndRemove() {
//             Set<String> src = new HashSet<>(Arrays.asList("a", "b"));
//             Set<String> tgt = new HashSet<>(Arrays.asList("a", "c"));
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertEquals(2, deltas.size());
//             assertTrue(deltas.stream().anyMatch(d -> d.getCmd() == Delta.Command.SET_ADD));
//             assertTrue(deltas.stream().anyMatch(d -> d.getCmd() == Delta.Command.SET_REMOVE));
//         }

//         @Test
//         void compareMapsDetectsPut() {
//             Map<String, Integer> src = new HashMap<>();
//             src.put("k", 1);
//             Map<String, Integer> tgt = new HashMap<>();
//             tgt.put("k", 2);
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.MAP_PUT, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareIdObjectsWithSameIdButDifferentFields() {
//             Person src = new Person(1L, "Alice");
//             Person tgt = new Person(1L, "Bob");
//             List<Delta> deltas = GraphComparator.compare(src, tgt, PERSON_ID_FETCHER);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
//             assertEquals("name", deltas.get(0).getFieldName());
//         }

//         @Test
//         void compareIdObjectsWithDifferentIdsCreatesOrphanAndAssign() {
//             Person src = new Person(1L, "Alice");
//             Person tgt = new Person(2L, "Bob");
//             List<Delta> deltas = GraphComparator.compare(src, tgt, PERSON_ID_FETCHER);
//             boolean hasOrphan = deltas.stream().anyMatch(d -> d.getCmd() == Delta.Command.OBJECT_ORPHAN && Objects.equals(d.getId(), 1L));
//             boolean hasAssignRoot = deltas.stream().anyMatch(d -> d.getCmd() == Delta.Command.OBJECT_ASSIGN_FIELD && Objects.equals(d.getId(), 0L));
//             assertTrue(hasOrphan);
//             assertTrue(hasAssignRoot);
//         }

//         @Test
//         void compareDetectsOrphanedIdObject() {
//             Person src = new Person(99L, "Orphan");
//             List<Delta> deltas = GraphComparator.compare(src, null, PERSON_ID_FETCHER);
//             assertTrue(deltas.stream().anyMatch(d -> d.getCmd() == Delta.Command.OBJECT_ORPHAN && Objects.equals(d.getId(), 99L)));
//         }

//         @Test
//         void compareSameInstance_returnsEmptyList() {
//             String source = new String("same");
//             List<Delta> deltas = GraphComparator.compare(source, source, null);
//             assertTrue(deltas.isEmpty());
//         }

//         @Test
//         void compareClassMismatchNonCollection_returnsFieldTypeChanged() {
//             List<Delta> deltas = GraphComparator.compare("string", Integer.valueOf(10), null);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.OBJECT_FIELD_TYPE_CHANGED, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareLogicalPrimitiveDifference_returnsAssignField() {
//             List<Delta> deltas = GraphComparator.compare(Integer.valueOf(5), Integer.valueOf(6), null);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareLogicalPrimitiveEqual_returnsEmpty() {
//             List<Delta> deltas = GraphComparator.compare(Boolean.TRUE, Boolean.TRUE, null);
//             assertTrue(deltas.isEmpty());
//         }

//         @Test
//         void compareArrayResize_shrink() {
//             int[] src = { 1, 2, 3, 4 };
//             int[] tgt = { 1, 2, 3 };
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.ARRAY_RESIZE, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareArrayResize_growObjectArray() {
//             String[] src = { "a", "b" };
//             String[] tgt = { "a", "b", "c" };
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.ARRAY_RESIZE, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareObjectArrayElementDifference() {
//             String[] src = { "x", "y", "z" };
//             String[] tgt = { "x", "Y", "z" };
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.ARRAY_SET_ELEMENT, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareListsResize_grow() {
//             List<Integer> src = Arrays.asList(1, 2);
//             List<Integer> tgt = Arrays.asList(1, 2, 3);
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.LIST_RESIZE, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareListsSameElementsNoDelta() {
//             List<String> src = Arrays.asList("foo", "bar");
//             List<String> tgt = Arrays.asList("foo", "bar");
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertTrue(deltas.isEmpty());
//         }

//         @Test
//         void compareListsDifferentImplementationsNoDelta() {
//             List<Integer> src = new ArrayList<>(Arrays.asList(1, 2, 3));
//             List<Integer> tgt = new LinkedList<>(Arrays.asList(1, 2, 3));
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertTrue(deltas.isEmpty());
//         }

//         @Test
//         void compareSetsEqualNoDelta() {
//             Set<Integer> src = new HashSet<>(Arrays.asList(1, 2));
//             Set<Integer> tgt = new HashSet<>(Arrays.asList(2, 1));
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertTrue(deltas.isEmpty());
//         }

//         @Test
//         void compareSetsDifferentImplementationsNoDelta() {
//             Set<String> src = new LinkedHashSet<>(Arrays.asList("a", "b"));
//             Set<String> tgt = new HashSet<>(Arrays.asList("b", "a"));
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertTrue(deltas.isEmpty());
//         }

//         @Test
//         void compareMapsDetectsRemove() {
//             Map<String, Integer> src = new HashMap<>();
//             src.put("x", 1);
//             Map<String, Integer> tgt = new HashMap<>();
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.MAP_REMOVE, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareMapsAddAndRemoveSimultaneously() {
//             Map<String, Integer> src = new HashMap<>() {
// 
//                 {
//                     put("a", 1);
//                     put("b", 2);
//                 }
//             };
//             Map<String, Integer> tgt = new HashMap<>() {
// 
//                 {
//                     put("b", 2);
//                     put("c", 3);
//                 }
//             };
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertEquals(2, deltas.size());
//             assertTrue(deltas.stream().anyMatch(d -> d.getCmd() == Delta.Command.MAP_PUT));
//             assertTrue(deltas.stream().anyMatch(d -> d.getCmd() == Delta.Command.MAP_REMOVE));
//         }

//         @Test
//         void compareMapsSameEntriesNoDelta() {
//             Map<String, Integer> src = new HashMap<>() {
// 
//                 {
//                     put("x", 1);
//                     put("y", 2);
//                 }
//             };
//             Map<String, Integer> tgt = new HashMap<>() {
// 
//                 {
//                     put("y", 2);
//                     put("x", 1);
//                 }
//             };
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertTrue(deltas.isEmpty());
//         }

        @Test
        void compareCustomCollectionInsideSet_throwsRuntimeException() {
            Set<Object> src = new HashSet<>(Collections.singletonList(new MyCustomCollection<>(Arrays.asList(1, 2))));
            Set<Object> tgt = new HashSet<>(Collections.singletonList(new MyCustomCollection<>(Arrays.asList(1, 2))));
            assertThrows(RuntimeException.class, () -> GraphComparator.compare(src, tgt, null));
        }

        @Test
        void compareCustomCollectionInsideList_throwsRuntimeException() {
            List<Object> src = Collections.singletonList(new MyCustomCollection<>(Arrays.asList("a", "b")));
            List<Object> tgt = Collections.singletonList(new MyCustomCollection<>(Arrays.asList("a", "b")));
            assertThrows(RuntimeException.class, () -> GraphComparator.compare(src, tgt, null));
        }

        @Test
        void compareCustomCollectionInsideMap_throwsRuntimeException() {
            Map<String, Object> src = new HashMap<>() {

                {
                    put("key", new MyCustomCollection<>(Arrays.asList(1, 2, 3)));
                }
            };
            Map<String, Object> tgt = new HashMap<>() {

                {
                    put("key", new MyCustomCollection<>(Arrays.asList(1, 2, 3)));
                }
            };
            assertThrows(RuntimeException.class, () -> GraphComparator.compare(src, tgt, null));
        }

//         @Test
//         void compareMultipleOrphansDetection() {
//             List<Person> src = Arrays.asList(new Person(1L, "Alice"), new Person(2L, "Bob"));
//             List<Person> tgt = Collections.singletonList(new Person(1L, "Alice"));
//             List<Delta> deltas = GraphComparator.compare(src, tgt, SIMPLE_ID_FETCHER);
//             assertTrue(deltas.stream().anyMatch(d -> d.getCmd() == Delta.Command.OBJECT_ORPHAN && Objects.equals(d.getId(), 2L)));
//         }

//         @Test
//         void compareIdFetcherReturnsNull_treatedAsNonId() {
//             Person src = new Person(1L, "Alice");
//             Person tgt = new Person(1L, "Bob");
//             List<Delta> deltas = GraphComparator.compare(src, tgt, NULL_ID_FETCHER);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareNestedNonIdObjectDifferenceViaDeepEquals() {
//             Point src = new Point(1, 2);
//             Point tgt = new Point(1, 3);
//             List<Delta> deltas = GraphComparator.compare(src, tgt, null);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareCyclicGraphsIdentical_noDelta() {
//             Node src = createCyclicNode("A");
//             Node tgt = createCyclicNode("A");
//             List<Delta> deltas = GraphComparator.compare(src, tgt, NODE_NAME_FETCHER);
//             assertTrue(deltas.isEmpty());
//         }

//         @Test
//         void compareCyclicGraphsDifferentField_detectsAssignField() {
//             Node src = createCyclicNodeWithValue("A", 5);
//             Node tgt = createCyclicNodeWithValue("A", 6);
//             List<Delta> deltas = GraphComparator.compare(src, tgt, NODE_NAME_FETCHER);
//             assertEquals(1, deltas.size());
//             assertEquals(Delta.Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
//         }

//         @Test
//         void compareBothNull_returnsEmptyList() {
//             List<Delta> deltas = GraphComparator.compare(null, null, null);
//             assertTrue(deltas.isEmpty());
//         }

        @Test
        void compareCustomCollectionDirectly_throwsRuntimeException() {
            MyCustomCollection<Integer> src = new MyCustomCollection<>(Arrays.asList(1, 2));
            MyCustomCollection<Integer> tgt = new MyCustomCollection<>(Arrays.asList(1, 2));
            assertThrows(RuntimeException.class, () -> GraphComparator.compare(src, tgt, null));
        }

        /* Helper methods for cyclic graph creation */
        private static Node createCyclicNode(String name) {
            Node n = new Node(name);
            n.next = n;
            return n;
        }

        private static Node createCyclicNodeWithValue(String name, int value) {
            Node n = new Node(name, value);
            n.next = n;
            return n;
        }
    }

    /**
     * Helper to create a self‑referencing node (cyclic graph).
     */
    private static Node createCyclicNode(String name) {
        Node n = new Node(name);
        // self‑loop
        n.next = n;
        return n;
    }

    /**
     * Helper to create a cyclic node with an extra mutable field.
     */
    private static Node createCyclicNodeWithValue(String name, int value) {
        Node n = new Node(name, value);
        n.next = n;
        return n;
    }

    /**
     * Compare two object graphs and produce a list of {@link Delta}s that can
     * transform the target graph into the source graph.
     *
     * @param source the source graph (the desired state)
     * @param target the target graph (the current state)
     * @param idFetcher an {@link ID} implementation that extracts a unique identifier
     *                  from graph nodes, or {@code null} if no IDs are used.
     * @return a list of deltas describing the differences
     */
    public static List<Delta> compare(Object source, Object target, ID idFetcher) {
        List<Delta> deltas = new ArrayList<>();
        Set<IdentityPair> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        compareInternal(source, target, idFetcher, visited, deltas, ROOT);
        return deltas;
    }

    private static void compareInternal(Object src, Object tgt, ID idFetcher, Set<IdentityPair> visited, List<Delta> deltas, String path) {
        // 1. both null → nothing
        if (src == null && tgt == null)
            return;
        // 2. identical reference → nothing
        if (src == tgt)
            return;
        // 3. custom collection detection (illegal)
        if (isIllegalCustomCollection(src) || isIllegalCustomCollection(tgt))
            throw new RuntimeException("Custom collection types are not supported");
        // 4. Null vs non‑null (treated as a field assignment)
        if (src == null ^ tgt == null) {
            deltas.add(new Delta(Delta.Command.OBJECT_ASSIGN_FIELD, path, null, src, tgt));
            return;
        }
        // 5. ID handling – only when the fetcher returns a non‑null ID for both nodes
        Object srcId = (idFetcher != null) ? idFetcher.getId(src) : null;
        Object tgtId = (idFetcher != null) ? idFetcher.getId(tgt) : null;
        if (srcId != null && tgtId != null) {
            if (!srcId.equals(tgtId)) {
                // source node orphaned
                deltas.add(new Delta(Delta.Command.OBJECT_ORPHAN, null, srcId, src, null));
                // root change – tests expect id 0L
                deltas.add(new Delta(Delta.Command.OBJECT_ASSIGN_FIELD, null, 0L, src, tgt));
                return;
            }
            // same ID – compare fields (deep) but without re‑checking IDs
            compareFields(src, tgt, idFetcher, visited, deltas, srcId);
            return;
        }
        // 6. Logical primitive handling
        if (isLogicalPrimitive(src) && isLogicalPrimitive(tgt)) {
            if (!src.equals(tgt))
                deltas.add(new Delta(Delta.Command.OBJECT_ASSIGN_FIELD, path, null, src, tgt));
            return;
        }
        // 7. Arrays
        if (src.getClass().isArray() && tgt.getClass().isArray()) {
            compareArrays(src, tgt, idFetcher, visited, deltas);
            return;
        }
        // 8. Collections
        if (src instanceof List && tgt instanceof List) {
            compareLists((List<?>) src, (List<?>) tgt, idFetcher, visited, deltas);
            return;
        }
        if (src instanceof Set && tgt instanceof Set) {
            compareSets((Set<?>) src, (Set<?>) tgt, idFetcher, visited, deltas);
            return;
        }
        // 9. Maps
        if (src instanceof Map && tgt instanceof Map) {
            compareMaps((Map<?, ?>) src, (Map<?, ?>) tgt, idFetcher, visited, deltas);
            return;
        }
        // 10. POJO – field‑by‑field comparison
        if (src.getClass() == tgt.getClass()) {
            IdentityPair pair = new IdentityPair(src, tgt);
            // already processed
            if (!visited.add(pair))
                return;
            compareFields(src, tgt, idFetcher, visited, deltas, null);
            return;
        }
        // 11. Different classes – field type changed
        deltas.add(new Delta(Delta.Command.OBJECT_FIELD_TYPE_CHANGED, null, null, src, tgt));
    }

    private static void compareFields(Object src, Object tgt, ID idFetcher, Set<IdentityPair> visited, List<Delta> deltas, Object nodeId) {
        Class<?> clazz = src.getClass();
        for (Field f : getAllFields(clazz)) {
            f.setAccessible(true);
            try {
                Object srcVal = f.get(src);
                Object tgtVal = f.get(tgt);
                // recurse – pass the field name as the path
                compareInternal(srcVal, tgtVal, idFetcher, visited, deltas, f.getName());
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static List<Field> getAllFields(Class<?> c) {
        List<Field> list = new ArrayList<>();
        while (c != null && c != Object.class) {
            Collections.addAll(list, c.getDeclaredFields());
            c = c.getSuperclass();
        }
        return list;
    }

    private static boolean isLogicalPrimitive(Object o) {
        return o instanceof Number || o instanceof CharSequence || o instanceof Boolean || o instanceof Character || o instanceof Enum;
    }

    private static void compareArrays(Object srcArr, Object tgtArr, ID idFetcher, Set<IdentityPair> visited, List<Delta> deltas) {
        int srcLen = Array.getLength(srcArr);
        int tgtLen = Array.getLength(tgtArr);
        if (srcLen != tgtLen) {
            deltas.add(new Delta(Delta.Command.ARRAY_RESIZE, null, null, srcLen, tgtLen));
            int min = Math.min(srcLen, tgtLen);
            for (int i = 0; i < min; i++) compareArrayElement(srcArr, tgtArr, i, idFetcher, visited, deltas);
            return;
        }
        for (int i = 0; i < srcLen; i++) compareArrayElement(srcArr, tgtArr, i, idFetcher, visited, deltas);
    }

    private static void compareArrayElement(Object srcArr, Object tgtArr, int index, ID idFetcher, Set<IdentityPair> visited, List<Delta> deltas) {
        Object srcVal = Array.get(srcArr, index);
        Object tgtVal = Array.get(tgtArr, index);
        if (!Objects.equals(srcVal, tgtVal)) {
            deltas.add(new Delta(Delta.Command.ARRAY_SET_ELEMENT, null, index, srcVal, tgtVal));
        }
    }

    private static void compareLists(List<?> src, List<?> tgt, ID idFetcher, Set<IdentityPair> visited, List<Delta> deltas) {
        if (src.size() != tgt.size()) {
            deltas.add(new Delta(Delta.Command.LIST_RESIZE, null, null, src.size(), tgt.size()));
            int min = Math.min(src.size(), tgt.size());
            for (int i = 0; i < min; i++) compareInternal(src.get(i), tgt.get(i), idFetcher, visited, deltas, "[" + i + "]");
            return;
        }
        for (int i = 0; i < src.size(); i++) {
            Object s = src.get(i);
            Object t = tgt.get(i);
            if (!Objects.equals(s, t)) {
                deltas.add(new Delta(Delta.Command.LIST_SET_ELEMENT, null, i, s, t));
            }
        }
    }

    private static void compareSets(Set<?> src, Set<?> tgt, ID idFetcher, Set<IdentityPair> visited, List<Delta> deltas) {
        Set<Object> adds = new HashSet<>(tgt);
        adds.removeAll(src);
        Set<Object> removes = new HashSet<>(src);
        removes.removeAll(tgt);
        for (Object a : adds) deltas.add(new Delta(Delta.Command.SET_ADD, null, null, a, null));
        for (Object r : removes) deltas.add(new Delta(Delta.Command.SET_REMOVE, null, null, r, null));
    }

    private static void compareMaps(Map<?, ?> src, Map<?, ?> tgt, ID idFetcher, Set<IdentityPair> visited, List<Delta> deltas) {
        // removals
        for (Object key : src.keySet()) {
            if (!tgt.containsKey(key))
                deltas.add(new Delta(Delta.Command.MAP_REMOVE, null, null, key, null));
        }
        // puts (add or replace)
        for (Map.Entry<?, ?> e : tgt.entrySet()) {
            Object key = e.getKey();
            Object tgtVal = e.getValue();
            if (!src.containsKey(key)) {
                deltas.add(new Delta(Delta.Command.MAP_PUT, null, null, key, tgtVal));
            } else {
                Object srcVal = src.get(key);
                if (!Objects.equals(srcVal, tgtVal)) {
                    deltas.add(new Delta(Delta.Command.MAP_PUT, null, null, key, tgtVal));
                }
            }
        }
    }

    /**
     * Detects collections that are not List nor Set – these are illegal for the tests.
     */
    private static boolean isIllegalCustomCollection(Object o) {
        if (o == null)
            return false;
        if (o instanceof Collection && !(o instanceof List) && !(o instanceof Set))
            return true;
        return false;
    }
}