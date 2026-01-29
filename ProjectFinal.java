import java.util.*;
import java.io.*;

public class ProjectFinal {
    private static final String RESULTS_FILE = "quiz_results.txt";
    private static final String STUDENT_DATABASE_FILE = "student_database.txt";

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        Set<String> allowedStudents = loadStudentDatabase();

        while (true) {
            try {
                System.out.println("Welcome to Simple Quiz Program!");
                System.out.println("1. User Login");
                System.out.println("2. Admin Login");
                System.out.print("Enter your choice: ");

                int choice = input.nextInt();
                input.nextLine();

                if (choice == 1) {
                    System.out.print("Enter your name: ");
                    String name = input.nextLine();
                    System.out.print("Enter your roll number: ");
                    String rollNumber = input.nextLine();

                    String studentKey = name.trim().toLowerCase() + "," + rollNumber.trim().toLowerCase();
                    if (!allowedStudents.contains(studentKey)) {
                        System.out.println("Sorry, you are not registered to take the quiz.");
                    } else {
                        int score = takeQuiz(input, name, rollNumber);
                        showFeedback(score);
                    }

                } else if (choice == 2) {
                    while (true) {
                        System.out.print("Enter admin password: ");
                        String password = input.next();

                        if (password.equals("admin123")) {
                            adminMenu(input);
                            break;
                        } else {
                            System.out.println("Wrong password! Try again.");
                        }
                    }
                } else {
                    System.out.println("Invalid choice!");
                }

                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a number.");
                input.nextLine();
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
                input.nextLine();
            }
        }
        input.close();
    }

    private static Set<String> loadStudentDatabase() {
        Set<String> students = new HashSet<>();
        try {
            File file = new File(STUDENT_DATABASE_FILE);
            if (!file.exists()) {
                System.out.println("Student database file not found! No students can take the quiz.");
                return students;
            }

            Scanner fileScanner = new Scanner(file);
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();
                if (!line.isEmpty()) {
                    students.add(line.toLowerCase());
                }
            }
            fileScanner.close();
        } catch (Exception e) {
            System.out.println("Error loading student database: " + e.getMessage());
        }
        return students;
    }

    public static void adminMenu(Scanner input) {
        while (true) {
            try {
                System.out.println("\nAdmin Menu:");
                System.out.println("1. View Answer Keys");
                System.out.println("2. View All Quiz Results");
                System.out.println("3. Exit Admin Menu");
                System.out.print("Enter your choice: ");

                int choice = input.nextInt();

                if (choice == 1) {
                    showAnswers(input);
                } else if (choice == 2) {
                    viewAllResults();
                } else if (choice == 3) {
                    System.out.println("Exiting admin menu...");
                    break;
                } else {
                    System.out.println("Invalid choice!");
                }
            } catch (Exception e) {
                System.out.println("Error in admin menu: " + e.getMessage());
                input.nextLine();
            }
        }
    }

    public static void viewAllResults() {
        try {
            File file = new File(RESULTS_FILE);
            if (!file.exists()) {
                System.out.println("No results found yet!");
                return;
            }

            Scanner fileScanner = new Scanner(file);
            System.out.println("\n--- All Quiz Results ---");

            while (fileScanner.hasNextLine()) {
                System.out.println(fileScanner.nextLine());
            }

            fileScanner.close();
        } catch (Exception e) {
            System.out.println("Error reading results: " + e.getMessage());
        }
    }

    public static void showAnswers(Scanner input) {
        System.out.println("\n--- View Answer Key ---");
        System.out.println("1. Java");
        System.out.println("2. Python");
        System.out.println("3. English");
        System.out.print("Enter your choice: ");
        int subject = input.nextInt();

        System.out.println("\nChoose difficulty level:");
        System.out.println("1. Easy");
        System.out.println("2. Moderate");
        System.out.println("3. Hard");
        System.out.print("Your choice: ");
        int difficulty = input.nextInt();

        String filename = "";
        switch (subject) {
            case 1: filename = "java_questions.txt"; break;
            case 2: filename = "python_questions.txt"; break;
            case 3: filename = "english_questions.txt"; break;
            default:
                System.out.println("Invalid subject!");
                return;
        }

        String diff = "";
        switch (difficulty) {
            case 1: diff = "easy"; break;
            case 2: diff = "moderate"; break;
            case 3: diff = "hard"; break;
            default:
                System.out.println("Invalid difficulty!");
                return;
        }

        try {
            Scanner fileScanner = new Scanner(new File(filename));
            System.out.println("\n--- Answer Key ---");
            int qNum = 1;

            while (fileScanner.hasNextLine() && qNum <= 5) {
                String line = fileScanner.nextLine();
                String[] parts = line.split("\\|");

                if (parts[0].equalsIgnoreCase(diff)) {
                    System.out.println(qNum + ". " + parts[1]);
                    System.out.println("   Correct: " + parts[2]);
                    qNum++;
                }
            }

            fileScanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("Answer key file not found!");
        }
    }

    // Modified askQuestion to return 1 correct, 0 wrong, -1 invalid input
    public static int askQuestion(Scanner input, String correctAnswer) {
        System.out.print("[15 sec timer started] Your answer (A-D): ");
        long startTime = System.currentTimeMillis();
        String answer = input.next().trim().toUpperCase();
        long endTime = System.currentTimeMillis();
        long timeTaken = (endTime - startTime) / 1000;

        System.out.println("Time taken: " + timeTaken + "s - ");

        if (!(answer.equals("A") || answer.equals("B") || answer.equals("C") || answer.equals("D"))) {
            System.out.println("Invalid option! Please enter A, B, C, or D.");
            return -1;  // invalid input
        }

        if (timeTaken > 15) {
            System.out.println("Time's up!");
            return 0; // wrong due to timeout
        } else if (answer.equals(correctAnswer)) {
            System.out.println("Correct!");
            return 1; // correct answer
        } else {
            System.out.println("Wrong! Correct answer: " + correctAnswer);
            return 0; // wrong answer
        }
    }

    public static int takeQuiz(Scanner input, String name, String rollNumber) {
        System.out.println("\nChoose a subject:");
        System.out.println("1. Java");
        System.out.println("2. Python");
        System.out.println("3. English");
        System.out.print("Your choice: ");
        int subjectChoice = input.nextInt();
        input.nextLine();

        System.out.println("\nChoose difficulty level:");
        System.out.println("1. Easy");
        System.out.println("2. Moderate");
        System.out.println("3. Hard");
        System.out.print("Your choice: ");
        int difficultyChoice = input.nextInt();
        input.nextLine();

        String subject = "";
        String difficulty = "";

        switch (subjectChoice) {
            case 1: subject = "java"; break;
            case 2: subject = "python"; break;
            case 3: subject = "english"; break;
            default:
                System.out.println("Invalid subject choice!");
                return 0;
        }

        switch (difficultyChoice) {
            case 1: difficulty = "easy"; break;
            case 2: difficulty = "moderate"; break;
            case 3: difficulty = "hard"; break;
            default:
                System.out.println("Invalid difficulty choice!");
                return 0;
        }

        String[] questions = new String[5];
        String[] correctAnswers = new String[5];
        String[][] options = new String[5][4];

        try {
            Scanner fileScanner = new Scanner(new File(subject + "_questions.txt"));
            int count = 0;

            while (fileScanner.hasNextLine() && count < 5) {
                String line = fileScanner.nextLine();
                String[] parts = line.split("\\|");

                if (parts[0].equalsIgnoreCase(difficulty)) {
                    questions[count] = parts[1];
                    correctAnswers[count] = parts[2];
                    options[count][0] = parts[3];
                    options[count][1] = parts[4];
                    options[count][2] = parts[5];
                    options[count][3] = parts[6];

                    Random rand = new Random();
                    for (int i = 0; i < 4; i++) {
                        int randomIndex = rand.nextInt(4);
                        String temp = options[count][randomIndex];
                        options[count][randomIndex] = options[count][i];
                        options[count][i] = temp;
                    }

                    count++;
                }
            }
            fileScanner.close();

            if (count == 0) {
                System.out.println("No questions found!");
                return 0;
            }

            int score = 0;
            System.out.println("\n--- " + difficulty.toUpperCase() + " QUIZ ---");

            for (int i = 0; i < count; i++) {
                System.out.println("\nQuestion " + (i + 1) + ": " + questions[i]);
                System.out.println("A) " + options[i][0]);
                System.out.println("B) " + options[i][1]);
                System.out.println("C) " + options[i][2]);
                System.out.println("D) " + options[i][3]);

                int result = askQuestion(input, getOptionLetter(correctAnswers[i], options[i]));

                if (result == 1) {
                    score++;
                } else if (result == -1) {
                    // If invalid input, you could optionally ask again or just skip
                    // For simplicity, skipping question here
                    System.out.println("Skipping question due to invalid input.");
                }
            }

            System.out.println("\nYour score: " + score + "/" + count);

            try {
                PrintWriter writer = new PrintWriter(new FileWriter(RESULTS_FILE, true));
                writer.println(name + "," + rollNumber + "," + subject + "," + difficulty + "," + score);
                writer.close();
                System.out.println("Result saved!");
            } catch (Exception e) {
                System.out.println("Couldn't save result: " + e.getMessage());
            }

            return score;

        } catch (FileNotFoundException e) {
            System.out.println("Quiz file not found!");
            return 0;
        }
    }

    public static String getOptionLetter(String correct, String[] options) {
        for (int i = 0; i < 4; i++) {
            if (options[i].equals(correct)) return String.valueOf((char) ('A' + i));
        }
        return "";
    }

    public static void showFeedback(int score) {
        System.out.print("Result: ");
        if (score == 5) System.out.println("Perfect! *****");
        else if (score >= 4) System.out.println("Great! ****");
        else if (score >= 3) System.out.println("Good! ***");
        else System.out.println("Keep practicing! **");
    }
}