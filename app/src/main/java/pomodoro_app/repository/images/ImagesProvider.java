package pomodoro_app.repository.images;

import org.telegram.telegrambots.meta.api.objects.InputFile;

import java.util.Set;

public interface ImagesProvider {
    Set<String> IMAGES_EXPANSIONS = Set.of(
            "png", "jpg", "jpeg"
    );

    InputFile getNextImage();
}
