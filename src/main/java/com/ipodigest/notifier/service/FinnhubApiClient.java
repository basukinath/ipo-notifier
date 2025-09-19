package com.ipodigest.notifier.service;

import com.ipodigest.notifier.dto.FinnhubIpoResponse;

import java.time.LocalDate;


public interface FinnhubApiClient {
    

    FinnhubIpoResponse getIpoCalendar(LocalDate fromDate, LocalDate toDate);
}