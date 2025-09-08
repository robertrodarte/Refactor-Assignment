package com.robertrodarte.pq;

/**
 * Represents an SDSU student
 *
 * @param redId      Students Red ID
 * @param name       Student's name
 * @param email      Student's email
 * @param gpa        Student's GPA
 * @param unitsTaken Amount of units the student has taken
 */
public record Student(String redId, String name, String email, double gpa, int unitsTaken) {
    // Constants
    private static final double MAX_GPA = 4.0;
    private static final double MIN_GPA = 0.0;
    private static final double NORM_VAL = 1.0; // For priority normalization
    private static final int MAX_UNITS = 150; // For priority normalization
    private static final int MIN_UNITS = 0;
    private static final double UNITS_FRACTION = 0.7;
    private static final double GPA_FRACTION = 0.3;

    public Student {
        // Validate user passes information needed
        if (redId == null || redId.isBlank()) {
            throw new IllegalArgumentException("Red ID required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name required");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email required");
        }

        // Validate GPA is between 0 and 4.0
        if (gpa < MIN_GPA || gpa > MAX_GPA) {
            throw new IllegalArgumentException("Invalid GPA");
        }

        // Validate that students units
        if (unitsTaken < MIN_UNITS || unitsTaken > MAX_UNITS) {
            throw new IllegalArgumentException("Invalid units taken");
        }
    }

    /**
     * Calculate the priority based off units taken and gpa
     *
     * @return Priority value between 0 and 1
     */
    public double computePriority() {
        // Normalize values between 0 and 1
        double unitScore = Math.min(NORM_VAL, (unitsTaken / (double) MAX_UNITS));
        double gpaScore = Math.min(NORM_VAL, (gpa / MAX_GPA));

        // Return priority value based off percentages
        return (unitScore * UNITS_FRACTION) + (gpaScore * GPA_FRACTION);
    }
}
