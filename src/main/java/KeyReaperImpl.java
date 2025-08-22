import keystore.ExpirableKeyStore;

public class KeyReaperImpl implements KeyReaper {
    @Override
    public void evictExpiredKeys(ExpirableKeyStore<String, String> keyStore) {

        // look through keyStore, evict keys
        System.out.println( "Evicting expired keys...");
    }
}
