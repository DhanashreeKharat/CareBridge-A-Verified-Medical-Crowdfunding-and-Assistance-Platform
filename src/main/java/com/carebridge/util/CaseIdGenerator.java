package com.carebridge.util;

import java.time.Year;
import java.util.Random;

public class CaseIdGenerator {

    private static final Random RANDOM = new Random();

    public static String generateCaseNumber() {
        int year = Year.now().getValue();
        int randomNum = 100000 + RANDOM.nextInt(900000);
        return String.format("MED-%d-IN-%d", year, randomNum);
    }

    public static String generateDonationNumber() {
        int randomNum = 10000 + RANDOM.nextInt(90000);
        return "DON" + randomNum;
    }

    public static String generateTransactionId() {
        int randomNum = 100000 + RANDOM.nextInt(900000);
        return "TXN" + randomNum;
    }
}
