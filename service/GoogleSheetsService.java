package com.example.Booking.review.page.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class GoogleSheetsService {

    private static final String APPLICATION_NAME = "Booking Review Page";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final String TOKENS_DIRECTORY_PATH = "tokens";

    private static final List<String> SCOPES = Collections.singletonList(
            "https://www.googleapis.com/auth/spreadsheets"
    );

    public static final String SPREADSHEET_ID = "1ZgYkkv0o9eeqRIT6fAuzFZOmyAuBr2HemNfGCiRmVgw";

    private Credential authorize() throws Exception {
        InputStream in = GoogleSheetsService.class.getResourceAsStream("/credentials.json");
        if (in == null) throw new Exception("credentials.json not found");

        GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));

        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JSON_FACTORY,
                clientSecrets,
                SCOPES)
                .setDataStoreFactory(new FileDataStoreFactory(Paths.get(TOKENS_DIRECTORY_PATH).toFile()))
                .setAccessType("offline")
                .build();

        LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
        return new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");
    }

    private Sheets getSheetsService() throws Exception {
        return new Sheets.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JSON_FACTORY,
                authorize())
                .setApplicationName(APPLICATION_NAME)
                .build();
    }

    // Append a review row
    public void appendReview(List<Object> rowData) throws Exception {
        Sheets service = getSheetsService();
        ValueRange body = new ValueRange().setValues(Arrays.asList(rowData));
        service.spreadsheets().values()
                .append(SPREADSHEET_ID, "Sheet1!A:C", body)
                .setValueInputOption("RAW")
                .execute();
    }

    // Read all reviews
    public List<List<Object>> getAllReviews() throws Exception {
        Sheets service = getSheetsService();
        ValueRange response = service.spreadsheets().values()
                .get(SPREADSHEET_ID, "Sheet1!A:C")
                .execute();
        return response.getValues();
    }
}
