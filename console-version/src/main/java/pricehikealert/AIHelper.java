package pricehikealert;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

/**
 * AIHelper - the only class in the program that talks to the AI.
 * It reads the API address, model and key from config.txt, sends the prompt to the
 * ILMU chat completions API with HttpURLConnection, and returns the reply text.
 * JSON is built and read with plain String methods (indexOf, substring, charAt).
 * Any problem (no key, no internet, error reply) becomes an AIServiceException.
 */
public class AIHelper {

    private static final String PLACEHOLDER_KEY = "PASTE_YOUR_KEY_HERE";
    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int READ_TIMEOUT_MS = 60000;

    private String apiUrl = "https://api.ilmu.ai/v1/chat/completions";
    private String model = "ilmu-v3.1";
    private String key = "";

    /** Most AI requests allowed per hour (0 = no limit). Protects the API credit on a public demo. */
    private int maxCallsPerHour = 0;
    private long windowStart = 0;
    private int callsInWindow = 0;

    /** Reads settings from the config file. A missing file just means "no key". */
    public AIHelper(String configPath) {
        try {
            Scanner reader = new Scanner(new File(configPath), "UTF-8");
            while (reader.hasNextLine()) {
                String line = reader.nextLine().trim();
                int equalsAt = line.indexOf("=");
                if (line.startsWith("#") || equalsAt < 0) {
                    continue;
                }
                String name = line.substring(0, equalsAt).trim();
                String value = line.substring(equalsAt + 1).trim();
                if (name.equals("apiUrl")) {
                    apiUrl = value;
                } else if (name.equals("model")) {
                    model = value;
                } else if (name.equals("key")) {
                    key = value;
                } else if (name.equals("maxCallsPerHour")) {
                    try {
                        maxCallsPerHour = Integer.parseInt(value);
                    } catch (NumberFormatException e) {
                        maxCallsPerHour = 0; // a bad value means no limit
                    }
                }
            }
            reader.close();
        } catch (FileNotFoundException e) {
            key = "";
        }
    }

    /** Returns true if config.txt has a real-looking key (it does not test the network). */
    public boolean hasKey() {
        return key.length() > 0 && !key.equals(PLACEHOLDER_KEY);
    }

    public String getModel() {
        return model;
    }

    /**
     * Sends one prompt to the AI and returns its reply text.
     * Throws AIServiceException if there is no key, no connection, or an error reply.
     */
    public String ask(String prompt) throws AIServiceException {
        if (!hasKey()) {
            throw new AIServiceException("No API key in config.txt.");
        }
        checkRateLimit();
        String body = "{\"model\":\"" + escapeJson(model) + "\",\"messages\":[{\"role\":\"user\",\"content\":\""
                + escapeJson(prompt) + "\"}]}";
        try {
            HttpURLConnection connection = (HttpURLConnection) new URL(apiUrl).openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Authorization", "Bearer " + key);
            connection.setDoOutput(true);

            OutputStream out = connection.getOutputStream();
            out.write(body.getBytes("UTF-8"));
            out.close();

            int status = connection.getResponseCode();
            if (status != 200) {
                String error = readAll(connection.getErrorStream());
                throw new AIServiceException("The AI service replied with error " + status
                        + describeError(error));
            }
            return extractContent(readAll(connection.getInputStream()));
        } catch (IOException e) {
            throw new AIServiceException("Cannot reach the AI service (" + e.getClass().getSimpleName()
                    + "). Check the internet connection.");
        }
    }

    /**
     * Counts requests in the current one-hour window and throws once the limit is reached.
     * The window restarts one hour after it began.
     */
    private void checkRateLimit() throws AIServiceException {
        if (maxCallsPerHour <= 0) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - windowStart >= 60L * 60 * 1000) {
            windowStart = now;
            callsInWindow = 0;
        }
        if (callsInWindow >= maxCallsPerHour) {
            long minutesLeft = (windowStart + 60L * 60 * 1000 - now) / 60000 + 1;
            throw new AIServiceException("The AI is busy: the limit of " + maxCallsPerHour
                    + " requests per hour was reached. Try again in about " + minutesLeft + " minutes.");
        }
        callsInWindow++;
    }

    /** Reads a whole stream as UTF-8 text. Returns "" for a null stream. */
    private static String readAll(InputStream stream) {
        if (stream == null) {
            return "";
        }
        Scanner reader = new Scanner(stream, "UTF-8");
        String text = "";
        while (reader.hasNextLine()) {
            text = text + reader.nextLine() + "\n";
        }
        reader.close();
        return text;
    }

    /** Pulls the "message" text out of an error reply, if there is one. */
    private static String describeError(String json) {
        int at = json.indexOf("\"message\"");
        if (at < 0) {
            return ".";
        }
        int quote = json.indexOf("\"", json.indexOf(":", at) + 1);
        if (quote < 0) {
            return ".";
        }
        return ": " + readJsonString(json, quote);
    }

    /**
     * Finds choices[0].message.content in the reply and returns it as normal text.
     * Package-private so SelfCheck can test it without the internet.
     */
    static String extractContent(String json) throws AIServiceException {
        int choices = json.indexOf("\"choices\"");
        int message = json.indexOf("\"message\"", Math.max(choices, 0));
        int content = json.indexOf("\"content\"", Math.max(message, 0));
        if (choices < 0 || message < 0 || content < 0) {
            throw new AIServiceException("The AI reply was not in the expected format.");
        }
        int colon = json.indexOf(":", content + 9);
        int quote = json.indexOf("\"", colon + 1);
        // If the value is null (not a string), the next character after the colon is not a quote.
        if (colon < 0 || quote < 0 || json.substring(colon + 1, quote).trim().length() > 0) {
            throw new AIServiceException("The AI reply had no text.");
        }
        String text = readJsonString(json, quote).trim();
        if (text.length() == 0) {
            throw new AIServiceException("The AI reply was empty.");
        }
        return text;
    }

    /**
     * Reads a JSON string that starts at the given opening quote, turning escapes
     * such as \n, \" and é back into normal characters.
     */
    static String readJsonString(String json, int openingQuote) {
        String result = "";
        int i = openingQuote + 1;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '"') {
                break;
            }
            if (c == '\\' && i + 1 < json.length()) {
                char next = json.charAt(i + 1);
                if (next == 'n') {
                    result = result + "\n";
                } else if (next == 't') {
                    result = result + "\t";
                } else if (next == 'r') {
                    result = result + "";
                } else if (next == 'u' && i + 5 < json.length()) {
                    result = result + (char) Integer.parseInt(json.substring(i + 2, i + 6), 16);
                    i = i + 4;
                } else {
                    result = result + next; // covers \" \\ and \/
                }
                i = i + 2;
            } else {
                result = result + c;
                i++;
            }
        }
        return result;
    }

    /** Escapes text so it can sit inside a JSON string. */
    public static String escapeJson(String text) {
        String result = "";
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '"') {
                result = result + "\\\"";
            } else if (c == '\\') {
                result = result + "\\\\";
            } else if (c == '\n') {
                result = result + "\\n";
            } else if (c == '\r') {
                result = result + "";
            } else if (c == '\t') {
                result = result + "\\t";
            } else {
                result = result + c;
            }
        }
        return result;
    }
}
