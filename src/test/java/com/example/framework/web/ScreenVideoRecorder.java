package com.example.framework.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

final class ScreenVideoRecorder {
    private static final Duration STOP_TIMEOUT = Duration.ofSeconds(15);

    private final Process process;
    private final Path output;
    private boolean stopped;

    private ScreenVideoRecorder(Process process, Path output) {
        this.process = process;
        this.output = output;
    }

    static ScreenVideoRecorder start(Path output) throws IOException {
        if (!System.getProperty("os.name").toLowerCase().contains("linux")) {
            throw new IOException("Video recording is supported only on Linux");
        }
        String display = System.getenv("DISPLAY");
        if (display == null || display.isBlank()) {
            throw new IOException("Video recording requires an X11 display (DISPLAY is not set)");
        }

        Files.createDirectories(output.toAbsolutePath().getParent());
        List<String> command = List.of(
                "ffmpeg", "-hide_banner", "-loglevel", "error", "-y",
                "-f", "x11grab", "-framerate", "10", "-video_size", "1920x1080",
                "-i", display, "-c:v", "libx264", "-preset", "ultrafast",
                "-pix_fmt", "yuv420p", "-movflags", "+faststart", output.toString());
        Process process = new ProcessBuilder(command)
                .redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .start();
        if (!process.isAlive()) {
            throw new IOException("FFmpeg exited before recording could start (exit code "
                    + process.exitValue() + ")");
        }
        return new ScreenVideoRecorder(process, output);
    }

    void stop() throws IOException {
        if (stopped) {
            return;
        }
        stopped = true;
        try {
            process.getOutputStream().write("q\n".getBytes(StandardCharsets.UTF_8));
            process.getOutputStream().flush();
            process.getOutputStream().close();
            if (!process.waitFor(STOP_TIMEOUT.toSeconds(), TimeUnit.SECONDS)) {
                process.destroyForcibly();
                process.waitFor();
                throw new IOException("FFmpeg did not stop recording in time: " + output);
            }
            if (process.exitValue() != 0) {
                throw new IOException("FFmpeg failed to write video (exit code "
                        + process.exitValue() + "): " + output);
            }
            if (!Files.isRegularFile(output) || Files.size(output) == 0) {
                throw new IOException("FFmpeg produced no video: " + output);
            }
        } catch (IOException e) {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
            throw new IOException("Interrupted while stopping FFmpeg: " + output, e);
        }
    }
}
