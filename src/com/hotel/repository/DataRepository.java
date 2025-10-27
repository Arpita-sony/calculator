package com.hotel.repository;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataRepository<T> {
    private String filePath;
    private DataParser<T> parser;
    
    public interface DataParser<T> {
        T fromCSV(String csv);
        String toCSV(T item);
    }
    
    public DataRepository(String filePath, DataParser<T> parser) {
        this.filePath = filePath;
        this.parser = parser;
        ensureFileExists();
    }
    
    private void ensureFileExists() {
        File file = new File(filePath);
        File parentDir = file.getParentFile();
        
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
        
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                System.err.println("Error creating file: " + e.getMessage());
            }
        }
    }
    
    public List<T> findAll() {
        List<T> items = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    try {
                        items.add(parser.fromCSV(line));
                    } catch (Exception e) {
                        System.err.println("Error parsing line: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
        
        return items;
    }
    
    public void save(T item) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(parser.toCSV(item));
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }
    
    public void saveAll(List<T> items) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (T item : items) {
                writer.write(parser.toCSV(item));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving all data: " + e.getMessage());
        }
    }
    
    public void clear() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("");
        } catch (IOException e) {
            System.err.println("Error clearing file: " + e.getMessage());
        }
    }
}
