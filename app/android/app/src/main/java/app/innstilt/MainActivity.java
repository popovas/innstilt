package app.innstilt;

import android.os.Bundle;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(TrainWatchPlugin.class);  /* our own plugin: the background train check */
        registerPlugin(SaveFilePlugin.class);    /* "download my data": Android's save-as picker */
        registerPlugin(AppUpdatePlugin.class);   /* "a new version is ready" via Google Play */
        super.onCreate(savedInstanceState);
    }
}
