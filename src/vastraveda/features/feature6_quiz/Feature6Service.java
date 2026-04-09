package vastraveda.features.feature6_quiz;

import vastraveda.core.data.DataStore;
import vastraveda.core.models.ClothingItem;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Feature 6 — Clothing Quiz Service
 * Generates multiple-choice questions from DataStore clothing facts.
 */
public class Feature6Service {

    private static final int DEFAULT_QUESTION_COUNT = 10;
    private static final int OPTIONS_PER_QUESTION   = 4;
    private final Random random;

    public Feature6Service() {
        this.random = new Random();
    }

    // ─────────────────────────────────────────────
    //  Public API
    // ─────────────────────────────────────────────

    public List<QuizQuestion> generateQuiz(int count) {
        List<ClothingItem> allItems = DataStore.getAllItems();
        if (allItems == null || allItems.isEmpty()) {
            return Collections.emptyList();
        }

        List<QuizQuestion> pool = buildQuestionPool(allItems);
        Collections.shuffle(pool, random);

        int limit = Math.min(count, pool.size());
        return new ArrayList<>(pool.subList(0, limit));
    }

    public List<QuizQuestion> generateQuiz() {
        return generateQuiz(DEFAULT_QUESTION_COUNT);
    }

    public List<QuizQuestion> generateQuizByOccasion(String occasion, int count) {
        List<ClothingItem> filtered = DataStore.getAllItems()
                .stream()
                .filter(item -> occasion.equalsIgnoreCase(item.getOccasion()))
                .collect(Collectors.toList());

        List<QuizQuestion> pool = buildQuestionPool(filtered);
        Collections.shuffle(pool, random);

        int limit = Math.min(count, pool.size());
        return new ArrayList<>(pool.subList(0, limit));
    }

    public List<QuizQuestion> generateQuizByRegion(String region, int count) {
        List<ClothingItem> filtered = DataStore.getAllItems()
                .stream()
                .filter(item -> region.equalsIgnoreCase(item.getRegion()))
                .collect(Collectors.toList());

        List<QuizQuestion> pool = buildQuestionPool(filtered);
        Collections.shuffle(pool, random);

        int limit = Math.min(count, pool.size());
        return new ArrayList<>(pool.subList(0, limit));
    }

    public boolean checkAnswer(QuizQuestion question, int selectedIndex) {
        if (question == null) throw new IllegalArgumentException("Question must not be null");
        return selectedIndex == question.getCorrectOptionIndex();
    }

    public QuizResult calculateResult(List<QuizQuestion> questions, List<Integer> answers) {
        if (questions == null || answers == null || questions.size() != answers.size()) {
            throw new IllegalArgumentException("Lists must match in size");
        }

        int correct = 0;
        List<Boolean> breakdown = new ArrayList<>(questions.size());

        for (int i = 0; i < questions.size(); i++) {
            boolean right = checkAnswer(questions.get(i), answers.get(i));
            breakdown.add(right);
            if (right) correct++;
        }

        int total = questions.size();
        double percent = total > 0 ? (correct * 100.0 / total) : 0.0;
        String grade = resolveGrade(percent);

        return new QuizResult(correct, total, percent, grade, breakdown);
    }

    // ─────────────────────────────────────────────
    //  Question Generation — Private Helpers
    // ─────────────────────────────────────────────

    private List<QuizQuestion> buildQuestionPool(List<ClothingItem> items) {
        List<QuizQuestion> pool = new ArrayList<>();
        for (ClothingItem item : items) {
            safeAdd(pool, makeRegionQuestion(item, items));
            safeAdd(pool, makeFabricQuestion(item, items));
            safeAdd(pool, makeEraQuestion(item, items));
            safeAdd(pool, makeOccasionQuestion(item, items));
        }
        return pool;
    }

    private QuizQuestion makeRegionQuestion(ClothingItem item, List<ClothingItem> allItems) {
        if (isBlank(item.getRegion())) return null;
        String text = "Which region is the " + item.getName() + " traditionally associated with?";
        List<String> opts = buildDistractors(item.getRegion(), allItems.stream().map(ClothingItem::getRegion).collect(Collectors.toList()));
        return buildQuestion(text, opts, item.getRegion(), item.getDescription(), "Region");
    }

    private QuizQuestion makeFabricQuestion(ClothingItem item, List<ClothingItem> allItems) {
        if (isBlank(item.getFabricType())) return null;
        String text = "What fabric is the " + item.getName() + " primarily made from?";
        List<String> opts = buildDistractors(item.getFabricType(), allItems.stream().map(ClothingItem::getFabricType).collect(Collectors.toList()));
        return buildQuestion(text, opts, item.getFabricType(), item.getDescription(), "Fabric");
    }

    private QuizQuestion makeEraQuestion(ClothingItem item, List<ClothingItem> allItems) {
        if (isBlank(item.getEra())) return null;
        String text = "During which era did the " + item.getName() + " originate?";
        List<String> opts = buildDistractors(item.getEra(), allItems.stream().map(ClothingItem::getEra).collect(Collectors.toList()));
        return buildQuestion(text, opts, item.getEra(), item.getDescription(), "History");
    }

    private QuizQuestion makeOccasionQuestion(ClothingItem item, List<ClothingItem> allItems) {
        if (isBlank(item.getOccasion())) return null;
        String text = "The " + item.getName() + " is most commonly worn on which occasion?";
        List<String> opts = buildDistractors(item.getOccasion(), allItems.stream().map(ClothingItem::getOccasion).collect(Collectors.toList()));
        return buildQuestion(text, opts, item.getOccasion(), item.getDescription(), "Occasion");
    }

    private List<String> buildDistractors(String correctValue, List<String> valuePool) {
        List<String> distractors = valuePool.stream()
                .filter(v -> v != null && !v.isBlank() && !v.equalsIgnoreCase(correctValue))
                .distinct().collect(Collectors.toList());
        Collections.shuffle(distractors, random);
        List<String> options = new ArrayList<>();
        options.add(correctValue);
        int needed = OPTIONS_PER_QUESTION - 1;
        options.addAll(distractors.subList(0, Math.min(needed, distractors.size())));
        String[] fallbacks = {"None of the above", "Unknown", "Varies by tradition"};
        int i = 0;
        while (options.size() < OPTIONS_PER_QUESTION && i < fallbacks.length) {
            if (!options.contains(fallbacks[i])) options.add(fallbacks[i]);
            i++;
        }
        Collections.shuffle(options, random);
        return options;
    }

    private QuizQuestion buildQuestion(String text, List<String> options, String correctVal, String info, String cat) {
        int idx = options.indexOf(correctVal);
        return new QuizQuestion(text, options, Math.max(0, idx), info, cat);
    }

    private String resolveGrade(double percent) {
        if (percent >= 90) return "Textile Scholar";
        if (percent >= 70) return "Fabric Enthusiast";
        return "Curious Explorer";
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }
    private static void safeAdd(List<QuizQuestion> list, QuizQuestion q) { if (q != null) list.add(q); }
}