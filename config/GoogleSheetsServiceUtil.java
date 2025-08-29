package com.example.Booking.review.page.config;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class GoogleSheetsServiceUtil {

    private static final String APPLICATION_NAME = "Booking Review Page";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final String TOKENS_DIRECTORY_PATH = "tokens";

    // ✅ Full read/write access
    private static final List<String> SCOPES = Collections.singletonList(
            "https://www.googleapis.com/auth/spreadsheets"
    );

    // <-- Put your spreadsheet ID here
    public static final String SPREADSHEET_ID = "1ZgYkkv0o9eeqRIT6fAuzFZOmyAuBr2HemNfGCiRmVgw";

    /**
     * Authorize and return a Credential object
     */
    private static Credential authorize() throws Exception {
        InputStream in = GoogleSheetsServiceUtil.class.getResourceAsStream("/credentials.json");
        if (in == null) throw new Exception("Resource not found: credentials.json");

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

    /**
     * Build and return a Sheets service object
     */
    public static Sheets getSheetsService() throws Exception {
        Credential credential = authorize();
        return new Sheets.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JSON_FACTORY,
                credential)
                .setApplicationName(APPLICATION_NAME)
                .build();
    }

    /**
     * Append a row to the spreadsheet
     */
    public static void appendRow(List<Object> rowData) throws Exception {
        Sheets service = getSheetsService();
        ValueRange body = new ValueRange().setValues(Arrays.asList(rowData));
        service.spreadsheets().values()
                .append(SPREADSHEET_ID, "Sheet1!A:C", body)
                .setValueInputOption("RAW")
                .execute();
    }

    /**
     * Read all rows
     */
    public static List<List<Object>> readRange(String range) throws Exception {
        Sheets service = getSheetsService();
        ValueRange response = service.spreadsheets().values()
                .get(SPREADSHEET_ID, range)
                .execute();
        return response.getValues();
    }
}
