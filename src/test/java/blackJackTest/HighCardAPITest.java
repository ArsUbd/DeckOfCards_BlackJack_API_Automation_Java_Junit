package blackJackTest;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.HashMap;
import java.util.Map;

public class HighCardAPITest {

    public static String deckId;

    Map<String, Integer> cardValueMap;

    public HighCardAPITest() {
        cardValueMap = new HashMap<>();
        String[] ranks = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "JACK", "QUEEN", "KING", "ACE"};
        for (int i = 0; i < ranks.length; i++) {
            cardValueMap.put(ranks[i], i + 2);  // Assign card values: 2-14
        }
    }
    //added comment

    @Test
    public void testHighCardGame() {
        // Step 1: Set up REST Assured base URI
        RestAssured.baseURI = "https://deckofcardsapi.com/";
        RequestSpecification request = RestAssured.given();

        // Step 2: Create a new deck
        Response newDeckResponse = request.get("/api/deck/new/shuffle/?deck_count=1");
        Assert.assertEquals(200, newDeckResponse.getStatusCode());
        deckId = newDeckResponse.getBody().jsonPath().getString("deck_id");
        Assert.assertNotNull(deckId);

        // Step 3: Draw two cards (one for each player)
        Response drawResponse = request.get("/api/deck/" + deckId + "/draw/?count=2");
        Assert.assertEquals(200, drawResponse.getStatusCode());

        JSONObject json = new JSONObject(drawResponse.asString());
        JSONArray cards = json.getJSONArray("cards");

        Assert.assertEquals(2, cards.length());

        JSONObject card1 = cards.getJSONObject(0);
        JSONObject card2 = cards.getJSONObject(1);

        String player1Card = card1.getString("value");
        String player2Card = card2.getString("value");

        System.out.println("Player 1 draws: " + player1Card + " of " + card1.getString("suit"));
        System.out.println("Player 2 draws: " + player2Card + " of " + card2.getString("suit"));

        int player1Value = cardValueMap.get(player1Card);
        int player2Value = cardValueMap.get(player2Card);

        if (player1Value > player2Value) {
            System.out.println("🏆 Player 1 wins with " + player1Card);
        } else if (player2Value > player1Value) {
            System.out.println("🏆 Player 2 wins with " + player2Card);
        } else {
            System.out.println("🤝 It's a tie with " + player1Card);
        }
    }
}
