package blackJackTest;

import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;


public class BlackJack {

	public static String userID2;
	
	@Test()
    public void TC1_conformSiteIsUp() {
        RestAssured.baseURI = "https://deckofcardsapi.com/";
        RequestSpecification request = RestAssured.given();
        Response response = request.get();

        Assert.assertEquals(response.getStatusCode(), 200);
        
    }
	
	@Test
    public void TC2_checkBlackJack() {
        RestAssured.baseURI = "https://deckofcardsapi.com/";
        RequestSpecification request = RestAssured.given();
        Response response = request.get("/api/deck/new/?deck_count=6");

        Assert.assertEquals(response.getBody().jsonPath().getString("success"), "true");
        Assert.assertEquals(response.getBody().jsonPath().getString("shuffled"), "false");
        Assert.assertEquals(response.getBody().jsonPath().getString("remaining"), "312");
       
        userID2 = response.getBody().jsonPath().getString("deck_id");
        
        Response responseShuffledDeck = request.get("api/deck/"+userID2+"/shuffle/");

        Assert.assertEquals(responseShuffledDeck.getBody().jsonPath().getString("success"), "true");
        Assert.assertEquals(responseShuffledDeck.getBody().jsonPath().getString("shuffled"), "true");
        Assert.assertEquals(responseShuffledDeck.getBody().jsonPath().getString("remaining"), "312");
       
        Response responseP1_Draw_3Cards = request.get("api/deck/"+userID2+"/draw/?count=3");
        Assert.assertEquals(responseP1_Draw_3Cards.getBody().jsonPath().getString("success"), "true");
        Assert.assertEquals(responseP1_Draw_3Cards.getBody().jsonPath().getString("remaining"), "309");
        
        Response responseP2_Draw_3Cards = request.get("api/deck/"+userID2+"/draw/?count=3");
        Assert.assertEquals(responseP2_Draw_3Cards.getBody().jsonPath().getString("success"), "true");
        Assert.assertEquals(responseP2_Draw_3Cards.getBody().jsonPath().getString("remaining"), "306");
        
        JSONObject jsonP1 = new JSONObject(responseP1_Draw_3Cards.asString());
        JSONArray resultP1 = jsonP1.getJSONArray("cards");
        
        JSONObject jsonP2 = new JSONObject(responseP2_Draw_3Cards.asString());
        JSONArray resultP2 = jsonP2.getJSONArray("cards");
       
        int totalValueP1 = 0;
        int ContainAceP1=0;
        for(int i=0;i<3;i++){
        	JSONObject resultP1Card = resultP1.getJSONObject(i);
        	String value = resultP1Card.getString("value");
        	if(value.equals("0") || value.equals("JACK") || value.equals("QUEEN") || value.equals("KING")) {
        		totalValueP1 +=10;
        	}else if(!value.equals("ACE")) {
        		totalValueP1 +=Integer.parseInt(value);
        	}else if(value.equals("ACE")) {
        		ContainAceP1++;
        	}
        	
        }
        if(totalValueP1<9 && ContainAceP1>0) {
        	totalValueP1 +=11;
        }else if(ContainAceP1==1) {
        	totalValueP1 +=1;
        }
        if(ContainAceP1==2) {
        	totalValueP1 +=1;
        }
        if(ContainAceP1==3) {
        	totalValueP1 +=2;
        }
        int totalValueP2 = 0;
        int ContainAceP2=0;
        for(int i=0;i<3;i++){
        	JSONObject resultP2Card = resultP2.getJSONObject(i);
        	String value = resultP2Card.getString("value");
        	if(value.equals("0") || value.equals("JACK") || value.equals("QUEEN") || value.equals("KING")) {
        		totalValueP2 +=10;
        	}else if(!value.equals("ACE")) {
        		totalValueP2 +=Integer.parseInt(value);
        	}else if(value.equals("Ae")) {
        		ContainAceP2++;
        	}
        	
        }
        if(totalValueP2<9 && ContainAceP2>0) {
        	totalValueP2 +=11;
        }else if(ContainAceP2==1){
        	totalValueP2 +=1;
        }
        if(ContainAceP2==2) {
        	totalValueP2 +=1;
        }
        if(ContainAceP2==3) {
        	totalValueP2 +=2;
        }  
        
        int tempP1 =0;
        int tempP2 =0;
        
        if(totalValueP1>21) {
        	System.out.println("Player 1 is Busted");
        	tempP1 = totalValueP1;
        }else {
        	 tempP1 = 21 - totalValueP1;
        }
        
        
        if(totalValueP2>21) {
        	System.out.println("Player 2 is Busted");
        	tempP2 = totalValueP2;
        }else {
        	 tempP2 = 21 - totalValueP2;
        }
        
        if(tempP1==tempP2) {
        	System.out.println("No Player is BLACKJACK");
        }else if(tempP1<tempP2)  {
        	System.out.println("Player 1 is BLACKJACK");
        }else if(tempP2<tempP1)  {
        	System.out.println("Player 2 is BLACKJACK");
        }
        	
        	
        
        
     }
 
}
