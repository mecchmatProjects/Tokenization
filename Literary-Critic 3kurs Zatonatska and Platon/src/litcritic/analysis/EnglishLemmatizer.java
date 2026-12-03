package litcritic.analysis;

import java.util.Arrays;

public class EnglishLemmatizer extends AbstractRuleBasedLemmatizer {

    public EnglishLemmatizer() {
        super(3);
        initializeIrregularForms();
        initializeSuffixes();
    }

    private void initializeIrregularForms() {
        irregularForms.put("am", "be");
        irregularForms.put("is", "be");
        irregularForms.put("are", "be");
        irregularForms.put("was", "be");
        irregularForms.put("were", "be");
        irregularForms.put("been", "be");
        irregularForms.put("being", "be");
        irregularForms.put("went", "go");
        irregularForms.put("gone", "go");
        irregularForms.put("saw", "see");
        irregularForms.put("seen", "see");
        irregularForms.put("said", "say");
        irregularForms.put("children", "child");
        irregularForms.put("men", "man");
        irregularForms.put("women", "woman");
        irregularForms.put("feet", "foot");
        irregularForms.put("teeth", "tooth");
        irregularForms.put("mice", "mouse");
        irregularForms.put("better", "good");
        irregularForms.put("best", "good");
        irregularForms.put("worse", "bad");
        irregularForms.put("worst", "bad");
        irregularForms.put("had", "have");
        irregularForms.put("has", "have");
        irregularForms.put("did", "do");
        irregularForms.put("done", "do");
        irregularForms.put("made", "make");
        irregularForms.put("came", "come");
        irregularForms.put("took", "take");
        irregularForms.put("taken", "take");
    }

    private void initializeSuffixes() {
        suffixes.addAll(Arrays.asList(
                "ingly", "edly", "ment", "ness", "tion", "ing", "ed", "es", "ly", "s"
        ));
    }

    @Override
    protected String applySpecialRules(String normalizedWord) {
        if (normalizedWord.endsWith("ies") && normalizedWord.length() > 4) {
            return normalizedWord.substring(0, normalizedWord.length() - 3) + "y";
        }
        if (normalizedWord.endsWith("ves") && normalizedWord.length() > 4) {
            return normalizedWord.substring(0, normalizedWord.length() - 3) + "f";
        }
        return null;
    }

    @Override
    public String getLanguageName() {
        return "Англійська (словниково-правилова)";
    }
}