package com.demo.microservices.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.testcontainers.containers.MySQLContainer;

import com.demo.microservices.order.stubs.InventoryClientStub;

import io.restassured.RestAssured;
import static org.assertj.core.api.Assertions.assertThat;




@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWireMock(port=0)
class OrderServiceApplicationTests {


	@ServiceConnection
	static MySQLContainer mySQLContainer=new MySQLContainer("mysql:8.3.0");
	@LocalServerPort
	private Integer port;
	
	@BeforeEach
	void setUp() {
		RestAssured.baseURI="http://localhost";
		RestAssured.port=port;
	}

	static{
		mySQLContainer.start();
	}

	@Test
	void shouldSubmitOrder() {
		   String submitOrderJson = """
                {
                     "skuCode": "iphone_15",
                     "price": 1000,
                     "quantity": 1
                }
                """;

		InventoryClientStub.stubInventoryIsInStock("iphone_15", 1);
		var responseBody=RestAssured.given()
		.header("Content-Type","application/json")
		.body(submitOrderJson)
		.when()
		.post("/api/orders")
		.then()
		.assertThat().statusCode(201)
		.extract()
		.body().asString();

		assertThat(responseBody.equals("Order Placed Successfully"));
	}

}
