package com.mize.assessment;

import com.mize.assessment.config.AppConfig;
import com.mize.assessment.model.ExchangeRateList;
import com.mize.assessment.storage.FileSystemStorage;
import com.mize.assessment.storage.MemoryStorage;
import com.mize.assessment.storage.Storage;
import com.mize.assessment.storage.WebServiceStorage;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        AppConfig config = AppConfig.getInstance();

        Storage<ExchangeRateList> memoryStorage = new MemoryStorage<>(config.getMemoryExpirationMillis());
        Storage<ExchangeRateList> fileStorage = new FileSystemStorage<>(
            config.getFilePath(),
            config.getFileExpirationMillis(),
            ExchangeRateList.class
        );
        Storage<ExchangeRateList> webServiceStorage = new WebServiceStorage(config.getFullApiUrl());

        List<Storage<ExchangeRateList>> storageChain = Arrays.asList(
            memoryStorage,
            fileStorage,
            webServiceStorage
        );

        ChainResource<ExchangeRateList> chainResource = new ChainResource<>(storageChain);

        System.out.println("Fetching exchange rates...\n");
        ExchangeRateList rates = chainResource.getValueSync();

        if (rates != null) {
            System.out.println("Base Currency: " + rates.getBase());
            System.out.println("Total Currencies: " + rates.getRates().size());
            System.out.println("\nSample Rates:");

            int count = 0;
            for (Map.Entry<String, Double> entry : rates.getRates().entrySet()) {
                System.out.printf("  %s: %.4f%n", entry.getKey(), entry.getValue());
                if (++count >= 10) break;
            }
        } else {
            System.out.println("Failed to retrieve exchange rates");
        }
    }
}

