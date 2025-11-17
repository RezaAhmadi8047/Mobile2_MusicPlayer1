package com.example.projecet1;

import androidx.appcompat.app.AppCompatActivity;

import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

public class MusicActivity extends AppCompatActivity {

    TextView txtTitle, txtCurrent, txtTotal;
    SeekBar seekBar;
    Button btnPlay, btnNext, btnPrev;

    MediaPlayer mediaPlayer;
    Handler handler = new Handler();

    MusicModel model = new MusicModel();
    int index;
    String[] urls = model.listMusic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music);

        txtTitle = findViewById(R.id.txtTitle);
        txtCurrent = findViewById(R.id.txtCurrent);
        txtTotal = findViewById(R.id.txtTotal);
        seekBar = findViewById(R.id.seekBar);
        btnPlay = findViewById(R.id.btnPlay);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                    txtCurrent.setText(format(mediaPlayer.getCurrentPosition()));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        index = getIntent().getIntExtra("index", 0);

        play(urls[index]);

        btnPlay.setOnClickListener(v -> {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                btnPlay.setText("Play");
            } else {
                mediaPlayer.start();
                btnPlay.setText("Pause");
            }
        });

        btnNext.setOnClickListener(v -> {
            index = (index + 1) % urls.length;
            play(urls[index]);
        });

        btnPrev.setOnClickListener(v -> {
            index = (index - 1 + urls.length) % urls.length;
            play(urls[index]);
        });
    }

    private void play(String url) {

        if (mediaPlayer != null) {
            mediaPlayer.reset();
            mediaPlayer.release();
        }

        mediaPlayer = new MediaPlayer();

        try {
            txtTitle.setText(url.substring(url.lastIndexOf("/") + 1));

            mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            mediaPlayer.setDataSource(url);
            mediaPlayer.prepareAsync();

            mediaPlayer.setOnPreparedListener(mp -> {
                mp.start();
                btnPlay.setText("Pause");

                seekBar.setMax(mp.getDuration());
                txtTotal.setText(format(mp.getDuration()));

                handler.postDelayed(updateSeekbar, 1000);
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Runnable updateSeekbar = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                seekBar.setProgress(mediaPlayer.getCurrentPosition());
                txtCurrent.setText(format(mediaPlayer.getCurrentPosition()));
            }
            handler.postDelayed(this, 1000);
        }
    };

    private String format(int ms) {
        int sec = ms / 1000;
        int min = sec / 60;
        sec = sec % 60;
        return min + ":" + (sec < 10 ? "0" + sec : sec);
    }

    @Override
    protected void onDestroy() {
        if (mediaPlayer != null) mediaPlayer.release();
        super.onDestroy();
    }
}
