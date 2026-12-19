package com.roohu.clouddrive;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Environment;
import androidx.activity.result.ActivityResult;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.ActivityCallback;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

@CapacitorPlugin(name = "NativePlayer")
public class NativePlayerPlugin extends Plugin {

    @PluginMethod
    public void play(PluginCall call) {
        Intent i = new Intent(getContext(), PlayerActivity.class);
        i.putExtra("url", call.getString("url"));
        i.putExtra("token", call.getString("token"));
        i.putExtra("cookie", call.getString("cookie"));
        i.putExtra("ua", call.getString("ua"));
        i.putExtra("referer", call.getString("referer"));
        i.putExtra("title", call.getString("title", ""));
        getActivity().startActivity(i);
        call.resolve();
    }

    @PluginMethod
    public void download(PluginCall call) {
        try {
            String name = call.getString("name", "file").replaceAll("[\\\\/:*?\"<>|]", "_");
            DownloadManager.Request r = new DownloadManager.Request(Uri.parse(call.getString("url")));
            String t = call.getString("token");
            if (t != null && !t.isEmpty()) r.addRequestHeader("Authorization", "Bearer " + t);
            String c = call.getString("cookie");
            if (c != null && !c.isEmpty()) r.addRequestHeader("Cookie", c);
            String ua = call.getString("ua");
            if (ua != null && !ua.isEmpty()) r.addRequestHeader("User-Agent", ua);
            String ref = call.getString("referer");
            if (ref != null && !ref.isEmpty()) r.addRequestHeader("Referer", ref);
            r.setTitle(name);
            r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name);
            DownloadManager dm = (DownloadManager) getContext().getSystemService(Context.DOWNLOAD_SERVICE);
            dm.enqueue(r);
            call.resolve();
        } catch (Exception e) {
            call.reject(e.getMessage());
        }
    }

    @PluginMethod
    public void httpGet(final PluginCall call) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    HttpURLConnection c = (HttpURLConnection) new URL(call.getString("url")).openConnection();
                    c.setRequestProperty("Cookie", call.getString("cookie", ""));
                    c.setRequestProperty("User-Agent", call.getString("ua", "Mozilla/5.0"));
                    c.setRequestProperty("Referer", "https://www.terabox.com/");
                    c.setConnectTimeout(20000);
                    c.setReadTimeout(30000);
                    InputStream in = c.getInputStream();
                    ByteArrayOutputStream o = new ByteArrayOutputStream();
                    byte[] b = new byte[8192];
                    int n;
                    while ((n = in.read(b)) > 0) o.write(b, 0, n);
                    JSObject res = new JSObject();
                    res.put("body", o.toString("UTF-8"));
                    call.resolve(res);
                } catch (Exception e) {
                    call.reject(String.valueOf(e.getMessage()));
                }
            }
        }).start();
    }

    @PluginMethod
    public void pickVideo(PluginCall call) {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("video/*");
        startActivityForResult(call, i, "pickDone");
    }

    @ActivityCallback
    private void pickDone(PluginCall call, ActivityResult r) {
        if (call == null) return;
        Intent d = r.getData();
        if (r.getResultCode() != Activity.RESULT_OK || d == null || d.getData() == null) {
            call.resolve();
            return;
        }
        Intent i = new Intent(getContext(), PlayerActivity.class);
        i.putExtra("url", d.getData().toString());
        i.putExtra("title", "Video");
        getActivity().startActivity(i);
        call.resolve();
    }

    @PluginMethod
    public void teraLogin(PluginCall call) {
        startActivityForResult(call, new Intent(getContext(), TeraLoginActivity.class), "teraDone");
    }

    @ActivityCallback
    private void teraDone(PluginCall call, ActivityResult r) {
        if (call == null) return;
        JSObject o = new JSObject();
        if (r.getResultCode() == Activity.RESULT_OK) {
            SharedPreferences sp = getContext().getSharedPreferences("tera", Context.MODE_PRIVATE);
            o.put("url", sp.getString("url", ""));
            o.put("cookie", sp.getString("cookie", ""));
            o.put("ua", sp.getString("ua", ""));
        }
        call.resolve(o);
    }
}
