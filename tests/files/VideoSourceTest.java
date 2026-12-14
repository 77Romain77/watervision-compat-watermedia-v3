package me.srrapero720.watervision.client;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

public final class VideoSourceTest {
    public static void main(String[] args) throws IOException {
        final Path temp = Files.createTempDirectory("watervision-paths");
        final Path game = Files.createDirectory(temp.resolve("instance"));
        final Path nested = Files.createDirectory(game.resolve("quetes"));
        final Path video = Files.createFile(nested.resolve("Maître Crystal_v2.mp4"));
        final Path rootVideo = Files.createFile(game.resolve("intro.mp4"));
        final Path outside = Files.createFile(temp.resolve("outside.mp4"));
        final Path symlink = Files.createSymbolicLink(game.resolve("linked.mp4"), outside);
        try {
            check(video.toRealPath().toUri().equals(VideoSource.resolve(game, "quetes/Maître Crystal_v2.mp4")));
            check(rootVideo.toRealPath().toUri().equals(VideoSource.resolve(game, "intro.mp4")));
            check(URI.create("https://example.com/intro.mp4").equals(VideoSource.resolve(game, "https://example.com/intro.mp4")));
            check(outside.toUri().equals(VideoSource.resolve(game, outside.toUri().toString())));
            reject(game, "../outside.mp4");
            reject(game, "linked.mp4");
            reject(game, "/outside.mp4");
            reject(game, "C:/outside.mp4");
            reject(game, "missing.mp4");
            reject(game, "quetes");
            System.out.println("PASS: instance video paths, missing files, confinement and legacy URIs");
        } finally {
            for (final Path path : new Path[]{symlink, outside, rootVideo, video, nested, game, temp}) Files.deleteIfExists(path);
        }
    }

    private static void check(final boolean valid) {
        if (!valid) throw new AssertionError("Unexpected video source URI");
    }

    private static void reject(final Path game, final String source) {
        try {
            VideoSource.resolve(game, source);
        } catch (final IllegalArgumentException | IOException expected) {
            return;
        }
        throw new AssertionError("Unexpected accepted path: " + source);
    }
}
