package keystore;

public interface Expirable<K> {

    long getExpiry(K key);

    void setExpiry(K key, long ttl);

    boolean isExpired(K key);
}
