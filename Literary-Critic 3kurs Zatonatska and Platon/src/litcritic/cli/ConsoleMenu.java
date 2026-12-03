package litcritic.cli;

import litcritic.analysis.CompositeLemmatizer;
import litcritic.analysis.EnglishLemmatizer;
import litcritic.analysis.UkrainianLemmatizer;
import litcritic.model.ComparisonResult;
import litcritic.model.StyleProfile;
import litcritic.patterns.CosineComparisonStrategy;
import litcritic.patterns.EuclideanProfileComparisonStrategy;
import litcritic.service.LitCriticFacade;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleMenu {

    private final LitCriticFacade facade;
    private final Scanner scanner;
    private ComparisonResult lastComparison;

    public ConsoleMenu(LitCriticFacade facade) {
        this.facade = facade;
        this.scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleAnalyzeLocalFiles();
                    break;
                case "2":
                    handleAnalyzeUrl();
                    break;
                case "3":
                    handleViewProfile();
                    break;
                case "4":
                    handleCompareProfiles();
                    break;
                case "5":
                    handleConfigureSettings();
                    break;
                case "6":
                    handleSerializeProfile();
                    break;
                case "7":
                    handleDeserializeProfile();
                    break;
                case "8":
                    handleExportReports();
                    break;
                case "0":
                    running = false;
                    System.out.println("Завершення роботи «Літкритик».");
                    break;
                default:
                    System.out.println("Невідома команда. Оберіть пункт від 0 до 8.");
                    break;
            }
        }
    }

    private void printMenu() {
        System.out.println("\n================ ЛІТКРИТИК ================");
        System.out.println("Завантажено профілів: " + facade.getLoadedProfiles().size());
        System.out.println("Лематизатор: " + facade.getLemmatizerStrategy().getLanguageName());
        System.out.println("Порівняння: " + facade.getComparisonStrategy().getStrategyName());
        System.out.println("Фільтрація стоп-слів: " + (facade.isFilterStopWords() ? "УВІМКНЕНО" : "ВИМКНЕНО"));
        System.out.println("-------------------------------------------");
        System.out.println("1. Завантажити та проаналізувати локальні файли (паралельно)");
        System.out.println("2. Завантажити та проаналізувати текст за URL");
        System.out.println("3. Переглянути детальний звіт профілю стилю");
        System.out.println("4. Порівняти два профілі стилю");
        System.out.println("5. Налаштування (лематизатор, метрика, стоп-слова)");
        System.out.println("6. Зберегти профіль у бінарний файл (серіалізація)");
        System.out.println("7. Завантажити профіль із бінарного файлу");
        System.out.println("8. Експортувати звіти у TXT та CSV");
        System.out.println("0. Вихід");
        System.out.print("Ваш вибір: ");
    }

    private void handleAnalyzeLocalFiles() {
        System.out.print("Введіть шляхи до файлів через кому (наприклад, input01.txt, input02.txt): ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return;
        }
        String[] parts = input.split(",");
        List<String> paths = new ArrayList<>();
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                paths.add(trimmed);
            }
        }
        Map<String, StyleProfile> analyzed = facade.analyzeLocalFilesBatch(paths);
        System.out.println("Успішно проаналізовано файлів: " + analyzed.size());
        for (StyleProfile profile : analyzed.values()) {
            System.out.println("  • " + profile.getSummaryPreview());
        }
    }

    private void handleAnalyzeUrl() {
        System.out.print("Введіть повну веб-адресу текстового ресурсу: ");
        String url = scanner.nextLine().trim();
        System.out.print("Введіть назву профілю (або залиште порожнім): ");
        String title = scanner.nextLine().trim();
        try {
            StyleProfile profile = facade.analyzeFromUrl(url, title);
            System.out.println("Профіль створено: " + profile.getSummaryPreview());
        } catch (Exception e) {
            System.out.println("Не вдалося завантажити ресурс: " + e.getMessage());
        }
    }

    private void handleViewProfile() {
        String selectedTitle = promptSelectProfile("Оберіть профіль для перегляду:");
        if (selectedTitle == null) {
            return;
        }
        StyleProfile profile = facade.getLoadedProfiles().get(selectedTitle);
        System.out.println(facade.formatProfileReport(profile));
    }

    private void handleCompareProfiles() {
        if (facade.getLoadedProfiles().size() < 2) {
            System.out.println("Для порівняння потрібно щонайменше 2 завантажені профілі.");
            return;
        }
        String first = promptSelectProfile("Оберіть перший профіль:");
        if (first == null) {
            return;
        }
        String second = promptSelectProfile("Оберіть другий профіль:");
        if (second == null) {
            return;
        }
        lastComparison = facade.compareProfiles(first, second);
        System.out.println(facade.formatComparisonReport(lastComparison));
    }

    private void handleConfigureSettings() {
        System.out.println("1. Лематизатор: Авто (Укр + Англ)");
        System.out.println("2. Лематизатор: Український");
        System.out.println("3. Лематизатор: Англійський");
        System.out.println("4. Порівняння: Косинусна подібність");
        System.out.println("5. Порівняння: Евклідова відстань профілів");
        System.out.println("6. Перемкнути фільтрацію стоп-слів");
        System.out.print("Оберіть налаштування: ");
        String option = scanner.nextLine().trim();
        switch (option) {
            case "1":
                facade.setLemmatizerStrategy(new CompositeLemmatizer());
                break;
            case "2":
                facade.setLemmatizerStrategy(new UkrainianLemmatizer());
                break;
            case "3":
                facade.setLemmatizerStrategy(new EnglishLemmatizer());
                break;
            case "4":
                facade.setComparisonStrategy(new CosineComparisonStrategy());
                break;
            case "5":
                facade.setComparisonStrategy(new EuclideanProfileComparisonStrategy());
                break;
            case "6":
                facade.setFilterStopWords(!facade.isFilterStopWords());
                break;
            default:
                System.out.println("Зміни не застосовано.");
                return;
        }
        System.out.println("Налаштування оновлено.");
    }

    private void handleSerializeProfile() {
        String title = promptSelectProfile("Оберіть профіль для серіалізації:");
        if (title == null) {
            return;
        }
        System.out.print("Введіть шлях для збереження (наприклад, profile.ser): ");
        String outputPath = scanner.nextLine().trim();
        try {
            facade.saveProfileBinary(title, outputPath);
            System.out.println("Профіль успішно збережено у " + outputPath);
        } catch (Exception e) {
            System.out.println("Помилка збереження: " + e.getMessage());
        }
    }

    private void handleDeserializeProfile() {
        System.out.print("Введіть шлях до бінарного файлу профілю: ");
        String inputPath = scanner.nextLine().trim();
        try {
            StyleProfile profile = facade.loadProfileBinary(inputPath);
            System.out.println("Профіль завантажено: " + profile.getSummaryPreview());
        } catch (Exception e) {
            System.out.println("Помилка завантаження: " + e.getMessage());
        }
    }

    private void handleExportReports() {
        if (facade.getLoadedProfiles().isEmpty()) {
            System.out.println("Немає профілів для експорту.");
            return;
        }
        System.out.println("1. Експортувати текстовий звіт одного профілю (.txt)");
        System.out.println("2. Експортувати всі профілі у таблицю (.csv)");
        System.out.println("3. Експортувати останнє порівняння (.txt)");
        System.out.print("Ваш вибір: ");
        String choice = scanner.nextLine().trim();
        try {
            switch (choice) {
                case "1":
                    String title = promptSelectProfile("Оберіть профіль:");
                    if (title != null) {
                        System.out.print("Шлях до TXT-файлу (наприклад, report.txt): ");
                        String txtPath = scanner.nextLine().trim();
                        facade.exportTextReport(title, txtPath);
                        System.out.println("Звіт збережено у " + txtPath);
                    }
                    break;
                case "2":
                    System.out.print("Шлях до CSV-файлу (наприклад, profiles.csv): ");
                    String csvPath = scanner.nextLine().trim();
                    facade.exportAllProfilesToCsv(csvPath);
                    System.out.println("CSV-таблицю збережено у " + csvPath);
                    break;
                case "3":
                    if (lastComparison == null) {
                        System.out.println("Спочатку виконайте порівняння двох профілів.");
                        return;
                    }
                    System.out.print("Шлях до файлу звіту (наприклад, comparison.txt): ");
                    String compPath = scanner.nextLine().trim();
                    facade.exportComparisonReport(lastComparison, compPath);
                    System.out.println("Звіт порівняння збережено у " + compPath);
                    break;
                default:
                    System.out.println("Невідома опція експорту.");
                    break;
            }
        } catch (Exception e) {
            System.out.println("Помилка експорту: " + e.getMessage());
        }
    }

    private String promptSelectProfile(String prompt) {
        List<String> titles = new ArrayList<>(facade.getLoadedProfiles().keySet());
        if (titles.isEmpty()) {
            System.out.println("Список профілів порожній. Спочатку проаналізуйте текст.");
            return null;
        }
        System.out.println(prompt);
        for (int i = 0; i < titles.size(); i++) {
            StyleProfile profile = facade.getLoadedProfiles().get(titles.get(i));
            System.out.println((i + 1) + ". " + profile.getSummaryPreview());
        }
        System.out.print("Введіть номер: ");
        try {
            int index = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (index >= 0 && index < titles.size()) {
                return titles.get(index);
            }
        } catch (NumberFormatException ignored) {
        }
        System.out.println("Некоректний номер профілю.");
        return null;
    }
}