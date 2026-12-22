package local.oneplus.voicekey;
import android.app.Application;
import android.os.*;
import java.util.concurrent.*;
import java.io.*;
import moe.shizuku.server.*;
import rikka.shizuku.Shizuku;

public class App extends Application {
    static final String MANAGER="moe.shizuku.privileged.api";
    boolean enabled;
    volatile String hint="",state="Подключение…";
    final ExecutorService queue=Executors.newSingleThreadExecutor();
    long next;
    static final String CHECK="p=$(cat /data/local/tmp/op16-power.pid 2>/dev/null); case $p in ''|*[!0-9]*) exit 1;; esac; grep -q KEYLOG_SinglePowerKeyMonitor /proc/$p/cmdline";
    public void onCreate(){
        super.onCreate();
        enabled=getSharedPreferences("prefs",0).getBoolean("enabled",false);
        Shizuku.addBinderReceivedListenerSticky(()->{next=0;if(enabled && allowed())schedule(true);});
        Shizuku.addBinderDeadListener(()->{state="Подключение…";next=0;});
        Shizuku.addRequestPermissionResultListener((code,result)->{
            if(result==0)setEnabled(true);
            else hint="Разреши доступ в Shizuku → Приложения.";
        });
    }
    boolean ready(){return Shizuku.pingBinder();}
    boolean allowed(){try{return ready() && Shizuku.checkSelfPermission()==0;}catch(Exception e){return false;}}
    void setEnabled(boolean on){
        enabled=on;
        getSharedPreferences("prefs",0).edit().putBoolean("enabled",on).apply();
        hint="";state="Подключение…";schedule(on);
    }
    int call(String... args)throws Exception{
        IRemoteProcess p=IShizukuService.Stub.asInterface(Shizuku.getBinder()).newProcess(args,null,null);
        if(!p.waitForTimeout(6,"SECONDS")){p.destroy();throw new IOException();}
        return p.exitValue();
    }
    void schedule(boolean on){
        next=SystemClock.elapsedRealtime()+15000;
        queue.execute(()->{
            try(InputStream input=getAssets().open("button.sh")){
                String script=new String(input.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
                if(on){
                    if(call("sh","-c",CHECK)!=0){
                        int rc=call("sh","-c","nohup setsid sh -c \"$1\" voicekey-button start </dev/null >/dev/null 2>&1 &","voicekey",script);
                        if(rc!=0)throw new IOException();
                        SystemClock.sleep(2200);
                    }
                    if(call("sh","-c",CHECK)!=0)throw new IOException();
                    state="Активна";
                }else {
                    if(call("sh","-c",script,"voicekey-button","stop")!=0)throw new IOException();
                    state="Остановлена";
                }
                hint="";
            }catch(Exception e){
                android.util.Log.w("VoiceKey", "Launch failed",e);
                state="Ошибка запуска";hint="Проверь доступ к Shizuku и повтори запуск.";
            }
        });
    }
    String status(){
        if(!ready())return "Запусти Shizuku";
        if(!allowed())return "Нужен доступ";
        if(!enabled)return "Остановлена";
        if(SystemClock.elapsedRealtime()>next)schedule(true);
        return state;
    }
}
