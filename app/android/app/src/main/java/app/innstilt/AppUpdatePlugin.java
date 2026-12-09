package app.innstilt;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.appupdate.AppUpdateOptions;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.UpdateAvailability;

/** "A new version is ready": asks Google Play (on the phone, nothing goes to us) whether a newer version of the
    app exists, and on request starts Play's own update screen, which downloads, installs and restarts the app.
    Works only for the app installed from Play; for a cable-installed build Play answers "no update". */
@CapacitorPlugin(name = "AppUpdate")
public class AppUpdatePlugin extends Plugin {
    private AppUpdateManager manager;
    private ActivityResultLauncher<IntentSenderRequest> launcher;

    @Override
    public void load() {
        manager = AppUpdateManagerFactory.create(getContext());
        /* Registered while the app starts, as Android requires; the result itself isn't needed:
           after a finished update Android restarts the app, after "cancel" the banner simply stays. */
        launcher = getActivity().registerForActivityResult(new ActivityResultContracts.StartIntentSenderForResult(), r -> {});
    }

    private static boolean ready(AppUpdateInfo info) {
        int a = info.updateAvailability();
        return (a == UpdateAvailability.UPDATE_AVAILABLE && info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE))
            || a == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS;  /* started earlier, not finished */
    }

    /** -> {available: true|false} */
    @PluginMethod
    public void check(PluginCall call) {
        manager.getAppUpdateInfo()
            .addOnSuccessListener(info -> call.resolve(new JSObject().put("available", ready(info))))
            .addOnFailureListener(e -> call.resolve(new JSObject().put("available", false)));  /* no Play, offline: quiet */
    }

    /** Opens Play's update screen. -> {started: true|false} */
    @PluginMethod
    public void start(PluginCall call) {
        manager.getAppUpdateInfo()
            .addOnSuccessListener(info -> {
                if (!ready(info)) { call.resolve(new JSObject().put("started", false)); return; }
                boolean ok = manager.startUpdateFlowForResult(info, launcher, AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build());
                call.resolve(new JSObject().put("started", ok));
            })
            .addOnFailureListener(e -> call.resolve(new JSObject().put("started", false)));
    }
}
