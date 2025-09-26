package pomodoro_app.repository.images;

import org.telegram.telegrambots.meta.api.objects.InputFile;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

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
        var stream = getClass().getResourceAsStream(imagesDirectory + name);
        return new InputFile(stream, name);
    }

    private void initialize(String pathToImagesDirectory) {
        var path = getClass().getResource(pathToImagesDirectory);
        try {
            assert path != null;
            try (var stream = Files.list(Paths.get(path.toURI()))) {
                stream.forEach(p -> {
                    var name = p.getFileName().toString();
                    if (isImage(name)) {
                        imagesPaths.add("/" + name);
                    }
                });
            }
        } catch (Exception e) {
            System.out.println("Не удалось загрузить изображения");
            e.printStackTrace();
        }
    }

    private boolean isImage(String fileName) {
        var dotIndex = fileName.indexOf('.');
        if (dotIndex == -1) {
            return false;
        }
        var expansion = fileName.substring(dotIndex + 1);
        return IMAGES_EXPANSIONS.contains(expansion);
    }

    private String getNextImageName() {
        var index = random.nextInt(count);
        return imagesPaths.get(index);
    }
}