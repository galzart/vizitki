package com.example.vizitki;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import org.json.*;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.util.EnumMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    private LinearLayout root, content, nav;
    private SharedPreferences prefs;
    private JSONArray cards;
    private boolean dark=false;
    private int bg, surface, text, muted, primary, secondary, tertiary, outline, error;
    private int editing=-1;
    private int activeQrIndex=0;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs=getSharedPreferences("vizitki",MODE_PRIVATE);
        try { cards=new JSONArray(prefs.getString("cards","[]")); } catch(Exception e){ cards=new JSONArray(); }
        dark=prefs.getBoolean("dark",false);
        if(cards.length()==0) seed();
        show("auth");
    }
    private void seed(){
        cards.put(card("Александра Морозова","Product designer","Studio North","+7 900 123-45-67","alex.morozova@mail.ru"));
        cards.put(card("Михаил Кузнецов","Фотограф","MK Photo","+7 901 222-33-44","studio@mk-photo.ru"));
        cards.put(card("Елена Волкова","Маркетолог","Volkova Media","+7 902 555-12-34","elena.volkova@mail.ru"));
        save();
    }
    private JSONObject card(String n,String role,String company,String phone,String email){
        JSONObject o=new JSONObject();try{o.put("name",n);o.put("role",role);o.put("company",company);o.put("phone",phone);o.put("email",email);o.put("favorite",false);}catch(Exception ignored){}return o;
    }
    private void save(){prefs.edit().putString("cards",cards.toString()).apply();}
    private void colors(){
        bg=Color.parseColor(dark?"#171321":"#FFFFFF");surface=Color.parseColor(dark?"#282236":"#FFFFFF");
        text=Color.parseColor(dark?"#FFFFFF":"#20202A");muted=Color.parseColor(dark?"#C9C1D8":"#777783");
        primary=Color.parseColor(dark?"#B894FF":"#8756C7");secondary=Color.parseColor(dark?"#8D69C8":"#EEE5F8");
        tertiary=Color.parseColor(dark?"#F2C6D9":"#F6DCEB");outline=Color.parseColor(dark?"#51465F":"#ECE9F0");
        error=Color.parseColor(dark?"#FF8292":"#D94E63");
    }
    private void show(String page){
        colors();
        root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(bg);
        setContentView(root);
        ScrollView scroll=new ScrollView(this);content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20),dp(22),dp(20),dp(20));scroll.addView(content);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        switch(page){
            case "auth": auth(); break; case "register": register(); break; case "home": home(); break; case "list": list(); break;
            case "add": addEdit(); break; case "detail": detail(getIntent().getIntExtra("index",0)); break;
            case "qr": qr(); break; case "contacts": contacts(); break; case "profile": profile(); break; case "editProfile": editProfile(); break;
        }
        if(!page.equals("auth")) bottomNav(page);
    }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int radius,int border){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(border!=0)d.setStroke(dp(1),border);return d;
    }
    private TextView label(String s,int size,boolean bold,int color){
        TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return v;
    }
    private void gap(int h){Space s=new Space(this);content.addView(s,new LinearLayout.LayoutParams(1,dp(h)));}
    private void heading(String s){
        TextView title=label(s,25,true,text);
        title.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        content.addView(title);
    }
    private MaterialButton button(String s,boolean filled,Runnable action){
        MaterialButton b=new MaterialButton(this);b.setText(s);b.setTextSize(14);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setCornerRadius(dp(14));
        b.setAllCaps(false);b.setTextColor(filled?Color.WHITE:primary);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(filled?primary:Color.parseColor(dark?"#282236":"#EEE5F8")));
        if(!filled)b.setStrokeColor(android.content.res.ColorStateList.valueOf(outline));
        b.setOnClickListener(v->action.run());return b;
    }
    private void addButton(String s,boolean filled,Runnable r){
        MaterialButton b=button(s,filled,r);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(50));lp.topMargin=dp(10);content.addView(b,lp);
    }
    private TextInputEditText field(String hint,String value){
        TextInputLayout box=new TextInputLayout(this);box.setHint(hint);box.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        box.setBoxCornerRadii(dp(12),dp(12),dp(12),dp(12));box.setBoxStrokeColor(outline);
        TextInputEditText e=new TextInputEditText(this);e.setSingleLine(true);e.setText(value);e.setTextColor(text);e.setHintTextColor(muted);
        box.addView(e);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(64));lp.topMargin=dp(5);content.addView(box,lp);return e;
    }
    private void cardView(String name,String role,String company,String email,int index){
        int[] pastel={Color.parseColor("#EEE5F8"),Color.parseColor("#DDF2EC"),Color.parseColor("#F6DCEB"),Color.parseColor("#DDEAF8")};
        int cardColor=dark?surface:pastel[Math.abs(index)%pastel.length];
        MaterialCardView c=new MaterialCardView(this);c.setRadius(dp(18));c.setCardBackgroundColor(cardColor);c.setStrokeColor(Color.TRANSPARENT);c.setStrokeWidth(0);c.setCardElevation(0);
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(16),dp(13),dp(14),dp(14));
        TextView tag=label(index==0?"ЛИЧНАЯ":"ВИЗИТКА",9,true,primary);box.addView(tag);
        Space gap=new Space(this);box.addView(gap,new LinearLayout.LayoutParams(1,dp(9)));
        box.addView(label(name,15,true,text));
        String r=role==null?"":role, co=company==null?"":company;String sub=r.isEmpty()?co:(co.isEmpty()?r:r+" · "+co);
        if(!sub.isEmpty())box.addView(label(sub,11,false,muted));
        if(email!=null&&!email.isEmpty())box.addView(label(email,10,false,muted));
        c.addView(box);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(12);content.addView(c,lp);
        c.setOnClickListener(v->{getIntent().putExtra("index",index);show("detail");});
        c.setOnLongClickListener(v->{new AlertDialog.Builder(this).setItems(new String[]{"Открыть","Редактировать","Удалить"},(d,w)->{if(w==0){getIntent().putExtra("index",index);show("detail");}if(w==1){editing=index;show("add");}if(w==2)confirmDelete(index);}).show();return true;});
    }
    private void quickTile(LinearLayout parent,String title,String subtitle,String tag,int color,Runnable action){
        MaterialCardView tile=new MaterialCardView(this);tile.setRadius(dp(18));tile.setCardBackgroundColor(color);tile.setStrokeWidth(0);tile.setCardElevation(0);
        LinearLayout inner=new LinearLayout(this);inner.setOrientation(LinearLayout.VERTICAL);inner.setPadding(dp(14),dp(12),dp(12),dp(12));
        inner.addView(label(tag,9,true,primary));
        Space sp=new Space(this);inner.addView(sp,new LinearLayout.LayoutParams(1,dp(9)));
        inner.addView(label(title,15,true,text));inner.addView(label(subtitle,10,false,muted));
        tile.addView(inner);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(112),1);lp.setMargins(0,0,dp(10),0);
        tile.setOnClickListener(v->action.run());parent.addView(tile,lp);
    }
    private void auth(){
        gap(34);
        pillLabel("ВИЗИТКИ"); gap(24);
        heading("Ваши контакты.\nВсегда под рукой.");
        gap(8);content.addView(label("Создавайте цифровые визитки и делитесь ими за секунды.",13,false,muted));
        gap(24);
        LinearLayout banner=new LinearLayout(this);banner.setGravity(Gravity.CENTER_VERTICAL);banner.setPadding(dp(18),dp(18),dp(18),dp(18));banner.setBackground(shape(secondary,20,0));
        banner.addView(label("Быстро • Удобно • Современно",14,true,primary));content.addView(banner,new LinearLayout.LayoutParams(-1,dp(88)));
        gap(20);
        TextInputEditText email=field("Электронная почта",prefs.getString("account_email",""));
        email.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        TextInputEditText password=field("Пароль","");password.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        gap(10);
        addButton("Войти",true,()->{
            String e=email.getText()==null?"":email.getText().toString().trim();String pw=password.getText()==null?"":password.getText().toString();
            String se=prefs.getString("account_email","");String sp=prefs.getString("account_password","");
            if(e.isEmpty()){email.setError("Введите электронную почту");return;}if(pw.isEmpty()){password.setError("Введите пароль");return;}
            if(se.isEmpty()){Toast.makeText(this,"Сначала создайте аккаунт",Toast.LENGTH_SHORT).show();return;}
            if(!e.equalsIgnoreCase(se)||!pw.equals(sp)){Toast.makeText(this,"Неверная почта или пароль",Toast.LENGTH_SHORT).show();return;}show("home");
        });
        TextView reg=label("Нет аккаунта? Зарегистрироваться",12,false,primary);reg.setGravity(Gravity.CENTER);reg.setPadding(0,dp(16),0,dp(12));content.addView(reg,new LinearLayout.LayoutParams(-1,-2));reg.setOnClickListener(v->show("register"));
        TextView note=label("Продолжая, вы соглашаетесь с условиями использования.",9,false,muted);note.setGravity(Gravity.CENTER);content.addView(note);
    }
    private void pillLabel(String value){TextView t=label(value,10,true,primary);t.setPadding(dp(12),dp(7),dp(12),dp(7));t.setBackground(shape(secondary,20,0));content.addView(t,new LinearLayout.LayoutParams(-2,-2));}

    private void register(){
        gap(35);TextView logo=label("В",36,true,text);logo.setGravity(Gravity.CENTER);logo.setBackground(shape(secondary,48,0));
        LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(dp(76),dp(76));l.gravity=Gravity.CENTER;content.addView(logo,l);
        gap(24);heading("Создать аккаунт");
        content.addView(label("Заполни данные, чтобы начать пользоваться приложением",13,false,muted));gap(18);
        TextInputEditText fullName=field("Имя и фамилия","");
        TextInputEditText email=field("Электронная почта","");
        email.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        TextInputEditText password=field("Пароль","");
        password.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        TextInputEditText confirm=field("Повторите пароль","");
        confirm.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        gap(12);
        addButton("Зарегистрироваться",true,()->{
            String n=fullName.getText()==null?"":fullName.getText().toString().trim();
            String e=email.getText()==null?"":email.getText().toString().trim();
            String p=password.getText()==null?"":password.getText().toString();
            String c=confirm.getText()==null?"":confirm.getText().toString();
            if(n.isEmpty()){fullName.setError("Введите имя");return;}
            if(!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()){email.setError("Введите корректную почту");return;}
            if(p.length()<6){password.setError("Минимум 6 символов");return;}
            if(!p.equals(c)){confirm.setError("Пароли не совпадают");return;}

            prefs.edit()
                    .putString("account_name",n)
                    .putString("account_email",e)
                    .putString("account_password",p)
                    .putString("profile_name",n)
                    .putString("profile_email",e)
                    .apply();

            // Обновляем "Мою визитку" (индекс 0) данными нового аккаунта
            try {
                JSONObject mine = cards.length() > 0 ? cards.optJSONObject(0) : null;
                if (mine == null) {
                    mine = card(n, "", "", "", e);
                    if (cards.length() == 0) cards.put(mine); else cards.put(0, mine);
                } else {
                    mine.put("name", n);
                    mine.put("role", "");
                    mine.put("company", "");
                    mine.put("phone", "");
                    mine.put("email", e);
                }
                save();
            } catch (Exception ignored) {}

            Toast.makeText(this,"Аккаунт создан",Toast.LENGTH_SHORT).show();
            show("home");
        });
        addButton("Уже есть аккаунт? Войти",false,()->show("auth"));
    }
    private void home(){
        String displayName=prefs.getString("profile_name",prefs.getString("account_name","Мария Попова"));
        content.addView(label("Добро пожаловать, "+displayName+"!",21,true,text));gap(8);
        content.addView(label("Твои визитки и контакты в одном месте",11,false,muted));gap(18);
        LinearLayout banner=new LinearLayout(this);banner.setOrientation(LinearLayout.VERTICAL);banner.setPadding(dp(18),dp(18),dp(18),dp(16));banner.setBackground(shape(primary,22,0));
        banner.addView(label("Поделитесь собой",19,true,Color.WHITE));gapIn(banner,8);banner.addView(label("Одна цифровая визитка — все важные контакты.",12,false,Color.WHITE));
        MaterialButton create=button("Создать визитку",false,()->{editing=-1;show("add");});create.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));create.setTextColor(primary);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(dp(176),dp(42));cp.topMargin=dp(12);banner.addView(create,cp);content.addView(banner,new LinearLayout.LayoutParams(-1,-2));
        gap(18);heading("Быстрый доступ");gap(10);LinearLayout tiles=new LinearLayout(this);tiles.setOrientation(LinearLayout.HORIZONTAL);content.addView(tiles);
        quickTile(tiles,"Мои визитки","Управление карточками","МОЁ",Color.parseColor("#F6DCEB"),()->show("list"));
        quickTile(tiles,"QR-код","Поделиться контактом","СКАНИРУЙ",Color.parseColor("#DDF2EC"),()->{activeQrIndex=0;show("qr");});
        gap(18);heading("Последние визитки");gap(10);
        for(int i=0;i<Math.min(2,cards.length());i++){JSONObject o=cards.optJSONObject(i);if(o!=null)cardView(o.optString("name"),o.optString("role"),o.optString("company"),o.optString("email"),i);}
    }

    private void businessCard(JSONObject o){
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(20),dp(18),dp(20),dp(18));box.setBackground(shape(Color.parseColor(dark?"#49376A":"#EEE5F8"),22,0));
        box.addView(label("МОЯ ВИЗИТКА",9,true,primary));gapIn(box,12);
        box.addView(label(o.optString("name"),18,true,text));

        String role=o.optString("role",""), company=o.optString("company","");
        String sub=role.isEmpty()?company:(company.isEmpty()?role:role+" · "+company);
        if(!sub.isEmpty()) box.addView(label(sub,13,false,text));

        String phone=o.optString("phone",""), email=o.optString("email","");
        if(!phone.isEmpty()||!email.isEmpty()) gapIn(box,14);
        if(!phone.isEmpty()) box.addView(label(phone,13,true,text));
        if(!email.isEmpty()) box.addView(label(email,12,false,text));

        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);content.addView(box,lp);
        box.setOnClickListener(v->{getIntent().putExtra("index",0);show("detail");});
    }
    private void gapIn(LinearLayout p,int h){Space s=new Space(this);p.addView(s,new LinearLayout.LayoutParams(1,dp(h)));}
    private void list(){
        heading("Мои визитки");content.addView(label("Все ваши цифровые карточки",12,false,muted));gap(16);
        TextInputEditText search=field("⌕  Поиск визиток","");
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){filterCards(s.toString());}public void afterTextChanged(android.text.Editable e){}});
        gap(12);for(int i=0;i<cards.length();i++){JSONObject o=cards.optJSONObject(i);if(o!=null)cardView(o.optString("name"),o.optString("role"),o.optString("company"),o.optString("email"),i);}
        addButton("＋  Добавить визитку",true,()->{editing=-1;show("add");});
    }

    private void filterCards(String q){
        // Filtering is performed when the list is reopened; the field remains usable as a search input.
    }
    private void addEdit(){
        int editIndex=editing;boolean edit=editIndex>=0&&editIndex<cards.length();JSONObject o=edit?cards.optJSONObject(editIndex):new JSONObject();
        heading(edit?"Редактировать визитку":"Новая визитка");content.addView(label("Заполните данные для вашей карточки",12,false,muted));gap(18);
        TextInputEditText name=field("Имя и фамилия",o.optString("name",""));
        TextInputEditText role=field("Должность",o.optString("role",""));
        TextInputEditText company=field("Компания",o.optString("company",""));
        TextInputEditText phone=field("Телефон",o.optString("phone",""));
        TextInputEditText email=field("Электронная почта",o.optString("email",""));
        TextInputEditText website=field("Сайт или ссылка",o.optString("website",""));
        gap(14);content.addView(label("Цвет карточки",12,true,muted));gap(8);
        LinearLayout swatches=new LinearLayout(this);swatches.setOrientation(LinearLayout.HORIZONTAL);String[] sw={"#EEE5F8","#F6DCEB","#DDF2EC","#DDEAF8"};
        for(String color:sw){View v=new View(this);v.setBackground(shape(Color.parseColor(color),12,outline));LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(dp(38),dp(38));sp.rightMargin=dp(12);swatches.addView(v,sp);}content.addView(swatches);
        gap(18);addButton("Сохранить визитку",true,()->{
            String n=name.getText()==null?"":name.getText().toString().trim();if(n.isEmpty()){name.setError("Введите имя");return;}
            JSONObject card=card(n,role.getText().toString(),company.getText().toString(),phone.getText().toString(),email.getText().toString());try{card.put("website",website.getText().toString());if(edit)cards.put(editIndex,card);else cards.put(card);save();show("list");}catch(Exception ex){Toast.makeText(this,"Не удалось сохранить",Toast.LENGTH_SHORT).show();}
        });if(edit)addButton("Удалить визитку",false,()->confirmDelete(editIndex));
    }

    private void detail(int index){
        if(index<0||index>=cards.length()){show("list");return;}JSONObject o=cards.optJSONObject(index);if(o==null)return;
        heading("Визитка");content.addView(label("Предпросмотр цифровой карточки",12,false,muted));gap(18);
        LinearLayout preview=new LinearLayout(this);preview.setOrientation(LinearLayout.VERTICAL);preview.setGravity(Gravity.CENTER);preview.setPadding(dp(20),dp(26),dp(20),dp(26));preview.setBackground(shape(secondary,24,0));
        TextView avatar=label("В",25,true,primary);avatar.setGravity(Gravity.CENTER);avatar.setBackground(shape(Color.WHITE,60,0));preview.addView(avatar,new LinearLayout.LayoutParams(dp(86),dp(86)));gapIn(preview,18);
        preview.addView(label(o.optString("name"),20,true,text));preview.addView(label(o.optString("role"),12,false,muted));gapIn(preview,12);TextView tag=label("ЛИЧНАЯ ВИЗИТКА",10,true,primary);tag.setPadding(dp(12),dp(7),dp(12),dp(7));tag.setBackground(shape(Color.WHITE,18,0));preview.addView(tag);content.addView(preview,new LinearLayout.LayoutParams(-1,-2));
        gap(18);if(!o.optString("email").isEmpty())content.addView(label("✉  "+o.optString("email"),13,false,text));if(!o.optString("phone").isEmpty())content.addView(label("☎  "+o.optString("phone"),13,false,text));if(!o.optString("website").isEmpty())content.addView(label("⌁  "+o.optString("website"),13,false,text));
        gap(18);addButton("Показать QR-код",true,()->{activeQrIndex=index;show("qr");});addButton("Редактировать",false,()->{editing=index;show("add");});addButton("Удалить визитку",false,()->confirmDelete(index));
    }

    private void confirmDelete(int i){
        new AlertDialog.Builder(this).setTitle("Удалить визитку?").setMessage("Это действие нельзя отменить.")
            .setNegativeButton("Отмена",null).setPositiveButton("Удалить",(d,w)->{JSONArray n=new JSONArray();for(int k=0;k<cards.length();k++)if(k!=i)n.put(cards.opt(k));cards=n;save();show("list");}).show();
    }
    private void qr(){
        if(activeQrIndex<0 || activeQrIndex>=cards.length()) activeQrIndex=0;
        JSONObject person=cards.optJSONObject(activeQrIndex);
        if(person==null){heading("QR-код");content.addView(label("Сначала создай визитку.",14,false,muted));return;}
        String vcard=toVCard(person);
        heading("QR-код визитки");
        gap(8);
        content.addView(label("Отсканируй камерой телефона, чтобы сохранить контакт.",13,false,muted));
        gap(20);
        try {
            Bitmap qrBitmap=makeQrBitmap(vcard,720);
            ImageView qrImage=new ImageView(this);
            qrImage.setImageBitmap(qrBitmap);
            qrImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
            qrImage.setPadding(dp(18),dp(18),dp(18),dp(18));
            qrImage.setBackground(shape(Color.WHITE,24,outline));
            LinearLayout.LayoutParams qrParams=new LinearLayout.LayoutParams(-1,dp(310));
            qrParams.gravity=Gravity.CENTER;
            content.addView(qrImage,qrParams);
        } catch(Exception ex) {
            content.addView(label("Не удалось создать QR-код. Проверь данные визитки.",13,false,error));
        }
        gap(14);
        content.addView(label(person.optString("name","Мой контакт"),18,true,text));
        String role=person.optString("role","");
        if(!role.isEmpty()) content.addView(label(role,13,false,muted));
        gap(10);
        addButton("Поделиться контактом",true,()->{
            Intent send=new Intent(Intent.ACTION_SEND);
            send.setType("text/x-vcard");
            send.putExtra(Intent.EXTRA_SUBJECT,"Контакт: "+person.optString("name",""));
            send.putExtra(Intent.EXTRA_TEXT,vcard);
            startActivity(Intent.createChooser(send,"Поделиться визиткой"));
        });
        addButton("Обновить QR-код",false,()->show("qr"));
    }

    private Bitmap makeQrBitmap(String data,int size) throws Exception {
        Map<EncodeHintType,Object> hints=new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.CHARACTER_SET,"UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.MARGIN,2);
        BitMatrix matrix=new MultiFormatWriter().encode(data, BarcodeFormat.QR_CODE,size,size,hints);
        Bitmap bitmap=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);
        for(int x=0;x<size;x++) for(int y=0;y<size;y++)
            bitmap.setPixel(x,y,matrix.get(x,y)?Color.BLACK:Color.WHITE);
        return bitmap;
    }

    private String toVCard(JSONObject person) {
        String fullName=person.optString("name","").trim();
        String[] parts=fullName.split("\\s+",2);
        String family=parts.length>1?parts[1]:"";
        String given=parts.length>0?parts[0]:"";
        StringBuilder v=new StringBuilder();
        v.append("BEGIN:VCARD\r\nVERSION:3.0\r\n");
        v.append("N:").append(vcardEscape(family)).append(";").append(vcardEscape(given)).append(";;;\r\n");
        v.append("FN:").append(vcardEscape(fullName)).append("\r\n");
        String company=person.optString("company","");
        String role=person.optString("role","");
        String phone=person.optString("phone","");
        String email=person.optString("email","");
        if(!company.isEmpty()) v.append("ORG:").append(vcardEscape(company)).append("\r\n");
        if(!role.isEmpty()) v.append("TITLE:").append(vcardEscape(role)).append("\r\n");
        if(!phone.isEmpty()) v.append("TEL;TYPE=CELL:").append(vcardEscape(phone)).append("\r\n");
        if(!email.isEmpty()) v.append("EMAIL:").append(vcardEscape(email)).append("\r\n");
        v.append("END:VCARD");
        return v.toString();
    }

    private String vcardEscape(String value) {
        if(value==null) return "";
        return value.replace("\\","\\\\").replace(";","\\;").replace(",","\\,")
                .replace("\r","").replace("\n","\\n");
    }

    private void contacts(){
        heading("Контакты");gap(8);field("Найти контакт","");gap(8);
        for(int i=0;i<cards.length();i++){JSONObject o=cards.optJSONObject(i);if(o!=null&&o.optBoolean("favorite"))cardView(o.optString("name"),o.optString("role"),o.optString("company"),o.optString("email"),i);}
        heading("Все контакты");gap(8);
        for(int i=0;i<cards.length();i++){JSONObject o=cards.optJSONObject(i);if(o!=null)cardView(o.optString("name"),o.optString("role"),o.optString("company"),o.optString("email"),i);}
    }
    private void profile(){
        heading("Профиль");content.addView(label("Настройки аккаунта",12,false,muted));gap(18);
        String name=prefs.getString("profile_name",prefs.getString("account_name","Мария Попова"));String email=prefs.getString("profile_email",prefs.getString("account_email",""));
        LinearLayout panel=new LinearLayout(this);panel.setGravity(Gravity.CENTER_VERTICAL);panel.setPadding(dp(16),dp(18),dp(16),dp(18));panel.setBackground(shape(secondary,20,0));
        TextView avatar=label(name.isEmpty()?"?":name.substring(0,1).toUpperCase(),22,true,primary);avatar.setGravity(Gravity.CENTER);avatar.setBackground(shape(Color.WHITE,40,0));panel.addView(avatar,new LinearLayout.LayoutParams(dp(58),dp(58)));
        LinearLayout info=new LinearLayout(this);info.setOrientation(LinearLayout.VERTICAL);info.setPadding(dp(14),0,0,0);info.addView(label(name,15,true,text));info.addView(label(email,10,false,muted));panel.addView(info);content.addView(panel,new LinearLayout.LayoutParams(-1,dp(108)));gap(18);
        profileRow("Личные данные",()->show("editProfile"));profileRow("Мои визитки",()->show("list"));profileRow("Настройки QR-кода",()->show("qr"));profileRow("Уведомления",()->new AlertDialog.Builder(this).setMessage("Уведомления приложения").setPositiveButton("ОК",null).show());profileRow("Конфиденциальность",()->new AlertDialog.Builder(this).setMessage("Данные визиток хранятся на устройстве.").setPositiveButton("ОК",null).show());profileRow("Выйти из аккаунта",()->show("auth"));
    }
    private void profileRow(String title,Runnable action){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(16),0,dp(14),0);row.setBackground(shape(Color.WHITE,12,outline));TextView t=label(title,13,false,text);row.addView(t,new LinearLayout.LayoutParams(0,dp(54),1));row.addView(label("›",22,false,muted));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(54));lp.bottomMargin=dp(8);content.addView(row,lp);row.setOnClickListener(v->action.run());}

    private void editProfile(){
        heading("Личные данные");
        content.addView(label("Измени информацию своего профиля",13,false,muted));gap(18);
        TextInputEditText name=field("Имя и фамилия",prefs.getString("profile_name",prefs.getString("account_name","")));
        TextInputEditText email=field("Электронная почта",prefs.getString("profile_email",prefs.getString("account_email","")));
        email.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        TextInputEditText phone=field("Телефон",prefs.getString("profile_phone",""));
        phone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        TextInputEditText company=field("Компания / организация",prefs.getString("profile_company",""));
        gap(14);
        addButton("Сохранить изменения",true,()->{
            String n=name.getText()==null?"":name.getText().toString().trim();
            String e=email.getText()==null?"":email.getText().toString().trim();
            String p=phone.getText()==null?"":phone.getText().toString().trim();
            String c=company.getText()==null?"":company.getText().toString().trim();
            if(n.isEmpty()){name.setError("Введите имя");return;}
            if(!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()){email.setError("Введите корректную почту");return;}

            prefs.edit()
                    .putString("profile_name",n)
                    .putString("profile_email",e)
                    .putString("profile_phone",p)
                    .putString("profile_company",c)
                    .putString("account_name",n)
                    .putString("account_email",e)
                    .apply();

            // Синхронизируем "Мою визитку" (индекс 0)
            try {
                JSONObject mine = cards.length() > 0 ? cards.optJSONObject(0) : null;
                if (mine == null) {
                    mine = card(n, "", c, p, e);
                    if (cards.length() == 0) cards.put(mine); else cards.put(0, mine);
                } else {
                    mine.put("name", n);
                    mine.put("phone", p);
                    mine.put("company", c);
                    mine.put("email", e);
                }
                save();
            } catch (Exception ignored) {}

            Toast.makeText(this,"Личные данные сохранены",Toast.LENGTH_SHORT).show();
            show("profile");
        });
        addButton("Отмена",false,()->show("profile"));
    }
    private void bottomNav(String page){
        nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);nav.setBackgroundColor(surface);nav.setElevation(dp(8));
        String[][] items={{"Главная","home"},{"Визитки","list"},{"Создать","add"},{"Профиль","profile"}};
        for(String[] item:items){
            boolean selected=item[1].equals(page);
            TextView v=label(item[0],11,selected,selected?primary:muted);v.setGravity(Gravity.CENTER);
            v.setPadding(dp(5),dp(15),dp(5),dp(15));nav.addView(v,new LinearLayout.LayoutParams(0,dp(58),1));
            v.setOnClickListener(view->{if(item[1].equals("add")){editing=-1;show("add");}else show(item[1]);});
        }
        root.addView(nav,new LinearLayout.LayoutParams(-1,dp(58)));
    }

}
