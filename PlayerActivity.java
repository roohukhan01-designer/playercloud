package com.roohu.clouddrive;

import android.app.Activity;
import android.os.Bundle;
import android.view.WindowManager;
import androidx.media3.common.MediaItem;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.ui.PlayerView;
import java.util.HashMap;
import java.util.Map;

public class PlayerActivity extends Activity {
    private ExoPlayer player;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        PlayerView pv = new PlayerView(this);
        setContentView(pv);
        Map<String, String> h = new HashMap<>();
        String t = getIntent().getStringExtra("token");
        if (t != null && !t.isEmpty()) h.put("Authorization", "Bearer " + t);
        String ck = getIntent().getStringExtra("cookie");
        if (ck != null && !ck.isEmpty()) h.put("Cookie", ck);
        String rf = getIntent().getStringExtra("referer");
        if (rf != null && !rf.isEmpty()) h.put("Referer", rf);
        DefaultHttpDataSource.Factory df = new DefaultHttpDataSource.Factory()
                .setDefaultRequestProperties(h)
                .setAllowCrossProtocolRedirects(true);
        String ua = getIntent().getStringExtra("ua");
        if (ua != null && !ua.isEmpty()) df.setUserAgent(ua);
        player = new ExoPlayer.Builder(this)
                .setMediaSourceFactory(new DefaultMediaSourceFactory(new DefaultDataSource.Factory(this, df)))
                .build();
        pv.setPlayer(player);
        player.setMediaItem(MediaItem.fromUri(getIntent().getStringExtra("url")));
        player.prepare();
        player.play();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (player != null) player.pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (player != null) player.release();
    }
}
