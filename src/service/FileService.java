/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

// Implemented by: [Taha Shamsi] (Roll No: [26SP-056-CS])
public class FileService {
    public static final String DATA_DIR = "data";
    public static final String USERS_FILE = DATA_DIR + "/users.txt";
    public static final String MOVIES_FILE = DATA_DIR + "/movies.txt";
    public static final String BOOKINGS_FILE = DATA_DIR + "/bookings.txt";

    // Reads every non-empty line. Returns an empty list if no file yet.
    public static List<String> readLines(String path) {
        List<String> lines = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) return lines;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) lines.add(line.trim());
            }
        } catch (IOException e) {
            System.out.println("Could not read " + path + ": "
                    + e.getMessage());
        }
        return lines;
    }

    // Replaces the whole file with the given lines.
    public static void writeLines(String path, List<String> lines) {
        new File(DATA_DIR).mkdirs();
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            for (String line : lines) writer.println(line);
        } catch (IOException e) {
            System.out.println("Could not write " + path + ": "
                    + e.getMessage());
        }
    }

    // Adds one line at the end of the file.
    public static void appendLine(String path, String line) {
        new File(DATA_DIR).mkdirs();
        try (PrintWriter writer = new PrintWriter(new FileWriter(path, true))) {
            writer.println(line);
        } catch (IOException e) {
            System.out.println("Could not save to " + path + ": "
                    + e.getMessage());
        }
    }
}
