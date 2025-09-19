package com.ipodigest.notifier.service;

import com.ipodigest.notifier.model.IpoEvent;

import java.time.LocalDate;
import java.util.List;


public interface IpoIngestionService {

    List<IpoEvent> fetchFromPrimarySource(LocalDate fromDate, LocalDate toDate);

    List<IpoEvent> fetchFromSecondarySource(LocalDate fromDate, LocalDate toDate);

    List<IpoEvent> fetchAndMergeAllSources(LocalDate fromDate, LocalDate toDate);

    String generateFingerprint(IpoEvent ipoEvent);

    List<IpoEvent> refreshIpoData(boolean forceRefresh);
}