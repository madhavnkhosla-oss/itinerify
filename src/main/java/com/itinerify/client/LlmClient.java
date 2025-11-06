package com.itinerify.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class LlmClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(LlmClient.class);

    private static final String OPENROUTER_API_KEY = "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"; 
    private static final String OPENROUTER_API_URL = "https://openrouter.ai/api/v1/chat/completions";
    private static final String MODEL_NAME = "google/gemini-2.0-flash-exp:free"; 

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final String DEFAULT_LLM_RESPONSE = """
    json\n{\n  \"itinerary\": [\n    {\n      \"interest_category\": \"UNIQUE_ATTRACTIONS\",\n      \"day\": 1,\n      \"time\": \"EVENING\",\n      \"place\": \"Top of the Rock Observation Deck\",\n      \"address\": \"30 Rockefeller Plaza, New York, NY 10112\",\n      \"sunset_sunrise_place\": true,\n      \"minimum_time_duration\": 1.5,\n      \"ideal_time_duration\": 2,\n      \"city_pass\": true,\n      \"justification\": \"Offers stunning panoramic views of the city, especially beautiful at sunset, and is included in popular city passes.\"\n    },\n    {\n      \"interest_category\": \"UNIQUE_ATTRACTIONS\",\n      \"day\": 2,\n      \"time\": \"MORNING\",\n      \"place\": \"Statue of Liberty & Ellis Island\",\n      \"address\": \"New York, NY 10004\",\n      \"sunset_sunrise_place\": false,\n      \"minimum_time_duration\": 4,\n      \"ideal_time_duration\": 5,\n      \"city_pass\": true,\n      \"justification\": \"Iconic landmarks representing freedom and immigration history, offering a ferry tour and historical insights.\"\n    },\n    {\n      \"interest_category\": \"HISTORY\",\n      \"day\": 2,\n      \"time\": \"AFTERNOON\",\n      \"place\": \"9/11 Memorial & Museum\",\n      \"address\": \"180 Greenwich St, New York, NY 10007\",\n      \"sunset_sunrise_place\": false,\n      \"minimum_time_duration\": 2,\n      \"ideal_time_duration\": 3,\n      \"city_pass\": false,\n      \"justification\": \"A poignant memorial and museum honoring the victims of the 9/11 attacks and documenting the event's history.\"\n    },\n    {\n      \"interest_category\": \"SHOPPING\",\n      \"day\": 2,\n      \"time\": \"EVENING\",\n      \"place\": \"SoHo\",\n      \"address\": \"SoHo, New York, NY\",\n      \"sunset_sunrise_place\": false,\n      \"minimum_time_duration\": 2,\n      \"ideal_time_duration\": 3,\n      \"city_pass\": false,\n      \"justification\": \"Known for its trendy boutiques, art galleries, and upscale shopping experiences.\"\n    },\n    {\n      \"interest_category\": \"UNIQUE_ATTRACTIONS\",\n      \"day\": 3,\n      \"time\": \"MORNING\",\n      \"place\": \"Central Park\",\n      \"address\": \"New York, NY\",\n      \"sunset_sunrise_place\": false,\n      \"minimum_time_duration\": 2,\n      \"ideal_time_duration\": 4,\n      \"city_pass\": false,\n      \"justification\": \"A sprawling urban oasis offering various activities, from leisurely strolls to boat rides, and iconic landmarks.\"\n    },\n    {\n      \"interest_category\": \"UNIQUE_ATTRACTIONS\",\n      \"day\": 3,\n      \"time\": \"AFTERNOON\",\n      \"place\": \"Times Square\",\n      \"address\": \"Manhattan, NY 10036\",\n      \"sunset_sunrise_place\": false,\n      \"minimum_time_duration\": 1,\n      \"ideal_time_duration\": 2,\n      \"city_pass\": false,\n      \"justification\": \"A world-renowned entertainment hub known for its bright lights, theaters, and bustling atmosphere.\"\n    },\n    {\n      \"interest_category\": \"SHOPPING\",\n      \"day\": 3,\n      \"time\": \"EVENING\",\n      \"place\": \"Fifth Avenue\",\n      \"address\": \"Fifth Avenue, New York, NY\",\n      \"sunset_sunrise_place\": false,\n      \"minimum_time_duration\": 2,\n      \"ideal_time_duration\": 3,\n      \"city_pass\": false,\n      \"justification\": \"Famous for its high-end department stores and flagship designer boutiques, offering a luxury shopping experience.\"\n    },\n        {\n      \"interest_category\": \"UNIQUE_ATTRACTIONS\",\n      \"day\": 4,\n      \"time\": \"MORNING\",\n      \"place\": \"Brooklyn Bridge Park\",\n      \"address\": \"334 Furman St, Brooklyn, NY 11201\",\n      \"sunset_sunrise_place\": true,\n      \"minimum_time_duration\": 2,\n      \"ideal_time_duration\": 3,\n      \"city_pass\": false,\n      \"justification\": \"Offers stunning views of the Manhattan skyline and the Brooklyn Bridge, especially ideal for sunrise viewing and a final walk.\"\n    }\n  ],\n  \"food\": [\n    {\n      \"day\": 1,\n      \"time\": \"NIGHT\",\n      \"name\": \"Shake Shack Rockefeller Center\",\n      \"address\": \"49th Street and 6th Avenue, New York, NY 10111\"\n    },\n    {\n      \"day\": 2,\n      \"time\": \"MORNING\",\n      \"name\": \"Cafe Water View\",\n      \"address\": \"New York, NY 10004, Inside the Statue of Liberty\"\n    },\n    {\n      \"day\": 2,\n      \"time\": \"AFTERNOON\",\n      \"name\": \"Eataly Downtown\",\n      \"address\": \"101 Liberty St, New York, NY 10007\"\n    },\n    {\n      \"day\": 2,\n      \"time\": \"EVENING\",\n      \"name\": \"Prince Street Pizza\",\n      \"address\": \"27 Prince St A, New York, NY 10012\"\n    },\n    {\n      \"day\": 3,\n      \"time\": \"MORNING\",\n      \"name\": \"Ess-a-Bagel\",\n      \"address\": \"831 3rd Ave, New York, NY 10022\"\n    },\n    {\n      \"day\": 3,\n      \"time\": \"AFTERNOON\",\n      \"name\": \"Los Tacos No. 1\",\n      \"address\": \"43 W 41st St, New York, NY 10036\"\n    },\n    {\n      \"day\": 3,\n      \"time\": \"EVENING\",\n      \"name\": \"Gray's Papaya\",\n      \"address\": \"2090 Broadway, New York, NY 10023\"\n    },\n    {\n      \"day\": 4,\n      \"time\": \"MORNING\",\n      \"name\": \"Cecconi's Dumbo\",\n      \"address\": \"55 Water St, Brooklyn, NY 11201\"\n    }\n  ]\n}        
            """;

    private static final String PROMPT = """
        I am a travel agent. I want to make an itinerary for a client. They are visiting city of New York. 
        The duration of their visit is 3 days. The client is visiting between dates Nov 1, 2025 to Nov 4 2025. 
        They would only have partial time on day 1 as they would also be reaching the city on that day.

        The client will select a primary interest and a secondary interest for their visit.
        The enum values for primary and secondary interests are:
        - UNIQUE_ATTRACTIONS: We should give special preference to top 5 attractions of the city and places that are mentioned things like CIty Pass of the city, or maybe mentioned in other rankings. Also add places to see sunset and sunrise.
        - HISTORY: These are the places that are related to history of the city. You can mention museums, historical sites, etc.
        - SHOPPING: These are the places that are related to shopping of the city. You can mention famous shopping streets, malls, etc.

        The client has selected the following tags as a interests for their visit: Primary interest: UNIQUE_ATTRACTIONS, Secondary interest: SHOPPING

        Keep the itinerary such that geo located places are kept close to each other, so that the client can easily walk between them.
        For each day and time slot like (morning, afternoon, evening, night) give a place where the client can have a meal. 
        The place can be a restaurant, bakery, bar, cafe. The place should have a classic and local vide. Do not inlcude upscale or expensive places for meals.
        The meal place should be co-located withe places that visited on the same day and time slot.

        Respond with a JSON object containing the following fields:
        itinerary: A list of objects containing the following fields:
        - interest_category: This value of primary or secondary interest, depending on the place if it is part of primary or secondary interest.
        - day: The day of the visit. This is a integer value.
        - time: The time of the visit. This is a enum value. It can be MORNING, AFTERNOON, EVENING or NIGHT.
        - place: The place to visit. This is a string value.
        - address: The address of the place. This is a string value.
        - sunset_sunrise_place: The place to see sunset and sunrise. This is a boolean value.
        - minimum_time_duration: The minimum time duration required to visit the place in hours.
        - ideal_time_duration: The ideal time duration required to visit the place in hours.
        - city_pass: If the place is part of the city pass, this value will be true. This is a boolean value.
        - justification: The justification for the place to be included in the itinerary and at the given time slot. One sentence only. This is a string value.

        food: A list of objects containing the following fields:
        - day: The day of the visit. This is a string value.
        - time: The time of the visit. This is a enum value. It can be MORNING, AFTERNOON, EVENING or NIGHT.
        - name: The name of the restaurant. This is a string value.
        - address: The address of the restaurant. This is a string value.
    """;

     public static String getItinerary() {
        try {
            HttpClient client = HttpClient.newHttpClient();

            String requestBody = String.format("""
                {
                    "model": "%s",
                    "messages": [
                        {"role": "user", "content": "%s"}
                    ]
                }""", MODEL_NAME, PROMPT);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(OPENROUTER_API_URL))
                    .header("Authorization", "Bearer " + OPENROUTER_API_KEY)
                    .header("Content-Type", "application/json")
                    // Optional: Add X-Title and HTTP-Referer for OpenRouter leaderboards
                    // .header("X-Title", "My Java App")
                    // .header("HTTP-Referer", "https://myjavaapp.com")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 429) {
                LOGGER.error("Too many requests to LLM: " + response.statusCode());
                return DEFAULT_LLM_RESPONSE;
            } else if (response.statusCode() != 200) {
                throw new RuntimeException("Failed to get itinerary from LLM: " + response.statusCode());
            } else {
                JsonNode root = objectMapper.readTree(response.body());
                JsonNode contentNode = root.path("choices").get(0).path("message").path("content");
                return contentNode.toString();
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to get itinerary from LLM: " + e.getMessage());
        }
    } 
}
