package keystore;

import java.util.concurrent.ConcurrentHashMap;

public class ExpirableKeyStoreV1<K, V> implements ExpirableKeyStore<K, V> {

    private final ConcurrentHashMap<K, V> store = new ConcurrentHashMap<>();

    // stores the ttl of the key
    private final ConcurrentHashMap<K, Long> ttlStore = new ConcurrentHashMap<>();


    @Override
    public V get(K key) {
        if (isExpired(key)) {
            ttlStore.remove(key);
            return null;
        }
        return store.get(key);
    }

    @Override
    public void set(K key, V value) {
        store.put(key, value);
        ttlStore.remove(key);
    }

    @Override
    public void set(K key, V value, long ttl) {
        store.put(key, value);
        ttlStore.put(key, System.currentTimeMillis() + ttl);
    }

    @Override
    public long getExpiry(K key) {
        // return 0 if expiry was not set
        return ttlStore.getOrDefault(key, 0L);
    }

    @Override
    public void setExpiry(K key, long ttl) {
        if (store.containsKey(key)) {
            ttlStore.put(key, System.currentTimeMillis() + ttl);
        }
    }

    @Override
    public boolean isExpired(K key) {
        if (ttlStore.containsKey(key)) {
            return System.currentTimeMillis() > ttlStore.get(key);
        }
        return false;
    }
}
