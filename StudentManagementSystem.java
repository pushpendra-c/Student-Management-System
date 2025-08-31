import java.io.*;
import java.util.*;

class Student {
    private String name;
    private int rollNumber;
    private String grade;
    private String email;
    private String phoneNumber;
    
    public Student(String name, int rollNumber, String grade, String email, String phoneNumber) {
        this.name = name;
        this.rollNumber = rollNumber;
        this.grade = grade;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }
    
    public String getName() { return name; }
    public int getRollNumber() { return rollNumber; }
    public String getGrade() { return grade; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    
    public void setName(String name) { this.name = name; }
    public void setGrade(String grade) { this.grade = grade; }
    public void setEmail(String email) { this.email = email; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    
    @Override
    public String toString() {
        return String.format("Roll: %d | Name: %s | Grade: %s | Email: %s | Phone: %s",
                rollNumber, name, grade, email, phoneNumber);
    }
    
    public String toCSV() {
        return rollNumber + "," + name + "," + grade + "," + email + "," + phoneNumber;
    }
    
    public static Student fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length == 5) {
            return new Student(parts[1], Integer.parseInt(parts[0]), parts[2], parts[3], parts[4]);
        }
        return null;
    }
}

class StudentManagementSystem {
    private List<Student> students;
    private Scanner scanner;
    private static final String FILE_NAME = "students.csv";
    
    public StudentManagementSystem() {
        students = new ArrayList<>();
        scanner = new Scanner(System.in);
        loadStudentsFromFile();
    }
    
    public void addStudent() {
        System.out.println("\n=== Add New Student ===");
        String name = getValidInput("Enter student name: ");
        int rollNumber = getValidRollNumber();
        String grade = getValidInput("Enter grade: ");
        String email = getValidEmail();
        String phoneNumber = getValidInput("Enter phone number: ");
        
        Student student = new Student(name, rollNumber, grade, email, phoneNumber);
        students.add(student);
        saveStudentsToFile();
        System.out.println("Student added successfully!");
    }
    
    public void removeStudent() {
        System.out.println("\n=== Remove Student ===");
        System.out.print("Enter roll number of student to remove: ");
        try {
            int rollNumber = Integer.parseInt(scanner.nextLine());
            boolean removed = students.removeIf(student -> student.getRollNumber() == rollNumber);
            if (removed) {
                saveStudentsToFile();
                System.out.println("Student removed successfully!");
            } else {
                System.out.println("Student with roll number " + rollNumber + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid roll number format.");
        }
    }
    
    public void searchStudent() {
        System.out.println("\n=== Search Student ===");
        System.out.println("1. Search by Roll Number");
        System.out.println("2. Search by Name");
        System.out.print("Choose search method: ");
        
        int choice = getValidChoice(1, 2);
        switch (choice) {
            case 1: searchByRollNumber(); break;
            case 2: searchByName(); break;
        }
    }
    
    private void searchByRollNumber() {
        System.out.print("Enter roll number: ");
        try {
            int rollNumber = Integer.parseInt(scanner.nextLine());
            Student student = findStudentByRollNumber(rollNumber);
            if (student != null) {
                System.out.println("\nStudent found:");
                System.out.println(student);
            } else {
                System.out.println("Student with roll number " + rollNumber + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid roll number format.");
        }
    }
    
    private void searchByName() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().toLowerCase();
        List<Student> foundStudents = new ArrayList<>();
        for (Student student : students) {
            if (student.getName().toLowerCase().contains(name)) {
                foundStudents.add(student);
            }
        }
        if (foundStudents.isEmpty()) {
            System.out.println("No students found with name containing: " + name);
        } else {
            System.out.println("\nFound " + foundStudents.size() + " student(s):");
            for (Student student : foundStudents) {
                System.out.println(student);
            }
        }
    }
    
    public void displayAllStudents() {
        System.out.println("\n=== All Students ===");
        if (students.isEmpty()) {
            System.out.println("No students in the system.");
            return;
        }
        System.out.println("Total students: " + students.size());
        System.out.println("----------------------------------------");
        for (Student student : students) {
            System.out.println(student);
        }
    }
    
    public void editStudent() {
        System.out.println("\n=== Edit Student Information ===");
        System.out.print("Enter roll number of student to edit: ");
        try {
            int rollNumber = Integer.parseInt(scanner.nextLine());
            Student student = findStudentByRollNumber(rollNumber);
            if (student != null) {
                System.out.println("Current information:");
                System.out.println(student);
                
                System.out.println("\nWhat would you like to edit?");
                System.out.println("1. Name");
                System.out.println("2. Grade");
                System.out.println("3. Email");
                System.out.println("4. Phone Number");
                System.out.print("Choose option: ");
                
                int choice = getValidChoice(1, 4);
                switch (choice) {
                    case 1: student.setName(getValidInput("Enter new name: ")); break;
                    case 2: student.setGrade(getValidInput("Enter new grade: ")); break;
                    case 3: student.setEmail(getValidEmail()); break;
                    case 4: student.setPhoneNumber(getValidInput("Enter new phone number: ")); break;
                }
                saveStudentsToFile();
                System.out.println("Student information updated successfully!");
            } else {
                System.out.println("Student with roll number " + rollNumber + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid roll number format.");
        }
    }
    
    private Student findStudentByRollNumber(int rollNumber) {
        for (Student student : students) {
            if (student.getRollNumber() == rollNumber) {
                return student;
            }
        }
        return null;
    }
    
    private String getValidInput(String prompt) {
        String input;
        while (true) {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("This field cannot be empty. Please try again.");
        }
    }
    
    private int getValidRollNumber() {
        while (true) {
            try {
                System.out.print("Enter roll number: ");
                int rollNumber = Integer.parseInt(scanner.nextLine());
                if (rollNumber <= 0) {
                    System.out.println("Roll number must be positive.");
                    continue;
                }
                if (findStudentByRollNumber(rollNumber) != null) {
                    System.out.println("Roll number already exists. Please enter a different roll number.");
                    continue;
                }
                return rollNumber;
            } catch (NumberFormatException e) {
                System.out.println("Invalid roll number format. Please enter a number.");
            }
        }
    }
    
    private String getValidEmail() {
        while (true) {
            String email = getValidInput("Enter email: ");
            if (email.contains("@") && email.contains(".")) {
                return email;
            }
            System.out.println("Invalid email format. Please include @ and domain.");
        }
    }
    
    private int getValidChoice(int min, int max) {
        while (true) {
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                if (choice >= min && choice <= max) {
                    return choice;
                }
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
            System.out.print("Choose option: ");
        }
    }
    
    private void saveStudentsToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            writer.println("RollNumber,Name,Grade,Email,Phone");
            for (Student student : students) {
                writer.println(student.toCSV());
            }
        } catch (IOException e) {
            System.out.println("Error saving data to file: " + e.getMessage());
        }
    }
    
    private void loadStudentsFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                Student student = Student.fromCSV(line);
                if (student != null) {
                    students.add(student);
                }
            }
            System.out.println("Loaded " + students.size() + " students from file.");
        } catch (IOException e) {
            System.out.println("Error loading data from file: " + e.getMessage());
        }
    }
    
    public void showMenu() {
        System.out.println("\n=== Student Management System ===");
        System.out.println("1. Add Student");
        System.out.println("2. Remove Student");
        System.out.println("3. Search Student");
        System.out.println("4. Display All Students");
        System.out.println("5. Edit Student");
        System.out.println("6. Exit");
        System.out.print("Choose an option: ");
    }
    
    public void start() {
        System.out.println("===== STUDENT MANAGEMENT SYSTEM =====");
        System.out.println("Welcome to the Student Management System!");
        while (true) {
            showMenu();
            int choice = getValidChoice(1, 6);
            switch (choice) {
                case 1: addStudent(); break;
                case 2: removeStudent(); break;
                case 3: searchStudent(); break;
                case 4: displayAllStudents(); break;
                case 5: editStudent(); break;
                case 6: 
                    System.out.println("Thank you for using Student Management System!");
                    return;
            }
        }
    }
    
    public static void main(String[] args) {
        StudentManagementSystem sms = new StudentManagementSystem();
        sms.start();
    }
}
