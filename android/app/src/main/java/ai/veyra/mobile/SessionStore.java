package ai.veyra.mobile;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Encrypted, device-bound session. Passwords are never stored. */
final class SessionStore {
    private static final String ALIAS = "veyra_session_v2";
    private final SharedPreferences prefs;
    SessionStore(Context ctx) { prefs=ctx.getSharedPreferences("veyra_secure_session",Context.MODE_PRIVATE); }
    private SecretKey key() throws Exception {
        KeyStore store=KeyStore.getInstance("AndroidKeyStore");store.load(null);
        if(store.containsAlias(ALIAS)) return (SecretKey)store.getKey(ALIAS,null);
        KeyGenerator generator=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return generator.generateKey();
    }
    void save(JSONObject value) {
        if(value==null){clear();return;}
        try {
            Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,key());
            String iv=Base64.encodeToString(cipher.getIV(),Base64.NO_WRAP);
            String data=Base64.encodeToString(cipher.doFinal(value.toString().getBytes(StandardCharsets.UTF_8)),Base64.NO_WRAP);
            prefs.edit().putString("session",iv+"."+data).apply();
        } catch(Exception ignored) { clear(); }
    }
    JSONObject load() {
        try {
            String stored=prefs.getString("session","");if(stored.isEmpty())return null;
            String[] chunks=stored.split("\\.",2);if(chunks.length!=2)return null;
            Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Base64.decode(chunks[0],Base64.NO_WRAP)));
            return new JSONObject(new String(cipher.doFinal(Base64.decode(chunks[1],Base64.NO_WRAP)),StandardCharsets.UTF_8));
        } catch(Exception ignored) { clear();return null; }
    }
    void clear(){prefs.edit().remove("session").apply();}
}
