package ai.veyra.mobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Build;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.*;

public class MainActivity extends Activity {
    private static final String BASE="https://anpcxhwcaofjpydqgcfy.supabase.co", KEY="sb_publishable_0YT_g0jb5KL-1_8_vn6nwA_U0Wu2NmG";
    private static final int BG=0xff101013,PANEL=0xff19191f,SOFT=0xff262530,LINE=0xff34333e,TEXT=0xfff5f2fa,MUTED=0xffaaa6b4,ACCENT=0xffcebaff;
    private final String[] modes={"auto","openai","anthropic"};
    private final ExecutorService io=Executors.newSingleThreadExecutor();
    private volatile JSONObject session;
    private SessionStore store;
    private JSONArray chats=new JSONArray();
    private JSONObject active;
    private LinearLayout root,thread;
    private ScrollView scroll;
    private EditText input;
    private Spinner model;
    private Button send,retry,reasonBtn,authSubmit;
    private TextView status;
    private boolean busy,reasoning,signup,loginVisible;
    private interface Work<T>{T run()throws Exception;}
    private interface Done<T>{void run(T result);}
    private static class ApiError extends IOException {final int status;ApiError(int status,String msg){super(msg);this.status=status;}}

    @Override public void onCreate(Bundle state){
        super.onCreate(state);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        store=new SessionStore(this);session=store.load();
        if(session==null){showLogin(false,"","");return;}
        root();LinearLayout loading=vertical();loading.setGravity(Gravity.CENTER);loading.addView(logo(86));loading.addView(text("Conectando à Veyra…",17,MUTED));root.addView(loading,new LinearLayout.LayoutParams(-1,0,1));
        run(()->{JSONObject user=(JSONObject)api("/auth/v1/user","GET",null,true);session.put("user",user);store.save(session);return readChats();},
            result->{chats=result;showChat();},error->{clearSession();showLogin(false,"","Entre novamente para continuar.");});
    }
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable bg(int color,int radius,int stroke){GradientDrawable b=new GradientDrawable();b.setColor(color);b.setCornerRadius(dp(radius));if(stroke!=0)b.setStroke(dp(1),stroke);return b;}
    private LinearLayout vertical(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.VERTICAL);return v;}
    private LinearLayout horizontal(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.HORIZONTAL);v.setGravity(Gravity.CENTER_VERTICAL);return v;}
    private TextView text(String value,int size,int color){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));t.setLineSpacing(dp(2),1);return t;}
    private TextView title(String value,int size){TextView t=text(value,size,TEXT);t.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));return t;}
    private Button button(String label,boolean primary){
        Button b=new Button(this);b.setText(label);b.setTextSize(14);b.setAllCaps(false);b.setMinHeight(dp(46));b.setMinimumHeight(dp(46));b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));b.setTextColor(primary?BG:TEXT);b.setBackground(bg(primary?ACCENT:SOFT,12,primary?0:LINE));b.setPadding(dp(12),dp(8),dp(12),dp(8));return b;
    }
    private ImageView logo(int size){ImageView i=new ImageView(this);i.setImageResource(R.drawable.veyra_icon);i.setLayoutParams(new LinearLayout.LayoutParams(dp(size),dp(size)));i.setContentDescription("Veyra AI");return i;}
    private void gap(LinearLayout p,int height){View v=new View(this);p.addView(v,new LinearLayout.LayoutParams(1,dp(height)));}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    private void root(){root=vertical();root.setBackgroundColor(BG);setContentView(root);if(Build.VERSION.SDK_INT>=30){root.setOnApplyWindowInsetsListener((v,insets)->{Insets a=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());v.setPadding(dp(16)+a.left,dp(12)+a.top,dp(16)+a.right,dp(10)+a.bottom);return insets;});root.requestApplyInsets();}else{root.setFitsSystemWindows(true);root.setPadding(dp(16),dp(12),dp(16),dp(10));}}
    private EditText field(String hint,int type){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setInputType(type);e.setTextColor(TEXT);e.setHintTextColor(MUTED);e.setTextSize(16);e.setBackground(bg(PANEL,12,LINE));e.setPadding(dp(14),dp(12),dp(14),dp(12));e.setMinimumHeight(dp(52));return e;}
    private void showLogin(boolean create,String prefill,String message){
        loginVisible=true;busy=false;signup=create;root();
        ScrollView page=new ScrollView(this);page.setFillViewport(true);root.addView(page,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout panel=vertical();panel.setPadding(dp(10),dp(24),dp(10),dp(20));page.addView(panel,new ScrollView.LayoutParams(-1,-2));
        LinearLayout brand=horizontal();brand.addView(logo(48));TextView word=title("veyra ai",27);word.setPadding(dp(10),0,0,0);brand.addView(word);panel.addView(brand);gap(panel,40);
        LinearLayout tabs=horizontal();tabs.setBackground(bg(PANEL,14,LINE));Button enter=button("Entrar",!create),register=button("Criar conta",create);
        enter.setOnClickListener(v->{if(!busy)showLogin(false,prefill,"");});register.setOnClickListener(v->{if(!busy)showLogin(true,prefill,"");});
        tabs.addView(enter,new LinearLayout.LayoutParams(0,dp(48),1));tabs.addView(register,new LinearLayout.LayoutParams(0,dp(48),1));panel.addView(tabs);gap(panel,27);
        panel.addView(title(create?"Crie sua conta.":"Bem-vindo de volta.",34));gap(panel,10);panel.addView(text(create?"Comece uma nova jornada com a Veyra.":"Entre para continuar suas conversas.",16,MUTED));gap(panel,30);
        panel.addView(text("E-mail",14,TEXT));gap(panel,8);EditText email=field("seu@email.com",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);email.setText(prefill);panel.addView(email);gap(panel,19);
        panel.addView(text("Senha",14,TEXT));gap(panel,8);LinearLayout passRow=horizontal();EditText pass=field("Sua senha",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);passRow.addView(pass,new LinearLayout.LayoutParams(0,dp(54),1));Button reveal=button("Mostrar",false);LinearLayout.LayoutParams revealParams=new LinearLayout.LayoutParams(dp(86),dp(54));revealParams.setMargins(dp(7),0,0,0);passRow.addView(reveal,revealParams);reveal.setOnClickListener(v->{boolean hidden=pass.getTransformationMethod() instanceof PasswordTransformationMethod;pass.setTransformationMethod(hidden?null:PasswordTransformationMethod.getInstance());pass.setSelection(pass.length());reveal.setText(hidden?"Ocultar":"Mostrar");});panel.addView(passRow);gap(panel,12);
        TextView error=text(message,14,ACCENT);error.setPadding(dp(10),dp(8),dp(10),dp(8));error.setVisibility(message.isEmpty()?View.GONE:View.VISIBLE);panel.addView(error);gap(panel,12);
        authSubmit=button(create?"Criar minha conta":"Entrar na Veyra",true);panel.addView(authSubmit,new LinearLayout.LayoutParams(-1,dp(54)));gap(panel,19);
        TextView foot=text("Conta protegida • Veyra Alpha 0.2",12,MUTED);foot.setGravity(Gravity.CENTER);panel.addView(foot);
        authSubmit.setOnClickListener(v->{
            if(busy)return;String e=email.getText().toString().trim(),p=pass.getText().toString();
            if(!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()||p.length()<8){error.setVisibility(View.VISIBLE);error.setText("Informe um e-mail válido e uma senha de pelo menos 8 caracteres.");return;}
            busy=true;authSubmit.setEnabled(false);error.setVisibility(View.VISIBLE);error.setText("Conectando…");hideKeyboard(pass);
            run(()->{JSONObject s=(JSONObject)api(create?"/auth/v1/signup":"/auth/v1/token?grant_type=password","POST",obj("email",e,"password",p),false);
                if(!s.has("access_token"))return (JSONArray)null;session=s;store.save(s);return readChats();},
                data->{busy=false;if(data==null){showLogin(false,e,"Confirme seu cadastro por e-mail e depois entre.");}else{chats=data;active=null;showChat();}},
                err->{busy=false;authSubmit.setEnabled(true);error.setVisibility(View.VISIBLE);error.setText(errorMessage(err));});
        });
    }
    private void showChat(){
        loginVisible=false;busy=false;root();LinearLayout bar=horizontal();Button menu=button("☰",false);bar.addView(menu,new LinearLayout.LayoutParams(dp(48),dp(48)));menu.setContentDescription("Histórico de conversas");menu.setOnClickListener(v->history());
        model=new Spinner(this);ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Veyra Auto","OpenAI","Claude"});model.setAdapter(a);bar.addView(model,new LinearLayout.LayoutParams(0,dp(48),1));selectMode(active==null?"auto":active.optString("mode","auto"));Button account=button("Conta",false);bar.addView(account,new LinearLayout.LayoutParams(dp(80),dp(48)));account.setOnClickListener(v->account());root.addView(bar);gap(root,12);
        scroll=new ScrollView(this);scroll.setFillViewport(true);thread=vertical();thread.setPadding(0,dp(8),0,dp(12));scroll.addView(thread);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        status=text("",14,ACCENT);status.setPadding(dp(10),dp(8),dp(10),dp(8));status.setBackground(bg(0xff2b233e,10,0));status.setVisibility(View.GONE);root.addView(status);
        retry=button("Tentar responder novamente",false);retry.setOnClickListener(v->retryLast());root.addView(retry,new LinearLayout.LayoutParams(-1,dp(44)));gap(root,8);
        LinearLayout composer=vertical();composer.setBackground(bg(PANEL,18,LINE));composer.setPadding(dp(12),dp(9),dp(9),dp(9));
        input=new EditText(this);input.setTextColor(TEXT);input.setHintTextColor(MUTED);input.setHint("Pergunte à Veyra…");input.setTextSize(16);input.setMinLines(2);input.setMaxLines(6);input.setGravity(Gravity.TOP);input.setBackgroundColor(Color.TRANSPARENT);input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);input.setPadding(dp(4),dp(5),dp(4),dp(5));composer.addView(input,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout controls=horizontal();reasonBtn=button("Raciocinar",false);reasonBtn.setOnClickListener(v->{reasoning=!reasoning;reasonBtn.setText(reasoning?"Raciocinar · ativo":"Raciocinar");reasonBtn.setTextColor(reasoning?ACCENT:TEXT);});controls.addView(reasonBtn);View spacer=new View(this);controls.addView(spacer,new LinearLayout.LayoutParams(0,1,1));send=button("Enviar",true);send.setOnClickListener(v->submit());controls.addView(send,new LinearLayout.LayoutParams(dp(88),dp(46)));composer.addView(controls);root.addView(composer);gap(root,6);TextView info=text("A Veyra pode cometer erros. Confira informações importantes.",11,MUTED);info.setGravity(Gravity.CENTER);root.addView(info);render();
    }
    private void selectMode(String value){for(int i=0;i<modes.length;i++)if(modes[i].equals(value)){model.setSelection(i);return;}model.setSelection(0);}
    private JSONArray messages(){JSONArray m=active==null?null:active.optJSONArray("messages");return m==null?new JSONArray():m;}
    private JSONObject last(){JSONArray m=messages();return m.optJSONObject(m.length()-1);}
    private boolean awaitingAnswer(){JSONObject last=last();return last!=null&&"user".equals(last.optString("role"));}
    private void render(){
        if(loginVisible||thread==null)return;thread.removeAllViews();JSONArray msgs=messages();
        if(msgs.length()==0){
            LinearLayout hero=vertical();hero.setGravity(Gravity.CENTER);hero.setPadding(dp(10),dp(24),dp(10),dp(24));hero.addView(logo(90));gap(hero,18);TextView h=title("O que vamos criar\nhoje?",32);h.setGravity(Gravity.CENTER);hero.addView(h);gap(hero,9);TextView desc=text("Converse, aprenda e transforme ideias.",15,MUTED);desc.setGravity(Gravity.CENTER);hero.addView(desc);thread.addView(hero);
            for(String item:new String[]{"Desenvolver um projeto","Aprender algo novo","Escrever um texto","Explorar ideias"}){Button b=button(item,false);b.setOnClickListener(v->{input.setText(item);input.requestFocus();});thread.addView(b,new LinearLayout.LayoutParams(-1,dp(49)));gap(thread,7);}
        }
        for(int i=0;i<msgs.length();i++){
            JSONObject m=msgs.optJSONObject(i);if(m==null)continue;boolean me="user".equals(m.optString("role"));LinearLayout item=vertical();LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(me?-2:-1,-2);if(me){params.gravity=Gravity.RIGHT;params.leftMargin=dp(42);}params.topMargin=dp(14);thread.addView(item,params);
            if(me)item.setBackground(bg(SOFT,16,LINE));else{String provider="anthropic".equals(m.optString("provider"))?"Claude":"OpenAI";String mid=m.optString("model","");TextView label=text("✦ Veyra · "+provider+(mid.isEmpty()?"":" · "+mid),12,ACCENT);item.addView(label);gap(item,5);}
            TextView body=text(m.optString("content"),16,TEXT);body.setTextIsSelectable(true);body.setPadding(dp(12),dp(10),dp(12),dp(10));item.addView(body);if(!me){Button copy=button("Copiar",false);copy.setOnClickListener(v->{ClipboardManager clip=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);clip.setPrimaryClip(ClipData.newPlainText("Veyra",m.optString("content")));toast("Copiado");});item.addView(copy,new LinearLayout.LayoutParams(dp(82),dp(40)));}
        }
        if(busy){gap(thread,18);thread.addView(text("✦ Veyra está preparando a resposta…",14,ACCENT));}
        retry.setVisibility(!busy&&awaitingAnswer()?View.VISIBLE:View.GONE);send.setEnabled(!busy);model.setEnabled(!busy);reasonBtn.setEnabled(!busy);scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
    }
    private void state(boolean value){busy=value;render();}
    private void notice(String message){status.setText(message);status.setVisibility(message.isEmpty()?View.GONE:View.VISIBLE);}
    private void hideKeyboard(View v){((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(v.getWindowToken(),0);}
    private String errorMessage(Exception e){return e.getMessage()==null?"Falha na conexão. Tente novamente.":e.getMessage();}
    private <T> void run(Work<T> work,Done<T> done,Done<Exception> fail){io.execute(()->{try{T v=work.run();runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())done.run(v);});}catch(Exception e){runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())fail.run(e);});}});}
    private void chatError(Exception e){if(e instanceof ApiError&&((ApiError)e).status==401){clearSession();showLogin(false,"","Sua sessão expirou. Entre novamente.");}else{state(false);notice(errorMessage(e));}}
    private JSONObject obj(Object... pairs)throws JSONException{JSONObject j=new JSONObject();for(int i=0;i<pairs.length;i+=2)j.put((String)pairs[i],pairs[i+1]);return j;}
    private void clearSession(){session=null;store.clear();chats=new JSONArray();active=null;}
    private Object api(String path,String method,JSONObject data,boolean authenticated)throws Exception{
        if(authenticated){if(session==null)throw new ApiError(401,"Entre novamente.");
            if(session.optLong("expires_at",Long.MAX_VALUE)<System.currentTimeMillis()/1000+35){
                JSONObject refreshed=(JSONObject)api("/auth/v1/token?grant_type=refresh_token","POST",obj("refresh_token",session.optString("refresh_token")),false);
                if(!refreshed.has("access_token"))throw new ApiError(401,"Sua sessão expirou.");session=refreshed;store.save(session);
            }}
        HttpURLConnection c=(HttpURLConnection)new URL(BASE+path).openConnection();
        try{
            c.setRequestMethod(method);c.setConnectTimeout(18000);c.setReadTimeout(125000);c.setRequestProperty("apikey",KEY);c.setRequestProperty("Content-Type","application/json");
            if(path.startsWith("/rest/"))c.setRequestProperty("Prefer",path.contains("on_conflict=id")?"resolution=merge-duplicates,return=minimal":"return=minimal");
            if(authenticated)c.setRequestProperty("Authorization","Bearer "+session.getString("access_token"));
            if(data!=null){c.setDoOutput(true);try(OutputStream out=c.getOutputStream()){out.write(data.toString().getBytes(StandardCharsets.UTF_8));}}
            int code=c.getResponseCode();InputStream stream=code>=400?c.getErrorStream():c.getInputStream();StringBuilder sb=new StringBuilder();
            if(stream!=null)try(BufferedReader reader=new BufferedReader(new InputStreamReader(stream,StandardCharsets.UTF_8))){String line;while((line=reader.readLine())!=null)sb.append(line);}
            Object value;try{value=sb.length()==0?new JSONObject():new JSONTokener(sb.toString()).nextValue();}catch(JSONException e){throw new ApiError(code,"Resposta inesperada do servidor.");}
            if(code>=400){JSONObject error=value instanceof JSONObject?(JSONObject)value:new JSONObject();throw new ApiError(code,error.optString("error_description",error.optString("msg",error.optString("message",error.optString("error","Falha na solicitação (HTTP "+code+").")))));}
            return value;
        }finally{c.disconnect();}
    }
    private JSONArray readChats()throws Exception{return (JSONArray)api("/rest/v1/veyra_conversations?select=id,title,messages,mode,updated_at&order=updated_at.desc&limit=100","GET",null,true);}
    private void save(JSONObject c,boolean create)throws Exception{
        JSONObject payload=obj("id",c.getString("id"),"title",c.getString("title"),"messages",c.getJSONArray("messages"),"mode",c.getString("mode"),"updated_at",Instant.now().toString());
        api("/rest/v1/veyra_conversations"+(create?"":"?on_conflict=id"),"POST",payload,true);
    }
    private void history(){if(busy)return;state(true);notice("");run(()->readChats(),data->{chats=data;state(false);String[] names=new String[data.length()+1];names[0]="+ Nova conversa";for(int i=0;i<data.length();i++)names[i+1]=data.optJSONObject(i).optString("title","Conversa");new AlertDialog.Builder(this).setTitle("Conversas").setItems(names,(d,w)->{active=w==0?null:chats.optJSONObject(w-1);selectMode(active==null?"auto":active.optString("mode","auto"));input.setText("");notice("");render();}).setNegativeButton("Fechar",null).setNeutralButton("Excluir atual",(d,w)->delete()).show();},this::chatError);}
    private void delete(){if(active==null)return;new AlertDialog.Builder(this).setTitle("Excluir conversa?").setMessage("Ela será excluída também do site.").setNegativeButton("Cancelar",null).setPositiveButton("Excluir",(d,w)->{String id=active.optString("id");state(true);run(()->{api("/rest/v1/veyra_conversations?id=eq."+id,"DELETE",null,true);return readChats();},data->{active=null;chats=data;state(false);notice("");},this::chatError);}).show();}
    private void account(){if(busy)return;JSONObject user=session.optJSONObject("user");String email=user==null?"Conta conectada":user.optString("email");new AlertDialog.Builder(this).setTitle("Minha conta").setMessage(email+"\nHistórico sincronizado com o site.").setNeutralButton("Testar IAs",(d,w)->diagnose()).setNegativeButton("Fechar",null).setPositiveButton("Sair",(d,w)->{state(true);run(()->{try{api("/auth/v1/logout","POST",null,true);}catch(Exception ignored){}return true;},v->{clearSession();showLogin(false,"","Você saiu da conta.");},err->{clearSession();showLogin(false,"","Você saiu da conta.");});}).show();}
    private void diagnose(){if(busy)return;state(true);notice("Verificando provedores…");run(()->(JSONObject)api("/functions/v1/veyra-chat","POST",obj("action","diagnostics"),true),result->{state(false);notice("");JSONArray p=result.optJSONArray("providers");StringBuilder s=new StringBuilder();if(p!=null)for(int i=0;i<p.length();i++){JSONObject m=p.optJSONObject(i);if(m==null)continue;s.append("openai".equals(m.optString("provider"))?"OpenAI":"Claude").append("\n").append(m.optString("message")).append("\n");if(!m.isNull("model"))s.append("Modelo: ").append(m.optString("model")).append("\n");s.append("\n");}new AlertDialog.Builder(this).setTitle("Conexão das IAs").setMessage(s.toString().trim()).setPositiveButton("Fechar",null).show();},this::chatError);}
    private void submit(){
        if(busy)return;String prompt=input.getText().toString().trim();if(prompt.isEmpty())return;if(prompt.length()>12000){notice("A mensagem ultrapassa 12 mil caracteres.");return;}
        if(awaitingAnswer()&&prompt.equals(last().optString("content"))){input.setText("");retryLast();return;}
        try{
            JSONObject before=active;boolean create=before==null;JSONObject c=create?obj("id",UUID.randomUUID().toString(),"title",prompt.substring(0,Math.min(90,prompt.length())),"messages",new JSONArray(),"mode",modes[model.getSelectedItemPosition()]):new JSONObject(before.toString());
            c.put("mode",modes[model.getSelectedItemPosition()]);c.getJSONArray("messages").put(obj("role","user","content",prompt));active=c;input.setText("");hideKeyboard(input);notice("");state(true);
            run(()->{save(c,create);return true;},ok->requestAnswer(c),err->{active=before;input.setText(prompt);chatError(err);});
        }catch(Exception e){chatError(e);}
    }
    private void retryLast(){if(busy||!awaitingAnswer())return;try{JSONObject c=new JSONObject(active.toString());c.put("mode",modes[model.getSelectedItemPosition()]);active=c;notice("");state(true);requestAnswer(c);}catch(Exception e){chatError(e);}}
    private void requestAnswer(JSONObject c){
        boolean think=reasoning;
        run(()->{JSONArray m=c.getJSONArray("messages"),recent=new JSONArray();for(int i=Math.max(0,m.length()-24);i<m.length();i++)recent.put(m.get(i));return (JSONObject)api("/functions/v1/veyra-chat","POST",obj("mode",c.optString("mode"),"reasoning",think,"messages",recent),true);},
            answer->{try{c.getJSONArray("messages").put(obj("role","assistant","content",answer.getString("text"),"provider",answer.optString("provider"),"model",answer.optString("model")));active=c;render();
                run(()->{save(c,false);return true;},ok->{state(false);notice("");},err->{state(false);notice("Resposta recebida, mas não foi possível sincronizar."+errorMessage(err));});
            }catch(Exception ex){chatError(ex);}},this::chatError);
    }
    @Override protected void onDestroy(){super.onDestroy();io.shutdownNow();}
}
