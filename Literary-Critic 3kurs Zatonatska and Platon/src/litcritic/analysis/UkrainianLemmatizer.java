package litcritic.analysis;

import java.util.Arrays;

public class UkrainianLemmatizer extends AbstractRuleBasedLemmatizer {

    public UkrainianLemmatizer() {
        super(3);
        initializeIrregularForms();
        initializeSuffixes();
    }

    private void initializeIrregularForms() {
        irregularForms.put("був", "бути");
        irregularForms.put("була", "бути");
        irregularForms.put("було", "бути");
        irregularForms.put("були", "бути");
        irregularForms.put("буде", "бути");
        irregularForms.put("будуть", "бути");
        irregularForms.put("є", "бути");
        irregularForms.put("йшов", "йти");
        irregularForms.put("йшла", "йти");
        irregularForms.put("йшло", "йти");
        irregularForms.put("йшли", "йти");
        irregularForms.put("ішов", "йти");
        irregularForms.put("ішла", "йти");
        irregularForms.put("пішов", "піти");
        irregularForms.put("пішла", "піти");
        irregularForms.put("пішли", "піти");
        irregularForms.put("люди", "людина");
        irregularForms.put("людей", "людина");
        irregularForms.put("людям", "людина");
        irregularForms.put("людьми", "людина");
        irregularForms.put("діти", "дитина");
        irregularForms.put("дітей", "дитина");
        irregularForms.put("дітям", "дитина");
        irregularForms.put("дітьми", "дитина");
        irregularForms.put("очі", "око");
        irregularForms.put("очей", "око");
        irregularForms.put("очима", "око");
        irregularForms.put("мене", "я");
        irregularForms.put("мені", "я");
        irregularForms.put("мною", "я");
        irregularForms.put("тебе", "ти");
        irregularForms.put("тобі", "ти");
        irregularForms.put("тобою", "ти");
        irregularForms.put("його", "він");
        irregularForms.put("йому", "він");
        irregularForms.put("ним", "він");
        irregularForms.put("її", "вона");
        irregularForms.put("їй", "вона");
        irregularForms.put("нею", "вона");
        irregularForms.put("їх", "вони");
        irregularForms.put("їм", "вони");
        irregularForms.put("ними", "вони");
        irregularForms.put("сказав", "сказати");
        irregularForms.put("сказала", "сказати");
        irregularForms.put("сказали", "сказати");
        irregularForms.put("могла", "могти");
        irregularForms.put("міг", "могти");
        irregularForms.put("могли", "могти");
        irregularForms.put("бачив", "бачити");
        irregularForms.put("бачила", "бачити");
        irregularForms.put("бачили", "бачити");
        irregularForms.put("знав", "знати");
        irregularForms.put("знала", "знати");
        irregularForms.put("знали", "знати");
    }

    private void initializeSuffixes() {
        suffixes.addAll(Arrays.asList(
                "уватися", "юватися", "атися", "ятися", "итися", "тися",
                "увати", "ювати", "ами", "ями", "ові", "еві", "ого", "ому",
                "ими", "іми", "ою", "ею", "єю", "ів", "їв", "ій", "ий",
                "ої", "ах", "ях", "ам", "ям", "ом", "ем", "єм", "ла", "ло", "ли",
                "ти", "ть", "мо", "те", "а", "я", "у", "ю", "і", "и", "е", "о"
        ));
    }

    @Override
    public String getLanguageName() {
        return "Українська (словниково-правилова)";
    }
}