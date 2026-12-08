package fileexplorer.fileexplorer.auth;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.List;

/**
 * Ez az osztály felel a Google Drive API és az alkalmazásunk közötti kommunikációért.
 * A hitelesítési folyamatban az OAuth 2.0 autorizációs folyamatot használom (Authorization Code Flow) az
 * asztali alkalmazásokra optimalizálva. Ahhoz, hogy a felhasználó elfogadja a hozzájárulást, az alkalmazás
 * egy lokális Jetty webszervert indít a 8888-as portra a visszairányítási kérések fogadásához.
 *
 * A sikeres hitelesítés után a fájlrendszerben elmenti az alkalmazás a refresh tokent, melynek segítségével
 * újrahitelesítés nélkül is be tudunk lépni a Google Drive meghajtónkra.
 *
 */
public class GoogleDriveAuth {
    /**
     * Az alkalmazás neve, amely megjelenik a Google API kérésben.
     */
    private static final String APPLICATION_NAME = "Java File Manager";
    /**
     * A JSON adatok feldolgozásához használt Jackson
     */
    private static final JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();
    /**
     * A Google Drive-hoz kért teljes hozzáférési jogosultsági kör (scope).
     */
    private static final List<String> SCOPES = Collections.singletonList(DriveScopes.DRIVE);
    /**
     * Annak a mappának a neve ahova mentésre kerülnek a tokenek.
     */
    private static final String TOKENS_DIRECTORY_PATH = "tokens";

    /**
     * Beolvassa {@code credentials.json} fájlt, és amennyiben talál tokent akkor megnyitja a Google Drive meghajtót.
     * Ellenkező esetben egy lokális szervert indít a 8888-as portra, amin keresztül felhasználó jóvá tudja hagyni az alkalmazást.
     *
     * @param HTTP_TRANSPORT A hálózati kommunikációhoz használt megbízható HTTP transzport.
     * @return Az érvényes felhasználói hitelesítő adatokat tartalmazó Credential.
     * @throws IOException Ha biztonsági hiba lép fel a megbízható HTTP transzport inicializálásakor.
     */
    private static Credential getCredentials(final NetHttpTransport HTTP_TRANSPORT) throws IOException {
        InputStream in = GoogleDriveAuth.class.getResourceAsStream("/credentials.json");
        if (in == null) {
            throw new FileNotFoundException("Nincs elérhető token.");
        }
        GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));

        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                HTTP_TRANSPORT, JSON_FACTORY, clientSecrets, SCOPES)
                .setDataStoreFactory(new FileDataStoreFactory(new java.io.File(TOKENS_DIRECTORY_PATH)))
                .setAccessType("offline")
                .build();

        LocalServerReceiver reciever = new LocalServerReceiver.Builder().setPort(8888).build();
        return new AuthorizationCodeInstalledApp(flow, reciever).authorize("user");
    }

    /**
     * Ez a metódus építi fel a Drive példányt, amelyen keresztül el tudjuk érni a Google Drive meghajtót.
     * Előkszíti a HTTP transzportot és meghívja a {@link #getCredentials(NetHttpTransport)} kérést a
     * hitelesített adatok megszerzéséhez, majd felépíti a Drive példányt.
     * @return hitelesített Drive példány.
     * @throws IOException Ha hiba történik a hitelesítés vagy a konfigurációs fájl betöltése közben.
     * @throws GeneralSecurityException Ha biztonsági hiba lép fel a megbízható HTTP transzport inicializálásakor.
     */
    public static Drive getDriveService() throws IOException , GeneralSecurityException{
        final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
        return new Drive.Builder(HTTP_TRANSPORT, JSON_FACTORY, getCredentials(HTTP_TRANSPORT))
                .setApplicationName(APPLICATION_NAME)
                .build();
    }
}
