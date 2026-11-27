
package org.zombie;

import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.Map;

public class ImageAssets {

    private static final Map<String, Image> images = new HashMap<>();

    public static Image load(String path) {

        if (images.containsKey(path)) {
            return images.get(path);
        }

        var stream = ImageAssets.class.getResourceAsStream(path);

        if (stream == null) {
            System.out.println("Image not found: " + path);
            return null;
        }

        Image image = new Image(stream);

        images.put(path, image);

        return image;
    }

    public static void clear() {
        images.clear();
    }
}
