/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.apache.jspwiki.weather;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.io.FileUtils;

/**
 * gets the current conditions from all weather stations
 * outputs a CSV containing lat/lon and temp
 * @author AO
 */
public class FetchCurrentConditions {

    public static void main(String[] args) throws Exception {
        ObjectMapper om = new ObjectMapper();

        List<String> readLines = FileUtils.readLines(new File("weatherstations.txt"), "UTF-8");
        ThreadPoolExecutor exec = new ThreadPoolExecutor(4, 4, 30, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
        FileWriter fw = new FileWriter("weather.csv");
        AtomicInteger counter = new AtomicInteger();
        for (String s : readLines) {
            exec.submit(new Thread(new Runnable() {
                @Override
                public void run() {
                    String url = "https://api.weather.gov/stations/" + s + "/observations/latest";
                    // 1. Create a URL object
                    HttpURLConnection connection = null;

                    ObjectNode readTree;
                    try {
                        URL url2 = new URL(url); // Replace with your target URL

                        // 2. Open a connection and cast to HttpURLConnection
                        connection = (HttpURLConnection) url2.openConnection();

                        // 4. Set request headers using setRequestProperty()
                        connection.setRequestProperty("User-Agent", "https://github.com/spyhunter99/weatherapp");

                        // 5. Get the response code
                        int responseCode = connection.getResponseCode();
                        if (responseCode != 200) {
                             System.err.println(s + " skipped due to " + responseCode);
                            return;
                        }
                        readTree = (ObjectNode) om.readTree(connection.getInputStream());
                        connection.disconnect();
                    } catch (Exception ex) {
                        System.err.println(ex);
                        return;
                    } finally {
                        if (connection != null) {
                            connection.disconnect();
                        }
                    }
                    if (readTree.get("properties").get("temperature").get("value").asText() == null) {
                        System.err.println(s + "skipped no temp");
                    }
                    StringBuilder sb = new StringBuilder();
                    sb.append(readTree.get("geometry").get("coordinates"));
                    //stationId
                    sb.append(",");
                    sb.append(readTree.get("properties").get("stationName").asText());
                    sb.append(",");
                    sb.append(readTree.get("properties").get("timestamp").asText());
                    sb.append(",");
                    sb.append(readTree.get("properties").get("temperature").get("value").asText());
                    sb.append("\n");
                    synchronized (fw) {
                        try {
                            fw.write(sb.toString());
                            fw.flush();
                        } catch (IOException ex) {
                            Logger.getLogger(FetchCurrentConditions.class.getName()).log(Level.SEVERE, null, ex);
                        }
                    }
                    System.out.println(counter.incrementAndGet() + "/" + readLines.size());

                }
            }));

        }
        exec.shutdown();
        exec.awaitTermination(3, TimeUnit.DAYS);
        fw.flush();
        fw.close();
        System.out.println("completed " + counter.get() + "/" + readLines.size());
    }
}
