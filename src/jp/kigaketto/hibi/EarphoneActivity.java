package jp.kigaketto.hibi;

import android.app.Activity;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

// 📌 イヤホン左右チェック（テスト音再生）
public class EarphoneActivity extends Activity {
    private static final int SAMPLE_RATE = 44100;
    private AudioTrack track;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this);
        Ui.title(root, "イヤホン左右チェック",
                "左・右・両耳のテスト音を鳴らして、左右の取り違えや片耳の不調を確認します。");
        LinearLayout card = Ui.card(root);
        TextView output = Ui.output(card, "鳴らしたい側を選んでください。音量に注意してください。");
        LinearLayout row = Ui.row(card);
        Button left = Ui.rowButton(row, "左だけ", false);
        Button right = Ui.rowButton(row, "右だけ", false);
        Button both = Ui.rowButton(row, "両耳", true);
        left.setOnClickListener(v -> {
            play(440, 0);
            output.setText("左耳だけに440Hzを鳴らしています。右から聞こえたら左右が逆です。");
        });
        right.setOnClickListener(v -> {
            play(660, 1);
            output.setText("右耳だけに660Hzを鳴らしています。左から聞こえたら左右が逆です。");
        });
        both.setOnClickListener(v -> {
            play(880, 2);
            output.setText("両耳に880Hzを鳴らしています。左右の音量差がないか確認してください。");
        });
        Button stop = Ui.button(card, "止める", false);
        stop.setOnClickListener(v -> {
            stopTrack();
            output.setText("止めました。");
        });
        Ui.muted(root, "テスト音は端末内で生成します。大きな音量では鳴らさないでください。");
    }

    // 💡 指定チャンネルへ2秒のサイン波を再生する
    private void play(int frequencyHz, int channel) {
        stopTrack();
        short[] samples = LifeLogic.sineStereo(frequencyHz, 2.0, SAMPLE_RATE, channel);
        int bufferBytes = samples.length * 2;
        track = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build())
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build())
                .setBufferSizeInBytes(Math.max(bufferBytes,
                        AudioTrack.getMinBufferSize(SAMPLE_RATE,
                                AudioFormat.CHANNEL_OUT_STEREO,
                                AudioFormat.ENCODING_PCM_16BIT)))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build();
        track.write(samples, 0, samples.length);
        track.play();
    }

    private void stopTrack() {
        if (track != null) {
            try {
                track.stop();
            } catch (IllegalStateException ignored) {
                // 💡 既に止まっている場合はそのまま解放する
            }
            track.release();
            track = null;
        }
    }

    @Override
    protected void onDestroy() {
        stopTrack();
        super.onDestroy();
    }
}
