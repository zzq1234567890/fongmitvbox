package androidx.media3.common.util;

import java.util.Arrays;

/**
 * Compatibility shim for the private-variant HLS SAMPLE-AES key/IV
 * configuration referenced by the app's M3U parser and PlaySpec.
 */
public final class HlsSampleAesConfig {

    private final byte[] key;
    private final byte[] iv;

    public HlsSampleAesConfig(byte[] key, byte[] iv) {
        this.key = key == null ? null : key.clone();
        this.iv = iv == null ? null : iv.clone();
    }

    public byte[] getKey() {
        return key == null ? null : key.clone();
    }

    public byte[] getIv() {
        return iv == null ? null : iv.clone();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof HlsSampleAesConfig other)) return false;
        return Arrays.equals(key, other.key) && Arrays.equals(iv, other.iv);
    }

    @Override
    public int hashCode() {
        return 31 * Arrays.hashCode(key) + Arrays.hashCode(iv);
    }
}
