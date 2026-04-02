package com.example.studentmanagementsystem.utils;

import android.content.Context;
import android.os.Environment;

import com.example.studentmanagementsystem.models.Attendance;
import com.example.studentmanagementsystem.models.Student;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class PDFExporter {

    public static String exportStudentReport(Context context, Student student, List<Attendance> attendanceList) {
        String fileName = "Report_" + student.getName().replace(" ", "_") + ".pdf";
        File filePath = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName);

        Document document = new Document();

        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            document.add(new Paragraph("EduTrack Pro - Student Report"));
            document.add(new Paragraph("Name: " + student.getName()));
            document.add(new Paragraph("Roll Number: " + student.getRollNumber()));
            document.add(new Paragraph("Status: " + student.getStatus()));
            document.add(new Paragraph("\nAttendance Summary:"));
            
            double percentage = AttendanceCalculator.calculatePercentage(attendanceList);
            document.add(new Paragraph("Total Classes: " + attendanceList.size()));
            document.add(new Paragraph("Attendance Percentage: " + String.format("%.2f%%", percentage)));

            document.close();
            return filePath.getAbsolutePath();
        } catch (DocumentException | IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}