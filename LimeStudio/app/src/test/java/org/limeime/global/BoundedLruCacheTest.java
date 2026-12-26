package org.limeime.global;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class BoundedLruCacheTest {

    @Test
    public void evictsLeastRecentlyUsedEntries() {
        BoundedLruCache<String, String> cache = new BoundedLruCache<>(2);
        cache.put("a", "1");
        cache.put("b", "2");
        assertEquals("1", cache.get("a")); // refresh "a", so "b" is eldest
        cache.put("c", "3");

        assertEquals("1", cache.get("a"));
        assertNull(cache.get("b"));
        assertEquals("3", cache.get("c"));
        assertEquals(2, cache.size());
    }

    @Test
    public void weightedCacheEvictsByTotalItemWeightAndTrims() {
        BoundedLruCache<String, List<String>> cache =
                new BoundedLruCache<>(5, list -> Math.max(1, list.size()));
        cache.put("k1", Arrays.asList("a", "b"));       // weight 2
        cache.put("k2", Arrays.asList("c", "d", "e"));  // weight 3 -> total 5
        assertEquals(5, cache.totalWeight());

        cache.put("k3", Arrays.asList("f", "g"));       // weight 2 -> evicts k1 (total 5)
        assertNull(cache.get("k1"));
        assertEquals(3, cache.get("k2").size());
        assertEquals(2, cache.get("k3").size());
        assertEquals(5, cache.totalWeight());

        cache.trimToSize(2);
        assertEquals(1, cache.size());
        assertTrue(cache.totalWeight() <= 2);
        assertNull(cache.get("k2"));
        assertEquals(Arrays.asList("f", "g"), cache.get("k3"));

        cache.trimToSize(0);
        assertEquals(0, cache.size());
        assertEquals(0, cache.totalWeight());
    }

    @Test
    public void computeUpdatesWeightAndRemovesOnNull() {
        BoundedLruCache<String, List<String>> cache =
                new BoundedLruCache<>(10, list -> Math.max(1, list.size()));
        cache.compute("a", (k, prev) -> Collections.singletonList("x"));
        assertEquals(1, cache.totalWeight());

        cache.compute("a", (k, prev) -> Arrays.asList("x", "y", "z"));
        assertEquals(3, cache.totalWeight());

        cache.compute("a", (k, prev) -> null);
        assertEquals(0, cache.size());
        assertEquals(0, cache.totalWeight());
    }
}
