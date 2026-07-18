package com.library.util;

import javax.swing.JTable;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.TableModel;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class ExcelExporter {

    public static void exportToCSV(JTable table) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Clean Library Report");
        
        int userSelection = fileChooser.showSaveDialog(null);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".csv")) {
                fileToSave = new File(filePath + ".csv");
            }

            try (FileOutputStream fos = new FileOutputStream(fileToSave);
                 OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
                 BufferedWriter bw = new BufferedWriter(osw)) {
                
                // បញ្ចូល UTF-8 BOM ការពារការបាក់ Font
                fos.write(0xEF);
                fos.write(0xBB);
                fos.write(0xBF);

                TableModel model = table.getModel();
                int rowCount = model.getRowCount();
                int colCount = model.getColumnCount();

                List<Object[]> activeRows = new ArrayList<>();
                List<Object[]> overdueRows = new ArrayList<>();
                List<Object[]> returnedRows = new ArrayList<>();

                // រត់បែងចែកក្រុមទិន្នន័យឱ្យបានត្រឹមត្រូវ
                for (int row = 0; row < rowCount; row++) {
                    Object[] rowData = new Object[colCount];
                    for (int col = 0; col < colCount; col++) {
                        rowData[col] = model.getValueAt(row, col);
                    }

                    String statusStr = rowData[5] != null ? rowData[5].toString() : "";
                    String borrowDateStr = rowData[4] != null ? rowData[4].toString().trim() : "";

                    if (statusStr.contains("Returned")) {
                        returnedRows.add(rowData);
                    } else if (statusStr.contains("Active")) {
                        // ឆែកលក្ខខណ្ឌ Overdue (បើលើសពី ៧ ថ្ងៃគិតចាប់ពីថ្ងៃខ្ចី)
                        boolean isOverdue = false;
                        try {
                            // កាត់យកតែទម្រង់ yyyy-MM-dd ទោះបីជាមានម៉ោងនាទីមកជាមួយក៏ដោយ
                            if (borrowDateStr.length() >= 10) {
                                borrowDateStr = borrowDateStr.substring(0, 10);
                            }
                            LocalDate borrowDate = LocalDate.parse(borrowDateStr);
                            LocalDate today = LocalDate.now();
                            long daysBetween = ChronoUnit.DAYS.between(borrowDate, today);

                            if (daysBetween > 7) {
                                isOverdue = true;
                            }
                        } catch (Exception ex) {
                            // បើមានបញ្ហា Parse ថ្ងៃខែ ឱ្យចាត់ទុកជា Active ធម្មតា សុវត្ថិភាពជាមុន
                            isOverdue = false; 
                        }

                        if (isOverdue) {
                            overdueRows.add(rowData);
                        } else {
                            activeRows.add(rowData); // រុញចូល Active Records ពិតប្រាកដ
                        }
                    }
                }

                // ១. សរសេរផ្នែកស្ថិតិសង្ខេប (SUMMARY DASHBOARD)
                bw.write("=== LIBRARY SYSTEM REPORT SUMMARY ==="); bw.newLine();
                bw.write("Report Generated Date," + LocalDate.now()); bw.newLine();
                bw.write("Total Borrow Records," + rowCount); bw.newLine();
                bw.write("Total Active Borrows (Normal)," + activeRows.size()); bw.newLine();
                bw.write("Total Overdue Records (>7 Days)," + overdueRows.size()); bw.newLine();
                bw.write("Total Returned Records," + returnedRows.size()); bw.newLine();
                bw.newLine();

                // មុខងារជំនួយសរសេរ Header ជួរឈរ
                Runnable writeHeader = () -> {
                    try {
                        for (int i = 0; i < colCount; i++) {
                            bw.write(model.getColumnName(i));
                            if (i < colCount - 1) bw.write(",");
                        }
                        bw.newLine();
                    } catch (IOException e) { e.printStackTrace(); }
                };

                // មុខងារជំនួយសរសេរទិន្នន័យជួរនីមួយៗ
                java.util.function.Consumer<List<Object[]>> writeSectionRows = (rowsList) -> {
                    try {
                        for (Object[] row : rowsList) {
                            for (int col = 0; col < colCount; col++) {
                                String cellValue = (row[col] != null) ? row[col].toString() : "";
                                
                                // សំអាតពាក្យបង្ហាញស្ថានភាពកុំអោយគាំង Font
                                if (col == 5) { 
                                    if (cellValue.contains("Returned")) {
                                        cellValue = "Returned";
                                    } else if (cellValue.contains("Active")) {
                                        if (overdueRows.contains(row)) {
                                            cellValue = "Active (OVERDUE)";
                                        } else {
                                            cellValue = "Active (Normal)";
                                        }
                                    }
                                }

                                if (cellValue.contains(",")) {
                                    cellValue = "\"" + cellValue + "\"";
                                }
                                bw.write(cellValue);
                                if (col < colCount - 1) bw.write(",");
                            }
                            bw.newLine();
                        }
                    } catch (IOException e) { e.printStackTrace(); }
                };

                // ២. សរសេរក្រុមទី១៖ OVERDUE
                bw.write("1. OVERDUE BORROW RECORDS (EXCEEDED 7 DAYS)"); bw.newLine();
                writeHeader.run();
                if (overdueRows.isEmpty()) { bw.write("No overdue records found.,,,,,"); bw.newLine(); }
                else { writeSectionRows.accept(overdueRows); }
                bw.newLine();

                // ៣. សរសេរក្រុមទី២៖ ACTIVE
                bw.write("2. ACTIVE BORROW RECORDS (WITHIN DEADLINE)"); bw.newLine();
                writeHeader.run();
                if (activeRows.isEmpty()) { bw.write("No active records found.,,,,,"); bw.newLine(); }
                else { writeSectionRows.accept(activeRows); }
                bw.newLine();

                // ៤. សរសេរក្រុមទី៣៖ RETURNED
                bw.write("3. COMPLETED RETURNED RECORDS"); bw.newLine();
                writeHeader.run();
                if (returnedRows.isEmpty()) { bw.write("No returned history found.,,,,,"); bw.newLine(); }
                else { writeSectionRows.accept(returnedRows); }

                JOptionPane.showMessageDialog(null, "Clean Report Exported Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Error exporting data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}