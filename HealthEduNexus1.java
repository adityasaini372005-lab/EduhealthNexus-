import java.util.*;
import java.io.*;

// Model Classes
class User {
    private String name;
    private int age;
    private String healthCondition;

    public User(String name, int age, String healthCondition) {
        this.name = name;
        this.age = age;
        this.healthCondition = healthCondition;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getHealthCondition() {
        return healthCondition;
    }
}

class HealthTopic {
    private String title;
    private String content;

    public HealthTopic(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }
}

class Quiz {
    private String question;
    private List<String> options;
    private int correctOptionIndex;

    public Quiz(String question, List<String> options, int correctOptionIndex) {
        this.question = question;
        this.options = options;
        this.correctOptionIndex = correctOptionIndex;
    }

    public String getQuestion() {
        return question;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }

    public boolean isCorrect(int userAnswer) {
        return userAnswer == correctOptionIndex;
    }
}

class SymptomChecker {
    public static String checkSymptoms(String symptoms) {
        symptoms = symptoms.toLowerCase();
        if (symptoms.contains("fever") && symptoms.contains("cough")) {
            return "Possible flu. Rest and hydrate. If it persists, consult a doctor.";
        } else if (symptoms.contains("headache")) {
            return "Possible migraine or tension. Drink water and rest.";
        } else {
            return "Symptoms not recognized. Please consult a professional.";
        }
    }
}

// ===== Service Classes =====
class ReminderManager extends Thread {
    private boolean running = false;

    public void run() {
        while (running) {
            try {
                Thread.sleep(60000); // 10 seconds
                System.out.println("[Reminder] Stay hydrated and take breaks!");
            } catch (InterruptedException e) {
                System.out.println("Reminder stopped.");
                 running = false;
            }
        }
    }

    public void stopReminder() {
        running = false;
    }
}

class LearningTracker {
    private List<String> completedTopics = new ArrayList<>();

    public void markCompleted(String topic) {
        completedTopics.add(topic);
    }

    public void showProgress() {
        System.out.println("\n📚 Completed Topics:");
        for (String topic : completedTopics) {
            System.out.println("✓ " + topic);
        }
    }
}

class QuizService {
    private Scanner scanner = new Scanner(System.in);

    public void startQuiz(List<Quiz> quizzes) {
        int score = 0;

        for (Quiz q : quizzes) {
            System.out.println("\n" + q.getQuestion());
            List<String> opts = q.getOptions();
            for (int i = 0; i < opts.size(); i++) {
                System.out.println((i + 1) + ". " + opts.get(i));
            }

            System.out.print("Your answer: ");
            int ans = scanner.nextInt();
            if (q.isCorrect(ans - 1)) {
                score++;
                System.out.println("✅ Correct!");
            } else {
                System.out.println("❌ Wrong!");
            }
        }

        System.out.println("\n🏆 Your Score: " + score + "/" + quizzes.size());
    }
}

// ===== FileHandler Class =====
class FileHandler {
    public static List<HealthTopic> loadTopics(String filePath) {
        List<HealthTopic> topics = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String title;
            while ((title = br.readLine()) != null) {
                String content = br.readLine();
                topics.add(new HealthTopic(title, content));
            }
        } catch (IOException e) {
            System.out.println("Error reading topics: " + e.getMessage());
        }
        return topics;
    }

    public static List<Quiz> loadQuizzes(String filePath) {
        List<Quiz> quizzes = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String question = line;
                List<String> options = new ArrayList<>();
                for (int i = 0; i < 4; i++)
                    options.add(br.readLine());
                int correct = Integer.parseInt(br.readLine());
                quizzes.add(new Quiz(question, options, correct));
            }
        } catch (IOException e) {
            System.out.println("Error reading quizzes: " + e.getMessage());
        }
        return quizzes;
    }
}

// ===== Main Application =====
public class HealthEduNexus1 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        LearningTracker tracker = new LearningTracker();
        ReminderManager reminder = new ReminderManager();
        reminder.start();

        System.out.println("=== Welcome to HealthEdu Nexus ===");
        System.out.print("Enter your name: ");
        String name = sc.nextLine();
        System.out.print("Enter your age: ");
        int age = sc.nextInt();
        sc.nextLine(); // consume newline
        System.out.print("Enter any health condition (e.g., diabetes, none): ");
        String condition = sc.nextLine();

        User user = new User(name, age, condition);

        while (true) {
            System.out.println("\n=== Menu ===");
            System.out.println("1. View Health Topics");
            System.out.println("2. Take Health Quiz");
            System.out.println("3. Check Symptoms");
            System.out.println("4. View Progress");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = sc.nextInt();
            sc.nextLine(); // clear

            switch (choice) {
                case 1:
                    List<HealthTopic> topics = FileHandler.loadTopics("topics.txt");
                    for (HealthTopic topic : topics) {
                        System.out.println("\n📘 " + topic.getTitle());
                        System.out.println(topic.getContent());
                        tracker.markCompleted(topic.getTitle());
                    }
                    break;
                case 2:
                    List<Quiz> quizzes = FileHandler.loadQuizzes("quizzes.txt");
                    new QuizService().startQuiz(quizzes);
                    break;
                case 3:
                    System.out.print("Enter symptoms (e.g., fever, cough): ");
                    String symptoms = sc.nextLine();
                    System.out.println(SymptomChecker.checkSymptoms(symptoms));
                    break;
                case 4:
                    tracker.showProgress();
                    break;
                case 5:
                    System.out.println("Goodbye, " + user.getName() + "!");
                    reminder.interrupt();
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}

