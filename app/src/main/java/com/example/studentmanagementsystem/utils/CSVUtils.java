package com.example.studentmanagementsystem.utils;

import com.example.studentmanagementsystem.models.Student;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class CSVUtils {
    public static List<Student> parseStudentsCSV(InputStream inputStream) throws IOException {
        List<Student> students = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        String line;
        // Skip header
        reader.readLine();
        while ((line = reader.readLine()) != null) {
            String[] tokens = line.split(",");
            if (tokens.length >= 2) {
                Student student = new Student();
                student.setName(tokens[0].trim());
                student.setRollNumber(tokens[1].trim());
                if (tokens.length > 2) student.setEmail(tokens[2].trim());
                student.setStatus(Constants.STATUS_ACTIVE);
                students.add(student);
            }
        }
        reader.close();
        return students;
    }
}