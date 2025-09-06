 /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package org.apache.jspwiki.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.net.URL;

/**
 * gets the list of weather stations
 * outputs the identifiers to a file.
 *
 * @author AO
 */
public class Weather {

    static int counter = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("Hello World!");
        ObjectMapper om = new ObjectMapper();
        String startUrl = "https://api.weather.gov/stations";
        while (startUrl != null) {
            ObjectNode readTree = (ObjectNode) om.readTree(new URL(startUrl));
            ArrayNode array = (ArrayNode) readTree.get("features");
            for (int i = 0; i < array.size(); i++) {
                counter++;
                JsonNode item = array.get(i);
                /*
                {"id":"https://api.weather.gov/stations/0007W",
                "type":"Feature",
                "geometry":
                    {"type":"Point","coordinates":[-84.1787,30.53099]},
                "properties":{"@id":"https://api.weather.gov/stations/0007W","@type":"wx:ObservationStation",
                "elevation":{"unitCode":"wmoUnit:m","value":49.0728},
                "stationIdentifier":"0007W",
                "name":"Montford Middle",
                "timeZone":"America/New_York",
                "forecast":"https://api.weather.gov/zones/forecast/FLZ017",
                "county":"https://api.weather.gov/zones/county/FLC073",
                "fireWeatherZone":"https://api.weather.gov/zones/fire/FLZ017"}}
                */
                
                //https://api.weather.gov/stations/0007W/observations/latest
                System.out.println(item.get("properties").get("stationIdentifier").asText());
                //+ "  " + item.get("properties").get("name").asText() + " " 
                //+ item.get("geometry").get("coordinates"));
            }
            if (readTree.has("pagination") && readTree.get("pagination").has("next")) {
                startUrl = readTree.get("pagination").get("next").asText();
                if (startUrl != null && startUrl.trim().length() == 0) {
                    startUrl = null;
                    break;
                }
                
            } else {
                startUrl = null;
                break;
            }
        }
        System.out.println(counter);

    }

    private static void process(String startUrl) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
