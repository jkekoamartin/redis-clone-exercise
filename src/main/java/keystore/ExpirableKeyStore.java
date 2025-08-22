package keystore;

public interface ExpirableKeyStore<K, V> extends KeyStore<K, V>, Expirable<K> {

    void set(K key, V value, long ttl);
}
