package vastraveda.features.feature6_quiz;
import java.util.List;

public class QuizResult {
    private final int score;
    private final int total;
    private final double percentage;
    private final String grade;
    private final List<Boolean> breakdown;

    public QuizResult(int score, int total, double percentage, String grade, List<Boolean> breakdown) {
        this.score = score;
        this.total = total;
        this.percentage = percentage;
        this.grade = grade;
        this.breakdown = breakdown;
    }
}