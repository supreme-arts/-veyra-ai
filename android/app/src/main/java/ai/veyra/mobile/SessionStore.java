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

final class SessionStore {
 private static final String ALIAS="veyra_session_aes";
 private final SharedPreferences prefs;
 SessionStore(Context c){prefs=c.getSharedPreferences("veyra_secure_v1",Context.MODE_PRIVATE);}
 private SecretKey key()throws Exception{
  KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
  if(!ks.containsAlias(ALIAS)){
   KeyGenerator gen=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
   gen.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());gen.generateKey();
  }
  return (SecretKey)ks.getKey(ALIAS,null);
 }
 void save(JSONObject session){
  if(session==null){clear();return;}
  try{Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());byte[] enc=c.doFinal(session.toString().getBytes(StandardCharsets.UTF_8));prefs.edit().putString("iv",Base64.encodeToString(c.getIV(),Base64.NO_WRAP)).putString("data",Base64.encodeToString(enc,Base64.NO_WRAP)).apply();}
  catch(Exception e){clear();}
 }
 JSONObject load(){try{String iv=prefs.getString("iv",null),s=prefs.getString("data",null);if(iv==null||s==null)return null;Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Base64.decode(iv,Base64.NO_WRAP)));return new JSONObject(new String(c.doFinal(Base64.decode(s,Base64.NO_WRAP)),StandardCharsets.UTF_8));}catch(Exception e){clear();return null;}}
 void clear(){prefs.edit().clear().apply();}
}
