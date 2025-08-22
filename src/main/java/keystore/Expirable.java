package keystore;

public interface Expirable {

    long getExpiry(String key);

    void setExpiry(String key, long ttl);
}
