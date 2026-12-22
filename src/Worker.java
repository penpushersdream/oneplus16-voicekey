package local.oneplus.voicekey;
import android.os.*;
import java.io.*;
import java.util.concurrent.TimeUnit;

// Shizuku UserService. No shell text or arbitrary commands accepted from clients.
public final class Worker extends Binder {
    static final String TILE="com.openai.chatgpt/com.openai.feature.voice.impl.quicktile.QuickTileService";
    volatile String state="Запуск…";
    volatile boolean stopped;
    volatile java.lang.Process reader;
    volatile long last;
    public Worker(){}
    boolean started;
    synchronized void activate(){
        if(!started && !stopped){started=true;new Thread(this::run,"KeyListener").start();}
    }
    static boolean command(String... args)throws Exception {
        java.lang.Process p=new ProcessBuilder(args).redirectErrorStream(true).redirectOutput(new File("/dev/null")).start();
        if(!p.waitFor(5,TimeUnit.SECONDS)){p.destroyForcibly();return false;}
        return p.exitValue()==0;
    }
    void run(){
        if(android.os.Process.myUid()!=2000){state="Нужен Shizuku в режиме ADB";return;}
        try{
            if(!command("settings","put","secure","speech_assist_power_wakeup","0") ||
               !command("cmd","statusbar","add-tile",TILE))throw new IOException();
        }catch(Exception e){state="ColorOS не разрешила настроить кнопку";return;}
        while(!stopped){
            try{
                reader=new ProcessBuilder("logcat","-b","main","-b","system","-T","1","-v","raw","-s","KEYLOG_SinglePowerKeyMonitor:V").start();
                try(BufferedReader in=new BufferedReader(new InputStreamReader(reader.getInputStream()))){
                    state="Активна";
                    for(String s;!stopped && (s=in.readLine())!=null;){
                        if(!s.startsWith("PowerKey:onLongPress, underWaterCameraStatus = false"))continue;
                        long now=SystemClock.elapsedRealtime();
                        if(now-last<1400)continue;
                        last=now;
                        state=command("cmd","statusbar","click-tile",TILE)?"Активна":"Проверь плитку ChatGPT";
                    }
                }
            }catch(Exception ignored){}finally{if(reader!=null)reader.destroy();}
            state="Восстанавливаю подключение…";
            if(!stopped) SystemClock.sleep(3000);
        }
    }
    @Override public boolean onTransact(int code,Parcel data,Parcel reply,int flags)throws RemoteException{
        if(code==16777115){stopped=true;if(reader!=null)reader.destroy();System.exit(0);return true;}
        if(code==1){activate();reply.writeNoException();reply.writeString(state);reply.writeLong(last);return true;}
        return super.onTransact(code,data,reply,flags);
    }
}

