package com.boss.analyticsacademy.activitys;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.boss.analyticsacademy.R;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView;

public class YoutubeActivity extends AppCompatActivity {

    private static final String VIDEO_ID = "https://www.youtube.com/watch?v=VHoT4N43jK8&list=RDVHoT4N43jK8&start_radio=1"; // Substitua pelo ID do vídeo que quiser

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_youtube); // confere se o nome do layout é esse mesmo

        YouTubePlayerView youTubePlayerView = findViewById(R.id.viewYoutubePlayer);
        getLifecycle().addObserver(youTubePlayerView); // gerenciamento de ciclo de vida

        youTubePlayerView.addYouTubePlayerListener(new AbstractYouTubePlayerListener() {
            @Override
            public void onReady(YouTubePlayer youTubePlayer) {
                youTubePlayer.loadVideo(VIDEO_ID, 0);
            }
        });
    }
}
