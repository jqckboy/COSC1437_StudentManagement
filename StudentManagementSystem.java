package finalJavaproject;

import java.util.ArrayList;
import java.util.Scanner;
import java.text.DecimalFormat;

public class StudentManagementSystem {
    // Class variables
    private static ArrayList<String> studentNames;
    private static ArrayList<String> studentIDs;
    private static ArrayList<Double> studentAverages;
    private static ArrayList<String> letterGrades;
    private static ArrayList<Double> scholarshipAmounts;
    
    private static String[] courseNames;
    private static String[] courseSections;
    private static double[] courseAverages;
    private static Scanner scanner;
    private static DecimalFormat df;

    public static void main(String[] args) {
        // Initialize all collections and utilities
        initializeSystem();
        
        try {
            System.out.print("Enter number of courses: ");
            int numberOfCourses = Integer.parseInt(scanner.nextLine().trim());
            
            if (numberOfCourses <= 0) {
                throw new IllegalArgumentException("Number of courses must be positive");
            }
            
            // Initialize course arrays
            courseNames = new String[numberOfCourses];
            courseSections = new String[numberOfCourses];
            courseAverages = new double[numberOfCourses];
            
            for (int i = 0; i < numberOfCourses; i++) {
                System.out.println("\nCourse " + (i + 1) + " Information:");
                System.out.print("Enter course name: ");
                courseNames[i] = scanner.nextLine().trim();
                System.out.print("Enter course section: ");
                courseSections[i] = scanner.nextLine().trim();
                
                // Clear previous course's student data
                clearStudentData();
                
                // Get student data for this course
                inputStudentData(i);
                
                // Calculate course average
                courseAverages[i] = calculateCourseAverage();
            }
            
            // Sort courses by average
            sortCourses();
            
            // Display results
            displayResults();
            
        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter a valid number");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    private static void initializeSystem() {
        studentNames = new ArrayList<String>();
        studentIDs = new ArrayList<String>();
        studentAverages = new ArrayList<Double>();
        letterGrades = new ArrayList<String>();
        scholarshipAmounts = new ArrayList<Double>();
        scanner = new Scanner(System.in);
        df = new DecimalFormat("0.00");
    }

    private static void clearStudentData() {
        studentNames.clear();
        studentIDs.clear();
        studentAverages.clear();
        letterGrades.clear();
        scholarshipAmounts.clear();
    }

    private static void inputStudentData(int courseIndex) {
        while (true) {
            System.out.print("\nEnter student name (or 'done' to finish): ");
            String name = scanner.nextLine().trim();
            
            if (name.equalsIgnoreCase("done")) {
                if (studentNames.isEmpty()) {
                    System.out.println("Please enter at least one student.");
                    continue;
                }
                break;
            }
            
            System.out.print("Enter student ID: ");
            String id = scanner.nextLine().trim();
            
            double total = 0;
            int gradeCount = 0;
            
            try {
                System.out.print("Enter number of grades: ");
                int numGrades = Integer.parseInt(scanner.nextLine().trim());
                
                if (numGrades <= 0) {
                    throw new IllegalArgumentException("Number of grades must be positive");
                }
                
                for (int i = 0; i < numGrades; i++) {
                    System.out.print("Enter grade " + (i + 1) + ": ");
                    double grade = Double.parseDouble(scanner.nextLine().trim());
                    
                    if (grade < 0 || grade > 100) {
                        throw new IllegalArgumentException("Grade must be between 0 and 100");
                    }
                    
                    total += grade;
                    gradeCount++;
                }
                
                double average = total / gradeCount;
                
                System.out.print("Add extra credit? (yes/no): ");
                String extraCredit = scanner.nextLine().trim();
                if (extraCredit.equalsIgnoreCase("yes")) {
                    System.out.print("Enter extra credit points: ");
                    double extraPoints = Double.parseDouble(scanner.nextLine().trim());
                    average += extraPoints;
                    if (average > 100) average = 100; // Cap at 100
                }
                
                studentNames.add(name);
                studentIDs.add(id);
                studentAverages.add(average);
                letterGrades.add(calculateLetterGrade(average));
                scholarshipAmounts.add(calculateScholarship(average));
                
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number");
                continue;
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
                continue;
            }
        }
    }

    private static String calculateLetterGrade(double average) {
        switch ((int) average / 10) {
            case 10:
            case 9: return "A";
            case 8: return "B";
            case 7: return "C";
            case 6: return "D";
            default: return "F";
        }
    }

    private static double calculateScholarship(double average) {
        if (average >= 95) return 750.00;
        if (average >= 90) return 500.00;
        if (average >= 85) return 250.00;
        return 0.00;
    }

    private static double calculateCourseAverage() {
        if (studentAverages.isEmpty()) return 0.0;
        double sum = 0;
        for (Double avg : studentAverages) {
            sum += avg.doubleValue();
        }
        return sum / studentAverages.size();
    }

    private static void sortCourses() {
        for (int i = 0; i < courseNames.length; i++) {
            for (int j = 0; j < courseNames.length - i - 1; j++) {
                if (courseAverages[j] < courseAverages[j + 1]) {
                    // Swap averages
                    double tempAvg = courseAverages[j];
                    courseAverages[j] = courseAverages[j + 1];
                    courseAverages[j + 1] = tempAvg;
                    
                    // Swap names
                    String tempName = courseNames[j];
                    courseNames[j] = courseNames[j + 1];
                    courseNames[j + 1] = tempName;
                    
                    // Swap sections
                    String tempSection = courseSections[j];
                    courseSections[j] = courseSections[j + 1];
                    courseSections[j + 1] = tempSection;
                }
            }
        }
    }

    private static void displayResults() {
        System.out.println("\n=== Course Summary (Sorted by Average) ===");
        for (int i = 0; i < courseNames.length; i++) {
            System.out.println("\nCourse: " + courseNames[i]);
            System.out.println("Section: " + courseSections[i]);
            System.out.println("Course Average: " + df.format(courseAverages[i]));
            System.out.println("Highest Grade: " + df.format(findHighestGrade()));
            System.out.println("Lowest Grade: " + df.format(findLowestGrade()));
            
            System.out.println("\nStudent Details:");
            for (int j = 0; j < studentNames.size(); j++) {
                System.out.println("\nName: " + studentNames.get(j));
                System.out.println("ID: " + studentIDs.get(j));
                System.out.println("Average: " + df.format(studentAverages.get(j)));
                System.out.println("Letter Grade: " + letterGrades.get(j));
                if (scholarshipAmounts.get(j) > 0) {
                    System.out.println("Scholarship Amount: $" + df.format(scholarshipAmounts.get(j)));
                }
            }
            System.out.println("\n----------------------------------------");
        }
    }

    private static double findHighestGrade() {
        if (studentAverages.isEmpty()) return 0.0;
        double highest = studentAverages.get(0);
        for (Double grade : studentAverages) {
            if (grade > highest) highest = grade;
        }
        return highest;
    }

    private static double findLowestGrade() {
        if (studentAverages.isEmpty()) return 0.0;
        double lowest = studentAverages.get(0);
        for (Double grade : studentAverages) {
            if (grade < lowest) lowest = grade;
        }
        return lowest;
    }
}


