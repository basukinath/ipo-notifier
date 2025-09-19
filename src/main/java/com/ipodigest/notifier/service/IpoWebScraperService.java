package com.ipodigest.notifier.service;

import com.ipodigest.notifier.model.IpoEvent;

import java.util.List;


public interface IpoWebScraperService {
    

    List<IpoEvent> scrapeFromIpoWatch();
    

    List<IpoEvent> scrapeFromIciciDirect();
    

    List<IpoEvent> scrapeFromZerodha();
    

    List<IpoEvent> scrapeFromAllSources();
}