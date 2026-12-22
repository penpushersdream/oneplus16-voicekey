package local.oneplus.voicekey;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import rikka.shizuku.Shizuku;

public class Main extends Activity {
    App app;
    LinearLayout page;
    TextView state,note,action;
    Handler handler=new Handler(Looper.getMainLooper());
    int green=0xff77eac3,white=0xfff0f7f5,gray=0xffb0c2be;
    int dp(int x){return Math.round(getResources().getDisplayMetrics().density*x);}
    TextView text(String s,int size,int color,int margin){
        TextView t=new TextView(this); t.setText(s);t.setTextColor(color);t.setTextSize(size);t.setLineSpacing(dp(3),1);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(margin);page.addView(t,lp);return t;
    }
    TextView button(String s,int color,int bg,View.OnClickListener click){
        TextView b=text(s,17,color,12);b.setGravity(Gravity.CENTER);b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setPadding(dp(12),dp(15),dp(12),dp(15));GradientDrawable d=new GradientDrawable();d.setColor(bg);d.setCornerRadius(dp(18));b.setBackground(d);
        b.setOnClickListener(click);b.setFocusable(true);return b;
    }
    void manager(View v){
        Intent i=getPackageManager().getLaunchIntentForPackage(App.MANAGER);
        if(i==null)Toast.makeText(this,"Установи Shizuku",Toast.LENGTH_LONG).show();else startActivity(i);
    }
    public void onCreate(Bundle b){
        super.onCreate(b);app=(App)getApplication();
        ScrollView root=new ScrollView(this);root.setBackgroundColor(0xff0d1718);
        page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);
        root.addView(page);setContentView(root);
        page.setOnApplyWindowInsetsListener((v,i)->{Insets a=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(dp(24),a.top+dp(22),dp(24),a.bottom+dp(26));return i;});
        TextView label=text("ONEPLUS  16     /     CHATGPT",13,green,0);label.setLetterSpacing(0.13f);
        text("Голосовая кнопка",32,white,16).setTypeface(Typeface.DEFAULT_BOLD);
        text("Удерживай питание около секунды, чтобы начать разговор. На экране блокировки подтверди вход отпечатком.",16,gray,10);
        state=text("",22,green,28);state.setTypeface(Typeface.DEFAULT_BOLD);
        note=text("",15,gray,6);
        action=button("",0xff09221c,green,v->{
            try{
                if(!app.ready())manager(v);
                else if(!app.allowed()){
                    if(Shizuku.shouldShowRequestPermissionRationale())manager(v);
                    else Shizuku.requestPermission(11);
                }else app.setEnabled(!app.enabled);
            }catch(Exception e){app.hint="Открой Shizuku и проверь доступ.";}
            refresh();
        });
        button("Открыть Shizuku",white,0xff203232,this::manager);
        text("После перезагрузки",20,white,28).setTypeface(Typeface.DEFAULT_BOLD);
        text("1. Подключись к Wi-Fi и включи беспроводную отладку.\n2. В Shizuku нажми «Запустить». При первом запуске выполни сопряжение.\n3. Если кнопка не отвечает, открой это приложение и проверь статус.",15,gray,8);
        text("Как это работает",20,white,24).setTypeface(Typeface.DEFAULT_BOLD);
        text("Shizuku даёт службе права ADB. Она отслеживает удержание кнопки в системном журнале и нажимает плитку ChatGPT. Оставь плитку в быстрых настройках. Приложение не записывает звук и не сохраняет журнал. Остановка оставляет вызов Breeno выключенным.",14,gray,8);
    }
    void refresh(){
        state.setText(app.status());
        boolean ready=app.ready(),ok=app.allowed();
        action.setText(!ready?"Запустить через Shizuku":!ok?"Разрешить доступ":app.enabled?"Остановить":"Включить кнопку");
        note.setText(!app.hint.isEmpty()?app.hint:!ready?"Для работы нужна служба Shizuku через ADB.":!ok?"Выбери «Разрешить» в запросе Shizuku.":app.enabled?"Доступ через Shizuku разрешён.":"Можно включить обработку нажатий.");
    }
    final Runnable tick=new Runnable(){public void run(){refresh();handler.postDelayed(this,1800);}};
    protected void onResume(){super.onResume();tick.run();}
    protected void onPause(){handler.removeCallbacks(tick);super.onPause();}
}
