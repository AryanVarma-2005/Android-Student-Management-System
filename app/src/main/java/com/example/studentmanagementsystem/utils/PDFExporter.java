package com.example.studentmanagementsystem.utils;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.core.content.FileProvider;

import com.example.studentmanagementsystem.models.Attendance;
import com.example.studentmanagementsystem.models.Grade;
import com.example.studentmanagementsystem.models.Student;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PDFExporter {

    private static final Font TITLE_FONT = new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD, new BaseColor(99, 102, 241));
    private static final Font SUBTITLE_FONT = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, BaseColor.DARK_GRAY);
    private static final Font NORMAL_FONT = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK);
    private static final Font BOLD_FONT = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.BLACK);

    public static Uri exportDetailedReport(Context context, 
                                          List<Student> students, 
                                          Map<String, List<Grade>> studentGrades,
                                          Map<String, Double> studentAttendance) {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String fileName = "Detailed_Student_Report_" + timeStamp + ".pdf";

        Document document = new Document();
        OutputStream fos = null;
        Uri uri = null;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
                contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 1);

                uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
                if (uri != null) {
                    fos = context.getContentResolver().openOutputStream(uri);
                }
            } else {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File file = new File(downloadsDir, fileName);
                fos = new FileOutputStream(file);
                uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
            }

            if (fos != null) {
                PdfWriter.getInstance(document, fos);
                document.open();

                // Header
                Paragraph title = new Paragraph("EduTrack Pro - Academic Performance Report", TITLE_FONT);
                title.setAlignment(Element.ALIGN_CENTER);
                document.add(title);

                document.add(new Paragraph("Generated on: " + new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date()), NORMAL_FONT));
                document.add(new Paragraph("\n"));

                // Students Table
                PdfPTable table = new PdfPTable(4);
                table.setWidthPercentage(100);
                table.setWidths(new float[]{3f, 2f, 2f, 2f});

                addTableCell(table, "Student Name", true);
                addTableCell(table, "Roll No", true);
                addTableCell(table, "Avg Marks", true);
                addTableCell(table, "Attendance", true);

                for (Student student : students) {
                    addTableCell(table, student.getName(), false);
                    addTableCell(table, student.getRollNumber(), false);
                    
                    // Calculate Average Grade
                    List<Grade> grades = studentGrades.get(student.getStudentId());
                    double avgMarks = 0;
                    if (grades != null && !grades.isEmpty()) {
                        for (Grade g : grades) avgMarks += g.getPercentage();
                        avgMarks /= grades.size();
                        addTableCell(table, String.format("%.1f%%", avgMarks), false);
                    } else {
                        addTableCell(table, "N/A", false);
                    }

                    // Attendance
                    Double attendance = studentAttendance.get(student.getStudentId());
                    if (attendance != null) {
                        addTableCell(table, String.format("%.1f%%", attendance), false);
                    } else {
                        addTableCell(table, "N/A", false);
                    }
                }

                document.add(table);
                document.close();
                fos.flush();
                fos.close();

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && uri != null) {
                    ContentValues contentValues = new ContentValues();
                    contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    context.getContentResolver().update(uri, contentValues, null, null);
                }

                return uri;
            }
        } catch (DocumentException | IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (fos != null) fos.close();
                if (document.isOpen()) document.close();
            } catch (IOException ignored) {}
        }
        return null;
    }

    private static void addTableCell(PdfPTable table, String text, boolean isHeader) {
        PdfPCell cell = new PdfPCell(new Phrase(text, isHeader ? BOLD_FONT : NORMAL_FONT));
        cell.setPadding(8);
        if (isHeader) {
            cell.setBackgroundColor(new BaseColor(241, 245, 249));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        }
        table.addCell(cell);
    }

    public static void openFile(Context context, Uri uri, String mimeType) {
        if (uri == null) return;
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, mimeType);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (Exception e) {
            Intent openDownloads = new Intent(Intent.ACTION_VIEW);
            openDownloads.setDataAndType(Uri.parse(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getPath()), "*/*");
            openDownloads.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                context.startActivity(openDownloads);
            } catch (Exception ignored) {}
        }
    }
}
