package com.speechify.LRUCache;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 *
 * Use the provided com.speechify.LRUCacheProviderTest in `src/test/java/LruCacheTest.java` to validate your
 * implementation.
 *
 * You may:
 *  - Read online API references for Java standard library or JVM collections.
 * You must not:
 *  - Read guides about how to code an LRU cache.
 */

public class LRUCacheProvider {
    public static <T> LRUCache<T> createLRUCache(CacheLimits options) 
    {
        int capacity = options.getMaxItemsCount();

        return new LRUCache<>(){
            private final LinkedHashMap<String, T> map = new LinkedHashMap<>(capacity, 0.75f, true)
            {
                protected boolean removeEldestEntry(Map.Entry<String, T> eldest){
                    return size() > capacity;
                }
            };

            @Override
            public T get(String key)
            {
                return map.getOrDefault(key, null);
            }

            @Override
            public void set(String key, T value)
            {
                map.put(key, value);
            }
        };
    }
}


