
package com.rk.videoplayer;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.database.Cursor;
import android.provider.OpenableColumns;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import org.videolan.libvlc.LibVLC;
import org.videolan.libvlc.Media;
import org.videolan.libvlc.MediaPlayer;
import org.videolan.libvlc.util.VLCVideoLayout;

import java.util.ArrayList;

public class MainActivity extends Activity {

    private LibVLC libVLC;
    private MediaPlayer mediaPlayer;
    private VLCVideoLayout videoLayout;
    private TextView fileName;
    private Button playButton;
    private SeekBar seekBar;

    private static final int PICK_VIDEO = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        videoLayout = findViewById(R.id.video_layout);
        fileName = findViewById(R.id.file_name);
        playButton = findViewById(R.id.play_button);
        seekBar = findViewById(R.id.seek_bar);

        libVLC = new LibVLC(this, new ArrayList<>());
        mediaPlayer = new MediaPlayer(libVLC);
        mediaPlayer.attachViews(videoLayout, null, false, false);

        findViewById(R.id.open_button).setOnClickListener(v -> openVideo());

        playButton.setOnClickListener(v -> {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                playButton.setText("Play");
            } else {
                mediaPlayer.play();
                playButton.setText("Pause");
            }
        });

        findViewById(R.id.back_button).setOnClickListener(v ->
            seekBy(-10000));

        findViewById(R.id.forward_button).setOnClickListener(v ->
            seekBy(10000));

        seekBar.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(
                    SeekBar bar, int progress, boolean fromUser) {
                    if (fromUser && mediaPlayer.getLength() > 0) {
                        mediaPlayer.setTime(
                            mediaPlayer.getLength() * progress / 1000);
                    }
                }
                public void onStartTrackingTouch(SeekBar bar) {}
                public void onStopTrackingTouch(SeekBar bar) {}
            }
        );
    }

    private void openVideo() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("video/*");
        startActivityForResult(intent, PICK_VIDEO);
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_VIDEO &&
            resultCode == RESULT_OK && data != null) {

            Uri uri = data.getData();
            if (uri == null) return;

            fileName.setText(getName(uri));

            Media media = new Media(libVLC, uri);
            mediaPlayer.setMedia(media);
            media.release();

            mediaPlayer.play();
            playButton.setText("Pause");
        }
    }

    private String getName(Uri uri) {
        String name = "Selected Video";

        try (Cursor cursor = getContentResolver().query(
            uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(
                    OpenableColumns.DISPLAY_NAME);
                if (index >= 0) name = cursor.getString(index);
            }
        } catch (Exception ignored) {}

        return name;
    }

    private void seekBy(long amount) {
        if (mediaPlayer.getLength() > 0) {
            long time = mediaPlayer.getTime() + amount;
            time = Math.max(0,
                Math.min(time, mediaPlayer.getLength()));
            mediaPlayer.setTime(time);
        }
    }

    @Override
    protected void onDestroy() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.detachViews();
            mediaPlayer.release();
        }
        if (libVLC != null) libVLC.release();
        super.onDestroy();
    }
}
