package vastraveda.features.feature6_quiz;
import java.util.List;

public class QuizQuestion {
    private final String questionText;
    private final List<String> options;
    private final int correctOptionIndex;
    private final String explanation;
    private final String category;

    public QuizQuestion(String questionText, List<String> options, int correctOptionIndex, String explanation, String category) {
        this.questionText = questionText;
        this.options = options;
        this.correctOptionIndex = correctOptionIndex;
        this.explanation = explanation;
        this.category = category;
    }

    public String getQuestionText() { return questionText; }
    public List<String> getOptions() { return options; }
    public int getCorrectOptionIndex() { return correctOptionIndex; }
    public String getExplanation() { return explanation; }
    public String getCategory() { return category; }
}