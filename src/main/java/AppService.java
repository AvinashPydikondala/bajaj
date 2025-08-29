package com.example.spring_bajaj_qualifier;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class AppService {

	private final RestTemplate restTemplate = new RestTemplate();

	public void startFlow() {

		// 1️⃣ Call generateWebhook API
		String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

		Map<String, String> body = new HashMap<>();
		body.put("name", "John Doe");     // replace with your name
		body.put("regNo", "REG12347");    // replace with your regNo
		body.put("email", "john@example.com"); // replace with your email

		ResponseEntity<Map> response = restTemplate.postForEntity(url, body, Map.class);

		String webhook = (String) response.getBody().get("webhook");
		String token = (String) response.getBody().get("accessToken");

		System.out.println("Webhook: " + webhook);
		System.out.println("Access Token: " + token);

		// 2️⃣ Prepare SQL query
		String finalQuery = getSQLQuery();

		// 3️⃣ Submit final query
		submitAnswer(webhook, token, finalQuery);
	}

	private String getSQLQuery() {
		return """
				SELECT 
				    p.AMOUNT AS SALARY,
				    CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,
				    TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE,
				    d.DEPARTMENT_NAME
				FROM PAYMENTS p
				JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID
				JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
				WHERE DAY(p.PAYMENT_TIME) <> 1
				ORDER BY p.AMOUNT DESC
				LIMIT 1;
				""";
	}

	private void submitAnswer(String webhook, String token, String finalQuery) {

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.setBearerAuth(token);

		Map<String, String> body = new HashMap<>();
		body.put("finalQuery", finalQuery);

		HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

		ResponseEntity<String> response =
				restTemplate.postForEntity("https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA", entity, String.class);

		System.out.println("Submission Response: " + response.getBody());
	}
}
