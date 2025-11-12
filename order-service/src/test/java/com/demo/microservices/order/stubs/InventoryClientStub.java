package com.demo.microservices.order.stubs;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;

public class InventoryClientStub {
    
    public static void stubInventoryIsInStock(String skuCode, Integer quantity) {
        stubFor(get(urlPathEqualTo("/api/inventory"))
            .withQueryParam("skuCode", equalTo(skuCode))
            .withQueryParam("quantity", equalTo(quantity.toString()))
                .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("true")));
    }

}
