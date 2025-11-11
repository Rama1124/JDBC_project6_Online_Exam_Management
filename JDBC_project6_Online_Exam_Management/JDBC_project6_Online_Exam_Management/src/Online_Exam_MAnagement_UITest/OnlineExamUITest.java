package Online_Exam_MAnagement_UITest;

import java.sql.*;
import java.util.Scanner;

public class OnlineExamUITest {
	
	    static final String URL = "jdbc:mysql://localhost:3306/online_exam_db";
	    static final String USER = "root";  // your MySQL username
	    static final String PASSWORD = "root";  // your MySQL password

	    static Connection conn;
	    static Scanner sc = new Scanner(System.in);

	    public static void main(String[] args) {
	        try {
	            // Load driver and connect
	            Class.forName("com.mysql.cj.jdbc.Driver");
	            conn = DriverManager.getConnection(URL, USER, PASSWORD);
	            System.out.println("✅ Connected to Online Exam Database!");

	            while (true) {
	                System.out.println("\n===== ONLINE EXAM MANAGEMENT SYSTEM =====");
	                System.out.println("1. Add Question (Admin)");
	                System.out.println("2. View All Questions");
	                System.out.println("3. Register Student");
	                System.out.println("4. Take Exam");
	                System.out.println("5. View Results");
	                System.out.println("6. Exit");
	                System.out.print("Enter your choice: ");

	                int choice = sc.nextInt();
	                switch (choice) {
	                    case 1 -> addQuestion();
	                    case 2 -> viewQuestions();
	                    case 3 -> registerStudent();
	                    case 4 -> takeExam();
	                    case 5 -> viewResults();
	                    case 6 -> {
	                        System.out.println("👋 Exiting system. Goodbye!");
	                        conn.close();
	                        System.exit(0);
	                    }
	                    default -> System.out.println("❌ Invalid choice! Try again.");
	                }
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 1️⃣ Add Question (Admin)
	    static void addQuestion() {
	        try {
	            sc.nextLine(); // clear buffer
	            System.out.print("Enter question text: ");
	            String text = sc.nextLine();
	            System.out.print("Enter option A: ");
	            String a = sc.nextLine();
	            System.out.print("Enter option B: ");
	            String b = sc.nextLine();
	            System.out.print("Enter option C: ");
	            String c = sc.nextLine();
	            System.out.print("Enter option D: ");
	            String d = sc.nextLine();
	            System.out.print("Enter correct option (A/B/C/D): ");
	            String correct = sc.nextLine().toUpperCase();

	            String query = "INSERT INTO questions(question_text, option_a, option_b, option_c, option_d, correct_option) VALUES (?, ?, ?, ?, ?, ?)";
	            PreparedStatement pst = conn.prepareStatement(query);
	            pst.setString(1, text);
	            pst.setString(2, a);
	            pst.setString(3, b);
	            pst.setString(4, c);
	            pst.setString(5, d);
	            pst.setString(6, correct);
	            pst.executeUpdate();

	            System.out.println("📝 Question added successfully!");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 2️⃣ View All Questions
	    static void viewQuestions() {
	        try {
	            String query = "SELECT * FROM questions";
	            Statement st = conn.createStatement();
	            ResultSet rs = st.executeQuery(query);

	            System.out.println("\n--- All Questions ---");
	            while (rs.next()) {
	                System.out.println("Q" + rs.getInt("question_id") + ": " + rs.getString("question_text"));
	                System.out.println("A) " + rs.getString("option_a"));
	                System.out.println("B) " + rs.getString("option_b"));
	                System.out.println("C) " + rs.getString("option_c"));
	                System.out.println("D) " + rs.getString("option_d"));
	                System.out.println("Correct: " + rs.getString("correct_option"));
	                System.out.println("----------------------------------");
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 3️⃣ Register Student
	    static void registerStudent() {
	        try {
	            sc.nextLine();
	            System.out.print("Enter student name: ");
	            String name = sc.nextLine();
	            System.out.print("Enter email: ");
	            String email = sc.nextLine();

	            String query = "INSERT INTO students(name, email) VALUES(?, ?)";
	            PreparedStatement pst = conn.prepareStatement(query);
	            pst.setString(1, name);
	            pst.setString(2, email);
	            pst.executeUpdate();

	            System.out.println("🎓 Student registered successfully!");
	        } catch (SQLIntegrityConstraintViolationException e) {
	            System.out.println("⚠️ Email already exists! Use a different one.");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 4️⃣ Take Exam
	    static void takeExam() {
	        try {
	            System.out.print("Enter your registered student ID: ");
	            int studentId = sc.nextInt();

	            String check = "SELECT * FROM students WHERE student_id = ?";
	            PreparedStatement pst = conn.prepareStatement(check);
	            pst.setInt(1, studentId);
	            ResultSet student = pst.executeQuery();

	            if (!student.next()) {
	                System.out.println("❌ Invalid student ID!");
	                return;
	            }

	            String qQuery = "SELECT * FROM questions";
	            Statement st = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
	            ResultSet rs = st.executeQuery(qQuery);

	            int total = 0, score = 0;
	            sc.nextLine(); // clear buffer

	            System.out.println("\n===== EXAM STARTED =====");
	            while (rs.next()) {
	                total++;
	                System.out.println("\nQ" + total + ") " + rs.getString("question_text"));
	                System.out.println("A) " + rs.getString("option_a"));
	                System.out.println("B) " + rs.getString("option_b"));
	                System.out.println("C) " + rs.getString("option_c"));
	                System.out.println("D) " + rs.getString("option_d"));
	                System.out.print("Enter your answer (A/B/C/D): ");
	                String answer = sc.nextLine().toUpperCase();

	                if (answer.equals(rs.getString("correct_option"))) {
	                    score++;
	                }
	            }

	            System.out.println("\n✅ Exam completed!");
	            System.out.println("Score: " + score + " / " + total);

	            String insertResult = "INSERT INTO results(student_id, score, total) VALUES(?, ?, ?)";
	            PreparedStatement resPst = conn.prepareStatement(insertResult);
	            resPst.setInt(1, studentId);
	            resPst.setInt(2, score);
	            resPst.setInt(3, total);
	            resPst.executeUpdate();

	            System.out.println("💾 Result saved successfully!");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 5️⃣ View Results
	    static void viewResults() {
	        try {
	            String query = """
	                    SELECT r.result_id, s.name, s.email, r.score, r.total, r.exam_date
	                    FROM results r
	                    JOIN students s ON r.student_id = s.student_id
	                    ORDER BY r.exam_date DESC
	                    """;
	            Statement st = conn.createStatement();
	            ResultSet rs = st.executeQuery(query);

	            System.out.println("\n--- Exam Results ---");
	            while (rs.next()) {
	                System.out.println("Result ID: " + rs.getInt("result_id") +
	                        " | Student: " + rs.getString("name") +
	                        " (" + rs.getString("email") + ")" +
	                        " | Score: " + rs.getInt("score") + "/" + rs.getInt("total") +
	                        " | Date: " + rs.getTimestamp("exam_date"));
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	}
