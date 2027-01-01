package com.sedmelluq.discord.lavaplayer.source.local;

import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class LocalAudioSourceManagerTest {
    @Test
    void usesFileNameWithoutExtensionWhenTitleMetadataMissing(@TempDir Path tempDir) throws Exception {
        File wavFile = generateTestWav(tempDir.resolve("my-cool-song.wav").toFile());

        DefaultAudioPlayerManager manager = new DefaultAudioPlayerManager();
        try {
            manager.registerSourceManager(new LocalAudioSourceManager());

            AudioTrack track = (AudioTrack) manager.loadItemSync(wavFile.getAbsolutePath());
            assertNotNull(track);
            assertEquals("my-cool-song", track.getInfo().title);
        } finally {
            manager.shutdown();
        }
    }

    private static File generateTestWav(File output) throws Exception {
        float sampleRate = 44100;
        int channels = 2;
        int durationMs = 100;
        int totalSamples = (int) (sampleRate * durationMs / 1000);

        byte[] data = new byte[totalSamples * channels * 2];
        AudioFormat format = new AudioFormat(sampleRate, 16, channels, true, false);
        AudioInputStream stream = new AudioInputStream(
            new ByteArrayInputStream(data), format, totalSamples
        );
        AudioSystem.write(stream, AudioFileFormat.Type.WAVE, output);
        return output;
    }
}