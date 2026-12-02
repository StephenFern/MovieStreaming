package com.moviestreaming.mediaworker.transcoding;

import com.moviestreaming.common.api.StreamVariantDTO;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Builds and runs one ffmpeg invocation producing a 2-rung HLS ladder
 * (480p/720p) plus a master playlist, via {@link ProcessBuilder} - no Java
 * media library, ffmpeg itself does the work. Doc mentions up to 2160p;
 * two variants keeps local transcode time reasonable for this demo and is
 * easy to extend. Assumes the source has an audio track, as a typical movie
 * file would - a silent source will fail the audio mapping below.
 */
public class HLSGenerator {

    private static final String MASTER_PLAYLIST_NAME = "master.m3u8";

    private final String ffmpegPath;

    public HLSGenerator(String ffmpegPath) {
        this.ffmpegPath = ffmpegPath;
    }

    public List<StreamVariantDTO> generate(Path sourceFile, Path movieOutputDir, int movieId) throws IOException, InterruptedException {
        Files.createDirectories(movieOutputDir);

        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        command.add("-y");
        command.add("-i");
        command.add(sourceFile.toAbsolutePath().toString());

        command.addAll(List.of(
                "-filter:v:0", "scale=w=854:h=480", "-c:v:0", "libx264", "-b:v:0", "800k",
                "-filter:v:1", "scale=w=1280:h=720", "-c:v:1", "libx264", "-b:v:1", "2000k",
                "-map", "0:v", "-map", "0:v", "-map", "0:a", "-map", "0:a",
                "-c:a", "aac", "-b:a", "128k",
                "-f", "hls", "-hls_time", "6", "-hls_playlist_type", "vod",
                "-master_pl_name", MASTER_PLAYLIST_NAME,
                "-var_stream_map", "v:0,a:0,name:480p v:1,a:1,name:720p",
                "-hls_segment_filename", movieOutputDir.resolve("%v_%03d.ts").toString(),
                movieOutputDir.resolve("%v.m3u8").toString()));

        Process process = new ProcessBuilder(command)
                .redirectErrorStream(true)
                .start();

        String output = new String(process.getInputStream().readAllBytes());
        boolean finished = process.waitFor(10, TimeUnit.MINUTES);
        if (!finished) {
            process.destroyForcibly();
            throw new IOException("ffmpeg timed out transcoding movie " + movieId);
        }
        if (process.exitValue() != 0) {
            throw new IOException("ffmpeg exited with code " + process.exitValue() + ":\n" + output);
        }

        return List.of(
                new StreamVariantDTO("480p", 800, "movies/" + movieId + "/480p.m3u8"),
                new StreamVariantDTO("720p", 2000, "movies/" + movieId + "/720p.m3u8"));
    }
}
