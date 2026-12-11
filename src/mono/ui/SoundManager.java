package mono.ui;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.Random;

public class SoundManager {

    public enum SoundEffect {
        DICE_ROLL("dice.wav"),
        STEP("step.wav"),
        CASH("cash.wav"),
        BUY("buy.wav"),
        BUILD("build.wav"),
        JAIL("jail.wav"),
        WIN("win.wav"),
        CLICK("click.wav");

        final String fileName;

        SoundEffect(String fileName) {
            this.fileName = fileName;
        }
    }

    private static boolean muted = false;
    private static final float SAMPLE_RATE = 44100f;
    private static final Random RNG = new Random();

    public static boolean isMuted() {
        return muted;
    }

    public static void setMuted(boolean mute) {
        muted = mute;
    }

    public static void toggleMute() {
        muted = !muted;
    }

    public static void play(SoundEffect effect) {
        if (muted || effect == null) return;

        Thread thread = new Thread(() -> {
            if (!tryPlayWavResource(effect.fileName)) {
                playSynthesized(effect);
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private static boolean tryPlayWavResource(String fileName) {
        try (InputStream raw = SoundManager.class.getResourceAsStream("/sounds/" + fileName)) {
            if (raw == null) return false;
            try (BufferedInputStream bis = new BufferedInputStream(raw);
                 AudioInputStream ais = AudioSystem.getAudioInputStream(bis)) {
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
                clip.start();
                return true;
            }
        } catch (Exception e) {
            return false;
        }
    }

    private static void playSynthesized(SoundEffect effect) {
        try {
            AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format);
                line.start();
                writeSilence(line, 40); // Prevents OS audio driver from clipping the start

                switch (effect) {
                    case CLICK:
                        writeTone(line, 520, 75, 0.45);
                        break;

                    case STEP:
                        // Soft, low wooden board-piece tap instead of a fast high beep
                        writeTone(line, 240, 95, 0.45);
                        break;

                    case DICE_ROLL:
                        // Slower, rhythmic 5-shake dice rattle (~550ms total)
                        for (int i = 0; i < 5; i++) {
                            writeNoiseBurst(line, 55, 0.50);
                            writeSilence(line, 55);
                        }
                        break;

                    case CASH:
                        // Classic two-note coin ring (~420ms)
                        writeTone(line, 987.77, 140, 0.60);  // B5
                        writeSilence(line, 20);
                        writeTone(line, 1318.51, 260, 0.65); // E6
                        break;

                    case BUY:
                        // Slower 3-note property purchase chime (~560ms)
                        writeTone(line, 523.25, 140, 0.60);  // C5
                        writeSilence(line, 25);
                        writeTone(line, 659.25, 140, 0.60);  // E5
                        writeSilence(line, 25);
                        writeTone(line, 1046.50, 260, 0.65); // C6
                        break;

                    case BUILD:
                        // Two heavy hammer thuds (~420ms)
                        writeTone(line, 175, 130, 0.65);
                        writeSilence(line, 80);
                        writeTone(line, 220, 170, 0.65);
                        break;

                    case JAIL:
                        // Heavy descending jail-door tone (~620ms)
                        writeTone(line, 392.00, 220, 0.60);  // G4
                        writeSilence(line, 30);
                        writeTone(line, 261.63, 370, 0.65);  // C4
                        break;

                    case WIN:
                        // Full victory fanfare (~850ms)
                        writeTone(line, 523.25, 160, 0.60);  // C5
                        writeSilence(line, 20);
                        writeTone(line, 659.25, 160, 0.60);  // E5
                        writeSilence(line, 20);
                        writeTone(line, 783.99, 160, 0.60);  // G5
                        writeSilence(line, 25);
                        writeTone(line, 1046.50, 380, 0.65); // C6
                        break;
                }

                line.drain();
                line.stop();
            }
        } catch (Exception ignored) {
        }
    }

    private static void writeTone(SourceDataLine line, double freqHz, int durationMs, double volume) {
        int samples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
        byte[] buffer = new byte[samples * 2];
        int attackSamples = Math.min(samples / 10, (int) (0.01 * SAMPLE_RATE));

        for (int i = 0; i < samples; i++) {
            double attack = (i < attackSamples) ? ((double) i / attackSamples) : 1.0;
            double decay = 1.0 - ((double) i / samples);
            double angle = 2.0 * Math.PI * i * freqHz / SAMPLE_RATE;
            short val = (short) (Math.sin(angle) * Short.MAX_VALUE * volume * attack * decay);
            buffer[i * 2] = (byte) (val & 0xFF);
            buffer[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
        }
        line.write(buffer, 0, buffer.length);
    }

    private static void writeNoiseBurst(SourceDataLine line, int durationMs, double volume) {
        int samples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
        byte[] buffer = new byte[samples * 2];
        for (int i = 0; i < samples; i++) {
            double env = 1.0 - ((double) i / samples);
            short val = (short) ((RNG.nextDouble() * 2.0 - 1.0) * Short.MAX_VALUE * volume * env);
            buffer[i * 2] = (byte) (val & 0xFF);
            buffer[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
        }
        line.write(buffer, 0, buffer.length);
    }

    private static void writeSilence(SourceDataLine line, int durationMs) {
        int samples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
        byte[] buffer = new byte[samples * 2];
        line.write(buffer, 0, buffer.length);
    }
}