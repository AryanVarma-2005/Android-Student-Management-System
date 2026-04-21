package com.example.studentmanagementsystem.utils;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;

import androidx.core.content.FileProvider;

import com.example.studentmanagementsystem.models.Grade;
import com.example.studentmanagementsystem.models.Student;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ExcelExporter {

    public static Uri exportAcademicReport(Context context, 
                                             List<Student> students, 
                                             Map<String, List<Grade>> studentGrades,
                                             Map<String, String> courseNames,
                                             Map<String, Double> studentAttendance) {
        
        Workbook workbook = null;
        try {
            // Using HSSFWorkbook (.xls) for much better compatibility on Android
            // and to avoid issues with modern Java features missing in some Android versions.
            workbook = new HSSFWorkbook();
            Sheet sheet = workbook.createSheet("Academic Report");

            // Create Header Style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);

            // Header Row
            Row headerRow = sheet.createRow(0);
            String[] headers = {"Student Name", "Roll Number", "Subject", "Marks", "Total", "%", "Attendance"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 15 * 256); // Default width
            }

            int rowNum = 1;
            for (Student student : students) {
                List<Grade> grades = studentGrades.get(student.getStudentId());
                Double attendance = studentAttendance.get(student.getStudentId());
                
                if (grades != null && !grades.isEmpty()) {
                    for (Grade grade : grades) {
                        Row row = sheet.createRow(rowNum++);
                        row.createCell(0).setCellValue(student.getName());
                        row.createCell(1).setCellValue(student.getRollNumber());
                        String cName = courseNames.get(grade.getCourseId());
                        row.createCell(2).setCellValue(cName != null ? cName : "Unknown");
                        row.createCell(3).setCellValue(grade.getMarksObtained());
                        row.createCell(4).setCellValue(grade.getTotalMarks());
                        row.createCell(5).setCellValue(String.format("%.1f%%", grade.getPercentage()));
                        row.createCell(6).setCellValue(attendance != null ? String.format("%.1f%%", attendance) : "N/A");
                    }
                } else {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(student.getName());
                    row.createCell(1).setCellValue(student.getRollNumber());
                    row.createCell(2).setCellValue("No Grades");
                    row.createCell(6).setCellValue(attendance != null ? String.format("%.1f%%", attendance) : "N/A");
                }
            }

            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "Academic_Report_" + timeStamp + ".xls";
            Uri uri = null;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.ms-excel");
                contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 1);

                uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
                if (uri != null) {
                    try (OutputStream fos = context.getContentResolver().openOutputStream(uri)) {
                        if (fos != null) {
                            workbook.write(fos);
                            fos.flush();
                        }
                    }
                    contentValues.clear();
                    contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    context.getContentResolver().update(uri, contentValues, null, null);
                }
            } else {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File file = new File(downloadsDir, fileName);
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    workbook.write(fos);
                    fos.flush();
                }
                uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
            }
            return uri;

        } catch (Exception e) {
            Log.e("ExcelExporter", "Error exporting excel: " + e.getMessage(), e);
            return null;
        } finally {
            if (workbook != null) {
                try { workbook.close(); } catch (IOException ignored) {}
            }
        }
    }
}
