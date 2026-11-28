package com.bp.bp.service;

import com.bp.bp.dto.UploadResponse;
import com.bp.bp.model.Transaction;
import com.bp.bp.model.User;
import com.bp.bp.repository.TransactionRepository;
import com.bp.bp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Service
public class StatementService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public StatementService(TransactionRepository transactionRepository, UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public UploadResponse upload(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please choose a CSV file");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Transaction> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null || !header.replace("\uFEFF", "").trim().equalsIgnoreCase("date,description,amount")) {
                throw new IllegalArgumentException("First line must be: date,description,amount");
            }
            String line;
            int lineNo = 1;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) {
                    continue;
                }
                rows.add(parseLine(line, lineNo, user));
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Could not read the file");
        }

        if (rows.isEmpty()) {
            throw new IllegalArgumentException("The file has no transactions");
        }
        transactionRepository.saveAll(rows);
        return new UploadResponse(rows.size());
    }

    private Transaction parseLine(String line, int lineNo, User user) {
        int first = line.indexOf(',');
        int last = line.lastIndexOf(',');
        if (first < 0 || first == last) {
            throw new IllegalArgumentException("Line " + lineNo + ": expected date,description,amount");
        }
        LocalDate date;
        try {
            date = LocalDate.parse(line.substring(0, first).trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Line " + lineNo + ": date must look like 2026-10-12");
        }
        String description = line.substring(first + 1, last).trim().replace("\"", "");
        if (description.isEmpty()) {
            throw new IllegalArgumentException("Line " + lineNo + ": description is empty");
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(line.substring(last + 1).trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Line " + lineNo + ": amount is not a number");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Line " + lineNo + ": amount must be greater than 0");
        }

        Transaction t = new Transaction();
        t.setUser(user);
        t.setDate(date);
        t.setDescription(description);
        t.setAmount(amount);
        return t;
    }
}