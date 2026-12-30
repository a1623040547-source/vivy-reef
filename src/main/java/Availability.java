package app.vivy.android.reef;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;

public final class Availability extends Service {
    @Override public IBinder onBind(Intent intent) {
        if (!"app.vivy.action.STATUS_V1".equals(intent.getAction())) return null;
        return new Messenger(new Handler(getMainLooper(), request -> {
            if (request.what != 1 || request.replyTo == null) return true;
            String caller = getPackageManager().getNameForUid(request.sendingUid);
            if (!"app.vivy.android.dev".equals(caller)) return true;
            try {
                request.replyTo.send(Message.obtain(null, 1, 1, 0));
            } catch (RemoteException ignored) {
                // The caller disconnected. There is no state to replay.
            }
            return true;
        })).getBinder();
    }
}
