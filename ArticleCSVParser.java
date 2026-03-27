/*
 * I attest that the code in this file is entirely my own except for the starter
 * code provided with the assignment and the following exceptions:
 * <Enter all external resources and collaborations here. Note external code may
 * reduce your score but appropriate citation is required to avoid academic
 * integrity violations. Please see the Course Syllabus as well as the
 * university code of academic integrity:
 *  https://catalog.upenn.edu/pennbook/code-of-academic-integrity/ >
 * Signed,
 * Author: Mark Tretyak
 * Penn email: mtretyak@seas.upenn.edu
 * Date: 2026-03-26
 */

import java.io.*;
import java.util.*;

public class ArticleCSVParser {
    private final CharacterReader reader;
    private int iLine = 1;
    private int iRecord = 1;

    public ArticleCSVParser(CharacterReader reader) {
        this.reader = reader;
    }

    // The states for the Finite State Machine (FSM).
    private enum STATES {
        START_FIELD,
        IN_UNQUOTED,
        IN_QUOTED,
        QUOTE_END,
        SAW_CR        
    }

    /**
     * Reads the entire CSV stream and parses it into a map of Articles.
     *
     * @return A map where the key is the article's URI (String) and the value
     * is the fully populated Article object.
     * @throws IOException when the underlying reader encounters an error.
     * @throws CSVFormatException when the CSV file is formatted incorrectly.
     */
    public Map<String, Article> readAllArticles() throws IOException, CSVFormatException {
        // TODO: Add code here
        STATES state = STATES.START_FIELD;
        StringBuilder currentField = new StringBuilder();
        List<String> currentRecord = new ArrayList<>();
        Map<String, Article> articles = new HashMap<>();

        while(true){
            int ch = reader.read();
            switch(state){
                case START_FIELD:
                    if (ch == '"'){
                        state = STATES.IN_QUOTED;
                    } else if (ch == ','){
                        currentRecord.add("");
                        iRecord++;
                    } else if (ch == '\n'){
                        currentRecord.add("");
                        iLine++;
                        iRecord++;
                    } else if (ch == '\r'){
                        state = STATES.SAW_CR;
                    } else {
                        currentField.append((char) ch);
                        state = STATES.IN_UNQUOTED;
                    }
                    break;
                case IN_UNQUOTED:
                    if (ch == '"'){
                        throw new CSVFormatException(iLine)
                    } else if (ch == ','){
                        currentRecord.add(currentField.toString());
                        currentField.setLength(0);
                        state = STATES.START_FIELD;
                        iRecord++;
                    } else if (ch == '\n'){
                        currentRecord.add(currentField.toString());
                        currentField.setLength(0);
                        processRecord(currentRecord, articles);
                        currentRecord.clear();
                        state = STATES.START_FIELD;
                        iRecord++;
                        iLine++;
                    } else if (ch == '\r'){
                        state = STATES.SAW_CR;
                    } else {
                        currentField.append((char) ch);
                    }
                    break;
                case IN_QUOTED:
                    if (ch == '"'){
                        state = STATES.QUOTE_END;
                    } else {
                        currentField.append((char) ch);
                    }
                    break;
                case QUOTE_END:
                    if (ch == '"'){
                        currentField.append('"');
                        state = STATES.IN_QUOTED;
                    } else if (ch == ','){
                        currentRecord.add(currentField.toString());
                        currentField.setLength(0);
                        state = STATES.START_FIELD;
                        iRecord++;
                    } else if (ch == '\n'){
                        currentRecord.add(currentField.toString());
                        currentField.setLength(0);
                        processRecord(currentRecord, articles);
                        currentRecord.clear();
                        state = STATES.START_FIELD;
                        iLine++;
                        iRecord++;
                    } else if (ch == '\r'){
                        state = STATES.SAW_CR;
                    } else {
                        throw new CSVFormatException(iLine)
                    }
                    break;
                case SAW_CR:
                    if (ch == '\n'){
                        currentRecord.add(currentField.toString());
                        currentField.setLength(0);
                        processRecord(currentRecord, articles);
                        currentRecord.clear();
                        state = STATES.START_FIELD;
                        iLine++;
                        iRecord++;
                    } else {
                        currentRecord.add(currentField.toString());
                        currentField.setLength(0);
                        processRecord(currentRecord, articles);
                        currentRecord.clear();
                        iRecord++;
                        state = STATES.START_FIELD;
                        if (ch == '"') {
                            state = STATES.IN_QUOTED;
                        } else if (ch == ',') {
                            currentRecord.add("");
                            iRecord++;
                        } else {
                            currentField.append((char) ch);
                            state = STATES.IN_UNQUOTED;
                        }
                    }
                    break;
            if (ch == -1){
                if (!currentRecord.isEmpty() || currentField.length() > 0){
                    currentRecord.add(currentField.toString());
                    processRecord(currentRecord, articles);
                }
                break;
            }
        }

        return articles;
    }

    /**
     * Helper method to convert a parsed record (list of strings) into an Article
     * and add it to the map.
     */
    private void processRecord(List<String> rec, Map<String, Article> articles) throws CSVFormatException {
        // TODO: Add code here
        System.out.println(rec);
    }
}
