package com.mayeconcept.taskapi;

public class TaskApplication {
    public static void main(String[] args) {
        String header = "================================\n";
        String message = "Task Management System \n" +
                "Version: 3.0 \n" +
                "Application started successfully \n";
        String footer = "================================";

        System.out.print(header);
        System.out.print(message);
        System.out.println(footer);
//        System.out.println("\n");


        long taskId = 101;
        String title = "Review API";
        int priority = 2;
        boolean completed = false;
        String description = "Review authentication endpoints";
        double estimatedHours = 2.5;
        long assignedUserId = 5001;
        boolean archived = false;
        String category = "B";
        int hourlyRate = 40;
        double actualHours = 3.5;
        int discountPercentage = 10;

        double estimatedDurationMinutes = estimatedHours * 60;
        double estimatedCost = hourlyRate * estimatedHours;
        double actualCost = hourlyRate * actualHours;
        double costDifference = actualCost - estimatedCost;
        double discount = actualCost * (discountPercentage / 100.0);
        double finalCost = actualCost - discount;



        String username = "John";

        System.out.println("Task Details");
        System.out.println("----------------------------");
        System.out.printf("%-15s : %s%n", "Task ID", taskId);
        System.out.printf("%-15s : %s%n", "Title", title);
        System.out.printf("%-15s : %s%n", "Description", description);
        System.out.printf("%-15s : %s%n", "Priority", priority);
        System.out.printf("%-15s : %s%n", "Completed", completed);
        System.out.printf("%-15s : %s%n", "Estimated Hours", estimatedHours);
        System.out.printf("%-15s : %s%n", "Assigned User", assignedUserId);
        System.out.printf("%-15s : %s%n", "Archived", archived);
        System.out.printf("%-15s : %s%n", "Category", category);

        System.out.printf("%-15s : %s%n", "Username", username);

        System.out.println("TASK COST SUMMARY");
        System.out.println("--------------------------------");
        System.out.printf("%-15s : %s%n", "Estimated Minutes", estimatedDurationMinutes);
        System.out.printf("%-15s : %s%n", "Estimated Cost", estimatedCost);
        System.out.printf("%-15s : %s%n", "Actual Cost", actualCost);
        System.out.printf("%-15s : %s%n", "Cost Difference", costDifference);
        System.out.printf("%-15s : %s%n", "Discount Percentage", discount);
        System.out.printf("%-15s : %s%n", "Final Cost", finalCost);

    }

    private void getTaskDetails(){

    }
}
