package litcritic.cli;

import litcritic.model.StyleProfile;
import litcritic.service.LitCriticFacade;

import java.util.Arrays;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        LitCriticFacade facade = new LitCriticFacade();
        try {
            if (args.length > 0) {
                System.out.println("Паралельний аналіз файлів із командного рядка...");
                Map<String, StyleProfile> loaded = facade.analyzeLocalFilesBatch(Arrays.asList(args));
                for (StyleProfile profile : loaded.values()) {
                    System.out.println("  • " + profile.getSummaryPreview());
                }
            }
            ConsoleMenu menu = new ConsoleMenu(facade);
            menu.start();
        } finally {
            facade.shutdown();
        }
    }
}