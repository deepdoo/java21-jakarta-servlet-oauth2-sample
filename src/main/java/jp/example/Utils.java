package jp.example;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.DataStoreFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.client.util.store.MemoryDataStoreFactory;
import com.google.api.services.oauth2.Oauth2;
import com.google.api.services.oauth2.model.Userinfo;

public class Utils {

	/** Get application name from the runtime environment variable */
	static final String APP_NAME = "APP_NAME";

	/**
	 * Global instance of the {@link DataStoreFactory}. The best practice is to make it a single
	 * globally shared instance across your application.
	 */
	private static final MemoryDataStoreFactory DATA_STORE_FACTORY = MemoryDataStoreFactory.getDefaultInstance();
	private static FileDataStoreFactory FILE_DATA_STORE_FACTORY = null;
	static {
		try {
			FILE_DATA_STORE_FACTORY = new FileDataStoreFactory(
					new java.io.File("/workspace/auth"));
		} catch (IOException e) {
		}
	}

	/** Global instance of the HTTP transport. */
	static final HttpTransport HTTP_TRANSPORT = new NetHttpTransport();

	/** Global instance of the JSON factory. */
	static final GsonFactory JSON_FACTORY = new GsonFactory();

	/** Set your OAuth 2.0 Client Credentials */
	private static String CLIENT_ID = "";

	private static String CLIENT_SECRET = "";

	/** Scopes for requesting access to Google OAuth2 API */
	private static final List<String> SCOPES = Arrays.asList(
			"https://www.googleapis.com/auth/userinfo.profile",
			"https://www.googleapis.com/auth/userinfo.email");

	/** Returns the redirect URI for the given HTTP servlet request. */
	static String getRedirectUri(HttpServletRequest req) {
		GenericUrl url = new GenericUrl(req.getRequestURL().toString());
		url.setRawPath("/java21-jakarta-servlet-oauth2-sample/oauth2callback");
		//local
		url.setScheme("http");
		//url.setScheme("https");
		return url.build();
	}

	/**
	 * Loads the authorization code flow to be used across all HTTP servlet requests. It is only
	 * called during the first HTTP servlet request.
	 */
	public static GoogleAuthorizationCodeFlow newFlow() throws IOException {
		return new GoogleAuthorizationCodeFlow.Builder(
				HTTP_TRANSPORT, JSON_FACTORY, CLIENT_ID, CLIENT_SECRET, SCOPES)
						.setDataStoreFactory(FILE_DATA_STORE_FACTORY)//DATA_STORE_FACTORY)
						.build();
	}

	/**
	 * Returns the user ID for the given HTTP servlet request. This identifies your application's user
	 * and is used to assign and persist credentials to that user. Most commonly, this will be a user
	 * id stored in the session or even the session id itself.
	 */
	static String getUserId(HttpServletRequest req) throws ServletException, IOException {
		return req.getSession().getId();
	}

	/** Obtain end-user authorization grant for Google APIs and return username */
	public static String getUserInfo(Credential credential) throws IOException {
		Oauth2 oauth2Client = new Oauth2.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential)
				.setApplicationName(APP_NAME)
				.build();

		// Retrieve user profile
		Userinfo userInfo = oauth2Client.userinfo().get().execute();
		String username = userInfo.getGivenName();

		username += " " + userInfo.getFamilyName();
		username += "【" + userInfo.getEmail() + "】";
		username += ";" + userInfo.getPicture();
		return username;
	}
}
