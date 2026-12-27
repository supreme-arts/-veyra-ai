package ai.veyra.mobile;
import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageInfo;
import android.graphics.*;
import android.animation.ValueAnimator;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.TextWatcher;
import android.text.Editable;
import android.text.TextUtils;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
 private static final String BASE="https://anpcxhwcaofjpydqgcfy.supabase.co",KEY="sb_publishable_0YT_g0jb5KL-1_8_vn6nwA_U0Wu2NmG";
 private static final String WEBSITE="https://veyraaigg.netlify.app/", RELEASE=WEBSITE+"app-release.json";
 private static final int FILE_REQUEST=44, BG=0xff0d0e17, SURFACE=0xff161825, PANEL=0xff1e2030, LINE=0xff313347, MUTED=0xffa4a7bc, TEXT=0xfff5f4fb, ACCENT=0xffb69cff, INK=0xff171024;
 private final ExecutorService executor=Executors.newSingleThreadExecutor(), updater=Executors.newSingleThreadExecutor();
 private final String[] modes={"auto","openai","anthropic"},modeLabels={"Veyra Auto","OpenAI","Claude"};
 private SessionStore store;private JSONObject session,active,update;private JSONArray chats=new JSONArray();private LinearLayout root,thread,updateBar;private ScrollView scroll;private EditText input;private TextView status,modeButton,send,reasonButton,attachButton,retryButton;private boolean busy=false,register=false,reasoning=false,authScreen=false,updateChecking=false;private int selected=0,shownUpdate=0;private long lastUpdate=0;private String attachmentName,attachmentText;

 private Typeface regular,semibold,strong;
 private boolean introRunning=true;
 private Dialog currentDialog;
 private ValueAnimator introAnimator;
 @Override public void onCreate(Bundle b){
  super.onCreate(b);
  getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  regular=Typeface.createFromAsset(getAssets(),"fonts/OpenSans-Regular.ttf");
  semibold=Typeface.createFromAsset(getAssets(),"fonts/OpenSans-Semibold.ttf");
  strong=Typeface.createFromAsset(getAssets(),"fonts/OpenSans-Bold.ttf");
  store=new SessionStore(this);session=store.load();
  if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
  getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
  showIntro();
 }
 private void enterApp(){
  if(!introRunning||isFinishing()||isDestroyed())return;
  introRunning=false;
  if(session==null)showAuth(false,"");
  else{showChat();state(true);work(()->{JSONObject u=(JSONObject)api("/auth/v1/user","GET",null,true);session.put("user",u);store.save(session);load();return null;},r->{state(false);},e->{state(false);status("Não foi possível sincronizar. Tente novamente.");});}
  if(ValueAnimator.areAnimatorsEnabled()){root.setAlpha(0f);root.animate().alpha(1f).setDuration(220).start();}
  checkUpdate(false);
 }
 private void showIntro(){
  setRoot();root.setGravity(Gravity.CENTER);
  FrameLayout art=new FrameLayout(this);
  art.addView(new OrbitView(),new FrameLayout.LayoutParams(-1,-1));
  LinearLayout center=column();center.setGravity(Gravity.CENTER);
  ImageView logo=mark(0);center.addView(logo,new LinearLayout.LayoutParams(dp(124),dp(124)));
  gap(center,12);TextView word=bold("veyra",44,TEXT);word.setTypeface(strong);word.setLetterSpacing(-.065f);center.addView(word);
  TextView subtitle=text("Inteligência em movimento",13,MUTED);subtitle.setLetterSpacing(.025f);center.addView(subtitle);
  art.addView(center,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER));
  root.addView(art,new LinearLayout.LayoutParams(-1,0,1));
  TextView version=text("VEYRA AI  /  ALPHA 0.4",10,MUTED);version.setLetterSpacing(.16f);version.setGravity(Gravity.CENTER);root.addView(version);gap(root,22);
  if(!ValueAnimator.areAnimatorsEnabled()){enterApp();return;}
  OrbitView orbit=(OrbitView)art.getChildAt(0);
  center.setAlpha(0);logo.setScaleX(.72f);logo.setScaleY(.72f);
  introAnimator=ValueAnimator.ofFloat(0,1);introAnimator.setDuration(1650);
  introAnimator.addUpdateListener(a->{float f=(float)a.getAnimatedValue();orbit.progress=f;orbit.invalidate();center.setAlpha(Math.min(1,f*4));float scale=.72f+.28f*Math.min(1,f*2.2f);logo.setScaleX(scale);logo.setScaleY(scale);});
  introAnimator.addListener(new AnimatorListenerAdapter(){@Override public void onAnimationEnd(Animator a){enterApp();}});
  introAnimator.start();
 }
 private class OrbitView extends View {
  float progress=0;final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
  OrbitView(){super(MainActivity.this);setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);}
  @Override protected void onDraw(Canvas c){
   super.onDraw(c);float x=getWidth()/2f,y=getHeight()/2f-dp(30),r=Math.min(getWidth()*.43f,dp(158));
   paint.setStyle(Paint.Style.FILL);paint.setShader(new RadialGradient(x,y,r*1.15f,new int[]{0x386c41db,0x166c41db,0x006c41db},null,Shader.TileMode.CLAMP));c.drawCircle(x,y,r*1.15f,paint);paint.setShader(null);
   for(int i=0;i<3;i++){float radius=r*(.67f+i*.16f);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(1));paint.setColor(0x354e3b86);c.drawCircle(x,y,radius,paint);paint.setStrokeWidth(dp(2));paint.setColor(i==0?0xffa78bfa:0xff6f4fbd);float angle=progress*320+i*120;c.drawArc(x-radius,y-radius,x+radius,y+radius,angle,64+i*13,false,paint);paint.setStyle(Paint.Style.FILL);float theta=(float)Math.toRadians(angle+64+i*13);paint.setColor(ACCENT);c.drawCircle(x+(float)Math.cos(theta)*radius,y+(float)Math.sin(theta)*radius,dp(2.5f),paint);}
  }
 }
 private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private GradientDrawable bg(int color,int radius,int border){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(border!=0)d.setStroke(dp(1),border);return d;}
 private GradientDrawable gradient(int a,int b,int radius){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});d.setCornerRadius(dp(radius));return d;}
 private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 private TextView text(String s,float size,int color){TextView t=new TextView(this);t.setTypeface(regular);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setLineSpacing(dp(2),1.0f);t.setFontFeatureSettings("kern");return t;}
 private TextView bold(String s,float size,int color){TextView t=text(s,size,color);t.setTypeface(semibold);return t;}
 private TextView action(String s,boolean primary){TextView t=bold(s,14,primary?INK:TEXT);t.setGravity(Gravity.CENTER);t.setMinHeight(dp(44));t.setPadding(dp(14),dp(10),dp(14),dp(10));t.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x22ffffff),primary?gradient(0xffcbb6ff,0xffa78bfa,14):bg(SURFACE,14,LINE),null));t.setClickable(true);t.setFocusable(true);return t;}
 private void gap(LinearLayout l,int h){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(-1,dp(h)));}
 private ImageView mark(int padding){ImageView i=new ImageView(this);i.setImageResource(R.drawable.veyra_mark);i.setPadding(dp(padding),dp(padding),dp(padding),dp(padding));return i;}
 private void setRoot(){root=column();root.setBackgroundColor(BG);root.setPadding(dp(18),dp(12),dp(18),dp(12));setContentView(root);
  if(Build.VERSION.SDK_INT>=30){root.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());android.graphics.Insets ime=insets.getInsets(WindowInsets.Type.ime());v.setPadding(dp(18)+bars.left,dp(12)+bars.top,dp(18)+bars.right,dp(12)+Math.max(bars.bottom,ime.bottom));return insets;});root.requestApplyInsets();}else root.setFitsSystemWindows(true);}
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 private void status(String s){if(status!=null){status.setText(s);status.setVisibility(s.isEmpty()?View.GONE:View.VISIBLE);}}
 private EditText field(String hint,int type){EditText e=new EditText(this);e.setTextSize(16);e.setTextColor(TEXT);e.setHintTextColor(MUTED);e.setHint(hint);e.setInputType(type);e.setSingleLine(true);e.setTypeface(regular);e.setPadding(dp(15),dp(13),dp(15),dp(13));e.setBackground(bg(SURFACE,12,LINE));return e;}
 private void label(LinearLayout l,String title){TextView t=bold(title,13,MUTED);l.addView(t);gap(l,7);}
 private void showAuth(boolean create,String message){authScreen=true;register=create;setRoot();ScrollView sc=new ScrollView(this);sc.setFillViewport(true);LinearLayout page=column();page.setGravity(Gravity.CENTER_HORIZONTAL);page.setPadding(0,dp(24),0,dp(28));sc.addView(page);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));LinearLayout art=column();art.setGravity(Gravity.CENTER);art.setPadding(dp(20),dp(25),dp(20),dp(27));art.setBackground(gradient(0xff30214c,0xff171827,25));ImageView logo=mark(6);art.addView(logo,new LinearLayout.LayoutParams(dp(76),dp(76)));TextView name=bold("veyra",30,TEXT);name.setLetterSpacing(-.06f);art.addView(name);gap(art,15);TextView headline=bold("Ideias em movimento.",30,TEXT);headline.setGravity(Gravity.CENTER);art.addView(headline);TextView subtitle=text("Converse, aprenda e crie no seu ritmo.",15,0xffd4cce8);subtitle.setGravity(Gravity.CENTER);art.addView(subtitle);page.addView(art,new LinearLayout.LayoutParams(-1,-2));gap(page,26);
  LinearLayout tabs=row();TextView login=action("Entrar",!create),signup=action("Criar conta",create);tabs.addView(login,new LinearLayout.LayoutParams(0,-2,1));gapH(tabs,8);tabs.addView(signup,new LinearLayout.LayoutParams(0,-2,1));page.addView(tabs);login.setOnClickListener(v->showAuth(false,""));signup.setOnClickListener(v->showAuth(true,""));gap(page,22);page.addView(bold(create?"Crie sua conta":"Bem-vindo de volta",26,TEXT));gap(page,5);page.addView(text(create?"Sua próxima ideia começa aqui.":"Entre para continuar suas conversas.",15,MUTED));gap(page,20);
  label(page,"E-mail");EditText email=field("seu@email.com",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);page.addView(email,new LinearLayout.LayoutParams(-1,-2));gap(page,14);label(page,"Senha");LinearLayout passRow=row();EditText pass=field("Sua senha",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);passRow.addView(pass,new LinearLayout.LayoutParams(0,-2,1));gapH(passRow,8);TextView reveal=action("Mostrar",false);passRow.addView(reveal);reveal.setOnClickListener(v->{boolean visible=pass.getInputType()==(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);pass.setInputType(InputType.TYPE_CLASS_TEXT|(visible?InputType.TYPE_TEXT_VARIATION_PASSWORD:InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD));pass.setTypeface(regular);pass.setSelection(pass.length());reveal.setText(visible?"Mostrar":"Ocultar");});page.addView(passRow);gap(page,12);TextView msg=text(message,14,ACCENT);page.addView(msg);TextView submit=action(create?"Criar conta grátis":"Entrar na Veyra",true);page.addView(submit,new LinearLayout.LayoutParams(-1,dp(52)));submit.setOnClickListener(v->{String mail=email.getText().toString().trim(),pw=pass.getText().toString();if(mail.isEmpty()||pw.length()<8){msg.setText("Informe seu e-mail e uma senha de pelo menos 8 caracteres.");return;}submit.setEnabled(false);login.setEnabled(false);signup.setEnabled(false);msg.setText("Conectando…");work(()->{JSONObject s=(JSONObject)api(create?"/auth/v1/signup?redirect_to="+Uri.encode(WEBSITE):"/auth/v1/token?grant_type=password","POST",obj("email",mail,"password",pw),false);if(!s.has("access_token"))return false;session=s;store.save(s);load();return true;},ok->{if(Boolean.TRUE.equals(ok)){showChat();}else showAuth(false,"Confira seu e-mail, confirme o cadastro e volte para entrar.");},e->{msg.setText(error(e));submit.setEnabled(true);login.setEnabled(true);signup.setEnabled(true);});});gap(page,22);TextView visit=text("Conheça a Veyra e baixe novas versões",14,ACCENT);visit.setGravity(Gravity.CENTER);visit.setPadding(0,dp(12),0,dp(12));visit.setOnClickListener(v->openUrl(WEBSITE));page.addView(visit);updateBar=row();page.addView(updateBar);refreshUpdateBar();
 }
 private void gapH(LinearLayout l,int w){l.addView(new View(this),new LinearLayout.LayoutParams(dp(w),1));}

 private void showChat(){
  authScreen=false;setRoot();root.setFocusableInTouchMode(true);
  LinearLayout bar=row();
  TextView menu=iconButton("menu","Abrir conversas");menu.setOnClickListener(v->history());bar.addView(menu,new LinearLayout.LayoutParams(dp(46),dp(46)));gapH(bar,10);
  ImageView logo=mark(1);bar.addView(logo,new LinearLayout.LayoutParams(dp(33),dp(33)));gapH(bar,7);
  LinearLayout brand=column();TextView word=bold("veyra",23,TEXT);word.setTypeface(strong);word.setLetterSpacing(-.06f);brand.addView(word);TextView label=text("Assistente pessoal",10,MUTED);brand.addView(label);bar.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
  TextView create=iconButton("plus","Nova conversa");create.setOnClickListener(v->{if(!busy)newChat();});bar.addView(create,new LinearLayout.LayoutParams(dp(42),dp(44)));gapH(bar,7);
  TextView account=iconButton("person","Minha conta");account.setOnClickListener(v->account());bar.addView(account,new LinearLayout.LayoutParams(dp(44),dp(44)));root.addView(bar);gap(root,14);
  LinearLayout controls=row();modeButton=action("",false);refreshModeLabel();modeButton.setTextSize(12);modeButton.setOnClickListener(v->chooseMode());controls.addView(modeButton,new LinearLayout.LayoutParams(-2,dp(42)));controls.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));TextView privacy=text("Alpha 0.4",11,MUTED);controls.addView(privacy);root.addView(controls);gap(root,9);
  updateBar=row();root.addView(updateBar);refreshUpdateBar();
  scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);scroll.setVerticalScrollBarEnabled(false);thread=column();thread.setPadding(0,dp(9),0,dp(16));scroll.addView(thread);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  status=text("",13,ACCENT);status.setBackground(bg(0xff26203d,13,0xff493763));status.setPadding(dp(12),dp(10),dp(12),dp(10));status.setVisibility(View.GONE);root.addView(status);retryButton=action("Tentar novamente",false);retryButton.setVisibility(View.GONE);retryButton.setOnClickListener(v->retry());root.addView(retryButton);gap(root,7);
  LinearLayout composer=column();composer.setBackground(bg(PANEL,24,0xff464060));composer.setPadding(dp(12),dp(13),dp(10),dp(9));
  input=new EditText(this);input.setTextColor(TEXT);input.setHintTextColor(MUTED);input.setHint("Converse com a Veyra…");input.setTextSize(15);input.setMinLines(2);input.setMaxLines(5);input.setGravity(Gravity.TOP);input.setPadding(dp(4),0,dp(4),0);input.setBackgroundColor(Color.TRANSPARENT);input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);input.setTypeface(regular);composer.addView(input,new LinearLayout.LayoutParams(-1,-2));gap(composer,8);
  LinearLayout toolRow=row();attachButton=action("+ Texto",false);attachButton.setTextSize(12);attachButton.setPadding(dp(10),0,dp(10),0);attachButton.setOnClickListener(v->pickText());toolRow.addView(attachButton,new LinearLayout.LayoutParams(-2,dp(40)));gapH(toolRow,6);reasonButton=action("Raciocinar",false);reasonButton.setTextSize(12);reasonButton.setPadding(dp(10),0,dp(10),0);reasonButton.setOnClickListener(v->{reasoning=!reasoning;reasonButton.setTextColor(reasoning?ACCENT:TEXT);reasonButton.setBackground(bg(reasoning?0xff39265b:SURFACE,12,LINE));reasonButton.setText(reasoning?"Raciocinar ✓":"Raciocinar");});toolRow.addView(reasonButton,new LinearLayout.LayoutParams(-2,dp(40)));toolRow.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));send=iconButton("send","Enviar mensagem");send.setBackground(gradient(0xffd4c0ff,0xff9975f1,17));send.setCompoundDrawables(null,null,null,null);send.setCompoundDrawablesWithIntrinsicBounds(null,new Glyph("send",INK,22),null,null);send.setPadding(0,dp(12),0,0);send.setOnClickListener(v->send());toolRow.addView(send,new LinearLayout.LayoutParams(dp(48),dp(46)));composer.addView(toolRow);root.addView(composer);
  TextView disclaimer=text("A IA pode errar. Confira informações importantes.",10,MUTED);disclaimer.setGravity(Gravity.CENTER);disclaimer.setPadding(0,dp(8),0,0);root.addView(disclaimer);root.requestFocus();render();
 }
 private void refreshModeLabel(){if(modeButton!=null)modeButton.setText(modeLabels[selected]+"  ▾");}
 private TextView iconButton(String symbol,String description){TextView t=action("",false);t.setPadding(0,dp(10),0,0);t.setCompoundDrawablesWithIntrinsicBounds(null,new Glyph(symbol,TEXT,22),null,null);t.setContentDescription(description);return t;}
 private class Glyph extends Drawable {
  final String kind;final int color,size;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  Glyph(String k,int c,int s){kind=k;color=c;size=dp(s);}
  @Override public int getIntrinsicWidth(){return size;}@Override public int getIntrinsicHeight(){return size;}
  @Override public void draw(Canvas c){c.save();c.translate(getBounds().left,getBounds().top);c.scale(getBounds().width()/24f,getBounds().height()/24f);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
   if("menu".equals(kind)){c.drawLine(4,6,20,6,p);c.drawLine(4,12,16,12,p);c.drawLine(4,18,20,18,p);}
   else if("plus".equals(kind)){c.drawLine(12,5,12,19,p);c.drawLine(5,12,19,12,p);}
   else if("person".equals(kind)){c.drawCircle(12,8,3.5f,p);c.drawRoundRect(5,14,19,21,3,3,p);}
   else if("send".equals(kind)){c.drawLine(12,19,12,5,p);c.drawLine(12,5,5,12,p);c.drawLine(12,5,19,12,p);}
   else if("close".equals(kind)){c.drawLine(6,6,18,18,p);c.drawLine(18,6,6,18,p);}
   else if("code".equals(kind)){c.drawLine(8,6,2,12,p);c.drawLine(2,12,8,18,p);c.drawLine(16,6,22,12,p);c.drawLine(22,12,16,18,p);c.drawLine(14,5,10,19,p);}
   else if("learn".equals(kind)){c.drawRoundRect(3,4,21,19,2,2,p);c.drawLine(12,4,12,19,p);c.drawLine(5,8,9,8,p);c.drawLine(15,8,19,8,p);}
   else if("write".equals(kind)){c.drawLine(5,19,18,6,p);c.drawLine(18,6,21,9,p);c.drawLine(21,9,8,22,p);c.drawLine(8,22,4,22,p);c.drawLine(4,22,5,19,p);}
   else if("explore".equals(kind)){c.drawCircle(12,12,9,p);c.drawLine(8,16,10,10,p);c.drawLine(10,10,16,8,p);c.drawLine(16,8,14,14,p);c.drawLine(14,14,8,16,p);}
   else if("chat".equals(kind)){c.drawRoundRect(3,4,21,18,4,4,p);c.drawLine(7,18,5,22,p);c.drawLine(5,22,12,18,p);}
   c.restore();
  }
  @Override public void setAlpha(int a){p.setAlpha(a);}@Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);}@Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
 private void chooseMode(){
  if(busy)return;
  LinearLayout body=sheet("Modelo de inteligência","Escolha como a Veyra responde.");
  String[] descriptions={"Seleciona uma opção disponível automaticamente.","Usa o provedor OpenAI quando autorizado.","Usa o provedor Claude quando autorizado."};
  for(int j=0;j<modes.length;j++){final int i=j;LinearLayout option=setting(body,modeLabels[i],descriptions[i],selected==i?"✓":"›",false);if(selected==i)option.setBackground(bg(0xff312448,16,0xff8062cf));option.setOnClickListener(v->{selected=i;refreshModeLabel();closeDialog();});}
 }
 private LinearLayout card(String symbol,String title,String desc,String prompt){
  LinearLayout card=column();card.setPadding(dp(13),dp(13),dp(13),dp(13));card.setBackground(bg(SURFACE,18,LINE));
  TextView icon=text("",12,ACCENT);icon.setCompoundDrawablesWithIntrinsicBounds(new Glyph(symbol,ACCENT,23),null,null,null);card.addView(icon,new LinearLayout.LayoutParams(-1,dp(27)));gap(card,7);card.addView(bold(title,14,TEXT));gap(card,3);card.addView(text(desc,11,MUTED));card.setOnClickListener(v->{if(!busy){input.setText(prompt);input.requestFocus();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(input,InputMethodManager.SHOW_IMPLICIT);}});return card;
 }
 private void render(){
  if(authScreen||thread==null)return;thread.removeAllViews();JSONArray msgs=active==null?new JSONArray():active.optJSONArray("messages");if(msgs==null)msgs=new JSONArray();
  if(msgs.length()==0){
   LinearLayout hero=column();hero.setGravity(Gravity.CENTER);hero.setPadding(dp(10),dp(25),dp(10),dp(18));
   ImageView logo=mark(6);logo.setBackground(gradient(0xff302147,0xff151625,29));hero.addView(logo,new LinearLayout.LayoutParams(dp(80),dp(80)));gap(hero,15);
   TextView h=bold("Sua próxima ideia\ncomeça aqui.",29,TEXT);h.setTypeface(strong);h.setGravity(Gravity.CENTER);h.setLetterSpacing(-.045f);hero.addView(h);gap(hero,7);TextView sub=text("Pergunte, crie ou descubra algo novo.",13,MUTED);sub.setGravity(Gravity.CENTER);hero.addView(sub);thread.addView(hero);
   LinearLayout r=row();r.addView(card("code","Programar","Do conceito ao código","Me ajude a desenvolver um aplicativo."),new LinearLayout.LayoutParams(0,-1,1));gapH(r,8);r.addView(card("learn","Aprender","Entenda um assunto","Explique um assunto complexo de forma simples."),new LinearLayout.LayoutParams(0,-1,1));thread.addView(r,new LinearLayout.LayoutParams(-1,dp(116)));gap(thread,8);
   LinearLayout r2=row();r2.addView(card("write","Escrever","Ideias em palavras","Ajude-me a escrever um texto profissional."),new LinearLayout.LayoutParams(0,-1,1));gapH(r2,8);r2.addView(card("explore","Explorar","Novas possibilidades","Me dê ideias criativas para um projeto."),new LinearLayout.LayoutParams(0,-1,1));thread.addView(r2,new LinearLayout.LayoutParams(-1,dp(116)));
  }
  for(int i=0;i<msgs.length();i++){
   JSONObject m=msgs.optJSONObject(i);if(m==null)continue;boolean me="user".equals(m.optString("role"));String content=m.optString("content");
   if(me){LinearLayout line=column();line.setGravity(Gravity.END);TextView you=text("Você",11,MUTED);you.setPadding(0,0,dp(4),dp(4));line.addView(you);TextView t=text(content,15,TEXT);t.setPadding(dp(15),dp(12),dp(15),dp(12));t.setMaxWidth(getResources().getDisplayMetrics().widthPixels-dp(82));t.setBackground(gradient(0xff382a55,0xff26243a,20));t.setTextIsSelectable(true);line.addView(t,new LinearLayout.LayoutParams(-2,-2));thread.addView(line);gap(thread,20);}
   else{LinearLayout item=column();item.setPadding(dp(3),dp(4),dp(3),0);LinearLayout head=row();ImageView avatar=mark(4);avatar.setBackground(bg(PANEL,11,LINE));head.addView(avatar,new LinearLayout.LayoutParams(dp(34),dp(34)));gapH(head,8);LinearLayout info=column();info.addView(bold("Veyra",14,TEXT));String p=m.optString("provider");String name="core".equals(p)?"Core":"gemini".equals(p)?"Gemini":"anthropic".equals(p)?"Claude":"openai".equals(p)?"OpenAI":"local".equals(p)?"Modo básico":"Assistente";info.addView(text(name,10,ACCENT));head.addView(info);item.addView(head);gap(item,10);TextView response=text(content,15,TEXT);response.setTextIsSelectable(true);response.setLineSpacing(dp(5),1.03f);item.addView(response);gap(item,10);
    TextView copy=action("Copiar resposta",false);copy.setTextSize(12);copy.setOnClickListener(v->{((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Resposta Veyra",content));toast("Resposta copiada.");});item.addView(copy,new LinearLayout.LayoutParams(-2,dp(40)));thread.addView(item);gap(thread,22);}
  }
  if(busy){LinearLayout pending=row();ProgressBar spin=new ProgressBar(this);spin.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(ACCENT));pending.addView(spin,new LinearLayout.LayoutParams(dp(21),dp(21)));gapH(pending,10);pending.addView(text(msgs.length()==0?"Sincronizando…":"Preparando sua resposta…",13,ACCENT));thread.addView(pending);}
  JSONObject last=msgs.length()>0?msgs.optJSONObject(msgs.length()-1):null;boolean pending=last!=null&&"user".equals(last.optString("role"));retryButton.setVisibility(!busy&&pending?View.VISIBLE:View.GONE);scroll.post(()->{if(msgsLength(active)>0)scroll.fullScroll(View.FOCUS_DOWN);else scroll.scrollTo(0,0);});
 }
 private int msgsLength(JSONObject c){JSONArray a=c==null?null:c.optJSONArray("messages");return a==null?0:a.length();}
 private void closeDialog(){if(currentDialog!=null)currentDialog.dismiss();}
 private Dialog openDialog(View content,boolean drawer){
  closeDialog();Dialog d=new Dialog(this);d.requestWindowFeature(Window.FEATURE_NO_TITLE);d.setContentView(content);Window w=d.getWindow();if(w!=null){w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.setDimAmount(.65f);w.setGravity(drawer?Gravity.START|Gravity.TOP:Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);}
  currentDialog=d;d.setOnDismissListener(v->{if(currentDialog==d)currentDialog=null;});d.show();
  if(w!=null){int screen=getResources().getDisplayMetrics().widthPixels;w.setLayout(drawer?Math.min((int)(screen*.89),dp(410)):Math.min(screen,dp(520)),drawer?-1:-2);w.setStatusBarColor(BG);w.setNavigationBarColor(BG);}
  if(ValueAnimator.areAnimatorsEnabled()){content.setAlpha(.4f);if(drawer)content.setTranslationX(-dp(32));else content.setTranslationY(dp(24));content.animate().alpha(1).translationX(0).translationY(0).setDuration(200).start();}
  return d;
 }
 private LinearLayout sheet(String title,String subtitle){
  ScrollView sc=new ScrollView(this);sc.setFillViewport(false);sc.setVerticalScrollBarEnabled(false);
  LinearLayout container=column();container.setBackground(bg(SURFACE,28,LINE));container.setPadding(dp(19),dp(12),dp(19),dp(20));
  View grip=new View(this);grip.setBackground(bg(0xff626077,3,0));LinearLayout.LayoutParams g=new LinearLayout.LayoutParams(dp(38),dp(4));g.gravity=Gravity.CENTER_HORIZONTAL;container.addView(grip,g);gap(container,15);
  LinearLayout top=row();TextView heading=bold(title,21,TEXT);heading.setTypeface(strong);top.addView(heading,new LinearLayout.LayoutParams(0,-2,1));TextView close=iconButton("close","Fechar");close.setOnClickListener(v->closeDialog());top.addView(close,new LinearLayout.LayoutParams(dp(42),dp(42)));container.addView(top);if(!subtitle.isEmpty()){gap(container,5);container.addView(text(subtitle,13,MUTED));}gap(container,16);
  sc.addView(container);openDialog(sc,false);
  return container;
 }
 private LinearLayout setting(LinearLayout parent,String title,String description,String end,boolean danger){
  LinearLayout option=row();option.setBackground(bg(PANEL,16,LINE));option.setPadding(dp(13),dp(10),dp(13),dp(10));option.setMinimumHeight(dp(60));
  LinearLayout words=column();words.addView(bold(title,14,danger?0xffffa7b7:TEXT));if(!description.isEmpty()){gap(words,2);words.addView(text(description,11,MUTED));}option.addView(words,new LinearLayout.LayoutParams(0,-2,1));if(!end.isEmpty()){gapH(option,8);option.addView(bold(end,18,ACCENT));}parent.addView(option,new LinearLayout.LayoutParams(-1,-2));gap(parent,8);return option;
 }
 private void state(boolean value){busy=value;if(!authScreen&&send!=null){send.setEnabled(!value);send.setAlpha(value?.55f:1);modeButton.setEnabled(!value);attachButton.setEnabled(!value);reasonButton.setEnabled(!value);render();}}
 private interface Task{Object work()throws Exception;}private interface Success{void done(Object output);}private interface Failure{void fail(Exception e);}
 private void work(Task task,Success success,Failure failure){executor.execute(()->{try{Object out=task.work();runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())success.done(out);});}catch(Exception e){runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())failure.fail(e);});}});}
 private String error(Exception e){return e.getMessage()==null?"Falha temporária de conexão.":e.getMessage();}
 private JSONObject obj(Object...args)throws JSONException{JSONObject j=new JSONObject();for(int i=0;i<args.length;i+=2)j.put((String)args[i],args[i+1]);return j;}
 private Object api(String path,String method,JSONObject data,boolean auth)throws Exception{
  if(auth&&session!=null&&session.optLong("expires_at",Long.MAX_VALUE)<System.currentTimeMillis()/1000+30){session=(JSONObject)api("/auth/v1/token?grant_type=refresh_token","POST",obj("refresh_token",session.optString("refresh_token")),false);store.save(session);}
  HttpURLConnection c=(HttpURLConnection)new URL(BASE+path).openConnection();try{c.setRequestMethod(method);c.setConnectTimeout(18000);c.setReadTimeout(125000);c.setRequestProperty("apikey",KEY);c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("Prefer","return=minimal");if(auth&&session!=null)c.setRequestProperty("Authorization","Bearer "+session.getString("access_token"));if(data!=null){c.setDoOutput(true);try(OutputStream out=c.getOutputStream()){out.write(data.toString().getBytes(StandardCharsets.UTF_8));}}
   int code=c.getResponseCode();InputStream stream=code>=400?c.getErrorStream():c.getInputStream();String raw=read(stream,2000000);Object value=raw.isEmpty()?new JSONObject():new JSONTokener(raw).nextValue();if(code>=400){if(code==401&&auth){session=null;store.clear();runOnUiThread(()->showAuth(false,"Sessão expirada. Entre novamente."));}JSONObject e=value instanceof JSONObject?(JSONObject)value:new JSONObject();throw new IOException(e.optString("error_description",e.optString("msg",e.optString("message",e.optString("error","Não foi possível concluir a solicitação.")))));}return value;
  }finally{c.disconnect();}
 }
 private String read(InputStream stream,int max)throws Exception{if(stream==null)return "";try(InputStream in=stream;ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(out.size()+n>max)throw new IOException("Arquivo ou resposta grande demais.");out.write(buf,0,n);}return out.toString("UTF-8");}}
 private void load()throws Exception{Object data=api("/rest/v1/veyra_conversations?select=id,title,messages,mode,updated_at&order=updated_at.desc&limit=100","GET",null,true);chats=data instanceof JSONArray?(JSONArray)data:new JSONArray();}

 private void account(){
  if(busy)return;if(session==null){showAuth(false,"");return;}
  JSONObject user=session.optJSONObject("user");String email=user==null?"Minha conta":user.optString("email","Minha conta");
  LinearLayout body=sheet("Sua conta",email);
  setting(body,"Nova conversa","Começar do zero","+",false).setOnClickListener(v->{closeDialog();newChat();});
  setting(body,"Atualizações","Veyra Alpha 0.4","›",false).setOnClickListener(v->{closeDialog();checkUpdate(true);});
  setting(body,"Site da Veyra","Conheça novidades e versões","›",false).setOnClickListener(v->{closeDialog();openUrl(WEBSITE);});
  if(active!=null){setting(body,"Compartilhar conversa","Exportar como texto","›",false).setOnClickListener(v->{closeDialog();share();});setting(body,"Excluir conversa","Remover do histórico","",true).setOnClickListener(v->{closeDialog();delete();});}
  setting(body,"Sair da conta","Encerrar a sessão","›",true).setOnClickListener(v->{closeDialog();logout();});
 }
 private void logout(){state(true);work(()->{try{api("/auth/v1/logout","POST",null,true);}catch(Exception ignored){}session=null;store.clear();chats=new JSONArray();active=null;return null;},r->{busy=false;showAuth(false,"Você saiu da conta.");},e->{state(false);toast(error(e));});}

 private void history(){
  if(busy)return;if(session==null){showAuth(false,"");return;}hideKeyboard();
  LinearLayout drawer=column();drawer.setBackground(bg(SURFACE,25,LINE));drawer.setPadding(dp(17),dp(20),dp(17),dp(16));
  LinearLayout header=row();header.addView(mark(1),new LinearLayout.LayoutParams(dp(32),dp(32)));gapH(header,8);TextView name=bold("veyra",25,TEXT);name.setTypeface(strong);header.addView(name,new LinearLayout.LayoutParams(0,-2,1));TextView x=iconButton("close","Fechar conversas");x.setOnClickListener(v->closeDialog());header.addView(x,new LinearLayout.LayoutParams(dp(42),dp(42)));drawer.addView(header);gap(drawer,20);
  TextView create=action("+  Nova conversa",true);drawer.addView(create,new LinearLayout.LayoutParams(-1,dp(48)));create.setOnClickListener(v->{closeDialog();newChat();});gap(drawer,17);
  EditText search=field("Buscar conversas",InputType.TYPE_CLASS_TEXT);search.setTextSize(14);drawer.addView(search,new LinearLayout.LayoutParams(-1,dp(48)));gap(drawer,15);
  TextView label=bold("Seu histórico",12,MUTED);drawer.addView(label);gap(drawer,8);
  ScrollView sc=new ScrollView(this);sc.setVerticalScrollBarEnabled(false);LinearLayout list=column();sc.addView(list);drawer.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  TextView footer=action("Minha conta e ajustes",false);footer.setOnClickListener(v->{closeDialog();account();});drawer.addView(footer,new LinearLayout.LayoutParams(-1,dp(47)));
  drawer.setFocusableInTouchMode(true);drawer.requestFocus();Dialog d=openDialog(drawer,true);if(d.getWindow()!=null)d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
  Runnable refresh=()->renderHistory(list,search.getText().toString(),d);refresh.run();
  search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){refresh.run();}public void afterTextChanged(Editable e){}});
  work(()->{load();return null;},r->{if(d.isShowing())refresh.run();},e->{if(d.isShowing())toast("Não foi possível atualizar o histórico.");});
 }
 private void renderHistory(LinearLayout list,String query,Dialog d){
  list.removeAllViews();String q=query.trim().toLowerCase(Locale.ROOT);int count=0;
  for(int i=0;i<chats.length();i++){JSONObject c=chats.optJSONObject(i);if(c==null)continue;String title=c.optString("title","Conversa");if(!title.toLowerCase(Locale.ROOT).contains(q))continue;count++;
   LinearLayout r=row();boolean selectedChat=active!=null&&active.optString("id").equals(c.optString("id"));r.setBackground(bg(selectedChat?0xff312448:PANEL,13,selectedChat?0xff68549e:LINE));r.setPadding(dp(11),dp(10),dp(11),dp(10));
   TextView icon=text("",12,ACCENT);icon.setCompoundDrawablesWithIntrinsicBounds(new Glyph("chat",selectedChat?ACCENT:MUTED,20),null,null,null);r.addView(icon,new LinearLayout.LayoutParams(dp(25),dp(24)));gapH(r,7);LinearLayout words=column();TextView t=bold(title,13,TEXT);t.setMaxLines(2);t.setEllipsize(TextUtils.TruncateAt.END);words.addView(t);String date=c.optString("updated_at","");if(date.length()>=10){String formatted=date.substring(8,10)+"/"+date.substring(5,7)+"/"+date.substring(0,4);words.addView(text(formatted,10,MUTED));}r.addView(words,new LinearLayout.LayoutParams(0,-2,1));list.addView(r,new LinearLayout.LayoutParams(-1,-2));gap(list,7);
   r.setOnClickListener(v->{if(busy)return;d.dismiss();active=c;String m=active.optString("mode");for(int j=0;j<modes.length;j++)if(modes[j].equals(m))selected=j;refreshModeLabel();input.setText("");attachmentName=null;attachmentText=null;attachButton.setText("+ Texto");status("");render();});
  }
  if(count==0){TextView empty=text(q.isEmpty()?"Suas conversas aparecerão aqui.":"Nenhuma conversa encontrada.",13,MUTED);empty.setPadding(dp(6),dp(15),dp(6),dp(15));list.addView(empty);}
 }
 private void newChat(){active=null;input.setText("");attachmentName=null;attachmentText=null;attachButton.setText("+ Texto");status("");render();}
 private void share(){if(active==null)return;JSONArray m=active.optJSONArray("messages");StringBuilder b=new StringBuilder();for(int i=0;i<m.length();i++){JSONObject x=m.optJSONObject(i);if(x!=null)b.append("user".equals(x.optString("role"))?"Você:\n":"Veyra:\n").append(x.optString("content")).append("\n\n");}Intent send=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,b.toString());startActivity(Intent.createChooser(send,"Compartilhar conversa"));}

 private void delete(){
  if(active==null)return;String id=active.optString("id");
  LinearLayout body=sheet("Excluir conversa?","Ela também será apagada do histórico sincronizado.");
  setting(body,"Excluir permanentemente","","",true).setOnClickListener(v->{closeDialog();state(true);work(()->{api("/rest/v1/veyra_conversations?id=eq."+Uri.encode(id),"DELETE",null,true);load();return null;},r->{state(false);newChat();},e->{state(false);status(error(e));});});
  TextView cancel=action("Cancelar",false);body.addView(cancel);cancel.setOnClickListener(v->closeDialog());
 }
 private void save(JSONObject c,boolean create)throws Exception{JSONObject payload=obj("title",c.getString("title"),"messages",c.getJSONArray("messages"),"mode",c.getString("mode"),"updated_at",Instant.now().toString());if(create)payload.put("id",c.getString("id"));api("/rest/v1/veyra_conversations"+(create?"":"?id=eq."+Uri.encode(c.getString("id"))),create?"POST":"PATCH",payload,true);}
 private void answer(JSONObject c)throws Exception{JSONArray messages=c.getJSONArray("messages"),recent=new JSONArray();for(int i=Math.max(0,messages.length()-24);i<messages.length();i++)recent.put(messages.get(i));JSONObject a=(JSONObject)api("/functions/v1/veyra-chat","POST",obj("mode",c.getString("mode"),"messages",recent,"reasoning",reasoning),true);String response=a.optString("text");if(response.trim().isEmpty())throw new IOException("Resposta vazia do modelo.");messages.put(obj("role","assistant","content",response,"provider",a.optString("provider"),"model",a.optString("model")));save(c,false);}
 private void send(){if(busy)return;if(session==null){showAuth(false,"Entre para conversar.");return;}String prompt=input.getText().toString().trim();if(prompt.isEmpty())return;if(prompt.length()>12000){status("Mensagem muito longa.");return;}String full=prompt+(attachmentText==null?"":"\n\nArquivo anexado: "+attachmentName+"\n"+attachmentText);try{boolean created=active==null;if(created)active=obj("id",UUID.randomUUID().toString(),"title",prompt.substring(0,Math.min(90,prompt.length())),"messages",new JSONArray(),"mode",modes[selected]);JSONObject c=active;c.put("mode",modes[selected]);JSONArray msgs=c.getJSONArray("messages");if(msgs.length()>0&&"user".equals(msgs.optJSONObject(msgs.length()-1).optString("role"))&&full.equals(msgs.optJSONObject(msgs.length()-1).optString("content"))){input.setText("");retry();return;}msgs.put(obj("role","user","content",full));input.setText("");attachmentText=null;attachmentName=null;attachButton.setText("+ Texto");hideKeyboard();status("");state(true);work(()->{try{save(c,created);}catch(Exception e){msgs.remove(msgs.length()-1);if(created)active=null;throw e;}answer(c);return null;},r->{state(false);},e->{state(false);status(error(e));});}catch(Exception e){status(error(e));}}
 private void retry(){if(busy||active==null||session==null)return;JSONObject c=active;JSONArray msgs=c.optJSONArray("messages");if(msgs==null||msgs.length()==0||!"user".equals(msgs.optJSONObject(msgs.length()-1).optString("role")))return;try{c.put("mode",modes[selected]);}catch(Exception ignored){}state(true);status("");work(()->{answer(c);return null;},r->state(false),e->{state(false);status(error(e));});}
 private void hideKeyboard(){((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(input.getWindowToken(),0);}
 private void pickText(){if(attachmentText!=null){attachmentName=null;attachmentText=null;attachButton.setText("+ Texto");return;}Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("text/*");i.addCategory(Intent.CATEGORY_OPENABLE);try{startActivityForResult(i,FILE_REQUEST);}catch(Exception e){toast("Não foi possível abrir os arquivos.");}}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==FILE_REQUEST&&result==RESULT_OK&&data!=null&&data.getData()!=null){Uri u=data.getData();try{attachmentText=read(getContentResolver().openInputStream(u),20000);attachmentName="Texto anexado";attachButton.setText("Texto ×");}catch(Exception e){toast("Anexe um arquivo de texto com até 20 KB.");}}}
 private long version(){try{PackageInfo p=getPackageManager().getPackageInfo(getPackageName(),0);return Build.VERSION.SDK_INT>=28?p.getLongVersionCode():p.versionCode;}catch(Exception e){return 4;}}
 private boolean validDownload(String address){try{Uri u=Uri.parse(address);return "https".equals(u.getScheme())&&"veyraaigg.netlify.app".equals(u.getHost())&&u.getUserInfo()==null&&u.getPath()!=null&&u.getPath().startsWith("/downloads/")&&u.getPath().endsWith(".apk");}catch(Exception e){return false;}}
 private void checkUpdate(boolean manual){if(updateChecking){if(manual)toast("Verificando atualizações…");return;}if(!manual&&System.currentTimeMillis()-lastUpdate<21600000)return;updateChecking=true;lastUpdate=System.currentTimeMillis();if(manual)toast("Verificando atualizações…");updater.execute(()->{try{HttpURLConnection c=(HttpURLConnection)new URL(RELEASE).openConnection();c.setConnectTimeout(8000);c.setReadTimeout(9000);c.setUseCaches(false);c.setInstanceFollowRedirects(false);JSONObject info;try{if(c.getResponseCode()!=200)throw new IOException();info=new JSONObject(read(c.getInputStream(),16000));}finally{c.disconnect();}long v=info.optLong("versionCode",0);if(!getPackageName().equals(info.optString("packageName"))||!validDownload(info.optString("downloadUrl"))||v<1)throw new IOException();runOnUiThread(()->{updateChecking=false;if(isFinishing()||isDestroyed())return;update=v>version()?info:null;refreshUpdateBar();if(update!=null&&(manual||shownUpdate!=v)&&(currentDialog==null||!currentDialog.isShowing())){shownUpdate=(int)v;showUpdate();}else if(manual)toast("Você já está na versão mais recente publicada.");});}catch(Exception e){runOnUiThread(()->{updateChecking=false;if(manual&&!isFinishing())toast("Não foi possível consultar a versão. Tente novamente mais tarde.");});}});}
 private void refreshUpdateBar(){if(updateBar==null)return;updateBar.removeAllViews();updateBar.setVisibility(update==null?View.GONE:View.VISIBLE);if(update==null)return;updateBar.setBackground(bg(0xff36264f,12,0xff685296));updateBar.setPadding(dp(12),dp(9),dp(9),dp(9));TextView info=bold("Nova versão "+update.optString("versionName")+" disponível",13,TEXT);updateBar.addView(info,new LinearLayout.LayoutParams(0,-2,1));TextView b=action("Atualizar",true);updateBar.addView(b);b.setOnClickListener(v->showUpdate());}

 private void showUpdate(){
  if(update==null)return;String url=update.optString("downloadUrl");LinearLayout body=sheet("Uma nova Veyra chegou","Versão "+update.optString("versionName"));body.addView(text(update.optString("notes",""),14,TEXT));gap(body,12);body.addView(text("O Android solicitará sua confirmação antes de instalar.",12,MUTED));gap(body,16);
  TextView download=action("Baixar atualização",true);body.addView(download);download.setOnClickListener(v->{closeDialog();if(validDownload(url))openUrl(url);});gap(body,8);TextView later=action("Agora não",false);body.addView(later);later.setOnClickListener(v->closeDialog());
 }
 private void openUrl(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){toast("Não foi possível abrir o navegador.");}}
 @Override protected void onResume(){super.onResume();if(store!=null&&!introRunning)checkUpdate(false);}
 @Override protected void onDestroy(){introRunning=false;if(introAnimator!=null)introAnimator.cancel();closeDialog();super.onDestroy();executor.shutdownNow();updater.shutdownNow();}
}
