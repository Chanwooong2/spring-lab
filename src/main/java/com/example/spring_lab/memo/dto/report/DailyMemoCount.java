package com.example.spring_lab.memo.dto.report;

import java.time.LocalDate;

public interface DailyMemoCount {
    LocalDate getDay();
    Long getCnt();
}
