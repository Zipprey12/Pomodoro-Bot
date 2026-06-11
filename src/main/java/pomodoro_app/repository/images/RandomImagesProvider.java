package pomodoro_app.repository.images;

import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.meta.api.objects.InputFile;

import java.net.URI;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Slf4j
public class RandomImagesProvider implements ImagesProvider {
    private final String imagesDirectory;
    private final List<String> imagesPaths;
    private final Random random = new Random();
    private final int count;

    public RandomImagesProvider(String pathToImagesDirectory) {
        imagesDirectory = pathToImagesDirectory;
        imagesPaths = new ArrayList<>();
        initialize(pathToImagesDirectory);
        count = imagesPaths.size();
    }

    @Override
    public InputFile getNextImage() {
        var name = getNextImageName();
        var stream = getClass().getResourceAsStream(imagesDirectory + "/" + name);
        return new InputFile(stream, name);
    }

    private void initialize(String pathToImagesDirectory) {
        var resourceUrl = getClass().getResource(pathToImagesDirectory);
        if (resourceUrl == null) {
            log.error("Директория с изображениями не найдена: {}", pathToImagesDirectory);
            return;
        }
        try {
            URI uri = resourceUrl.toURI();
            Path dirPath;

            if ("jar".equals(uri.getScheme())) {
                var parts = uri.toString().split("!");
                try (var fs = FileSystems.newFileSystem(URI.create(parts[0]), Map.of())) {
                    dirPath = fs.getPath(parts[1]);
                    collectImages(dirPath);
                }
            } else {
                dirPath = Path.of(uri);
                collectImages(dirPath);
            }
        } catch (Exception e) {
            log.error("Не удалось загрузить изображения из {}", pathToImagesDirectory, e);
        }
    }

    private void collectImages(Path dirPath) throws Exception {
        try (var stream = Files.list(dirPath)) {
            stream.map(p -> p.getFileName().toString())
                    .filter(this::isImage)
                    .forEach(imagesPaths::add);
        }
    }

    private boolean isImage(String fileName) {
        var dotIndex = fileName.lastIndexOf('.');
        if (dotIndex == -1) {
            return false;
        }
        var extension = fileName.substring(dotIndex + 1).toLowerCase();
        return IMAGES_EXPANSIONS.contains(extension);
    }

    private String getNextImageName() {
        var index = random.nextInt(count);
        return imagesPaths.get(index);
    }
}
