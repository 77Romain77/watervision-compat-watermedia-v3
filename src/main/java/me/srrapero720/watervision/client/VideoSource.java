package me.srrapero720.watervision.client;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.regex.Pattern;

/** Resolves legacy media URIs and paths relative to the recipient's Minecraft instance. */
public final class VideoSource {
    private static final Pattern SCHEME = Pattern.compile("^[a-zA-Z][a-zA-Z0-9+.-]*:");
    private static final Pattern DRIVE = Pattern.compile("^[a-zA-Z]:");

    private VideoSource() {}

    public static URI resolve(final Path gameDirectory, final String source) throws IOException {
        final String pathText = source.replace('\\', '/');
        if (pathText.startsWith("/") || DRIVE.matcher(pathText).find()) {
            throw new IllegalArgumentException("La vidéo doit utiliser un chemin relatif au dossier du jeu.");
        }
        if (SCHEME.matcher(source).find()) {
            try {
                return URI.create(source);
            } catch (final IllegalArgumentException exception) {
                throw new IllegalArgumentException("Adresse vidéo invalide.", exception);
            }
        }

        final Path relative;
        try {
            relative = Path.of(pathText);
        } catch (final InvalidPathException exception) {
            throw new IllegalArgumentException("Chemin de vidéo invalide.", exception);
        }
        final Path root = gameDirectory.toRealPath();
        final Path candidate = root.resolve(relative).normalize();
        if (!candidate.startsWith(root)) {
            throw new IllegalArgumentException("Le chemin de la vidéo sort du dossier du jeu.");
        }
        try {
            final Path file = candidate.toRealPath();
            if (!file.startsWith(root)) {
                throw new IllegalArgumentException("Le chemin de la vidéo sort du dossier du jeu.");
            }
            if (!Files.isRegularFile(file) || !Files.isReadable(file)) {
                throw new IOException("Fichier vidéo illisible dans le dossier du jeu : " + source);
            }
            return file.toUri();
        } catch (final NoSuchFileException exception) {
            throw new IOException("Fichier vidéo introuvable dans le dossier du jeu : " + source, exception);
        } catch (final IOException exception) {
            throw new IOException("Impossible d'accéder au fichier vidéo : " + source, exception);
        }
    }
}
