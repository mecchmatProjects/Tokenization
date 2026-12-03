package litcritic.io;

import litcritic.model.StyleProfile;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class ProfileSerializer {

    public void saveProfile(StyleProfile profile, String filePath) throws IOException {
        try (ObjectOutputStream outputStream = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(filePath))
        )) {
            outputStream.writeObject(profile);
        }
    }

    public StyleProfile loadProfile(String filePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream inputStream = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(filePath))
        )) {
            return (StyleProfile) inputStream.readObject();
        }
    }
}