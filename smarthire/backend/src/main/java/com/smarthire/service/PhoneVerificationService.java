package com.smarthire.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.smarthire.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * Phone verification through Twilio Verify (Twilio generates, sends and checks the code).
 * Without Twilio credentials every call fails with 503; success is never simulated.
 */
@Service
public class PhoneVerificationService {
    private static final Logger log = LoggerFactory.getLogger(PhoneVerificationService.class);

    private final String accountSid;
    private final String authToken;
    private final String serviceSid;
    private final RestClient rest;

    public PhoneVerificationService(@Value("${app.twilio.account-sid:}") String accountSid,
                                    @Value("${app.twilio.auth-token:}") String authToken,
                                    @Value("${app.twilio.verify-service-sid:}") String serviceSid) {
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.serviceSid = serviceSid;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        this.rest = RestClient.builder().requestFactory(factory).build();
    }

    private void requireConfigured() {
        if (accountSid.isBlank() || authToken.isBlank() || serviceSid.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Phone verification is not configured on the server, so a code cannot be sent.");
        }
    }

    public void start(String phoneE164) {
        requireConfigured();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("To", phoneE164);
        form.add("Channel", "sms");
        try {
            rest.post()
                    .uri("https://verify.twilio.com/v2/Services/" + serviceSid + "/Verifications")
                    .headers(h -> h.setBasicAuth(accountSid, authToken))
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException ex) {
            log.warn("Phone verification start failed with HTTP {}", ex.getStatusCode().value());
            if (ex.getStatusCode().value() == 429) {
                throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many code requests. Please wait a few minutes and try again.");
            }
            if (ex.getStatusCode().value() == 400) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "The SMS provider rejected this phone number. Check the number, or the provider account may only allow verified numbers.");
            }
            throw new ApiException(HttpStatus.BAD_GATEWAY, "The SMS provider returned an error. Please try again later.");
        } catch (ResourceAccessException ex) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "The SMS provider could not be reached. Please try again later.");
        }
    }

    /** Returns normally only when the provider confirms the code. */
    public void check(String phoneE164, String code) {
        requireConfigured();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("To", phoneE164);
        form.add("Code", code);
        try {
            JsonNode body = rest.post()
                    .uri("https://verify.twilio.com/v2/Services/" + serviceSid + "/VerificationCheck")
                    .headers(h -> h.setBasicAuth(accountSid, authToken))
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(JsonNode.class);
            if (body == null || !"approved".equals(body.path("status").asText())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "That code is incorrect.");
            }
        } catch (RestClientResponseException ex) {
            log.warn("Phone verification check failed with HTTP {}", ex.getStatusCode().value());
            if (ex.getStatusCode().value() == 404) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "This code has expired or was already used. Request a new one.");
            }
            if (ex.getStatusCode().value() == 429) {
                throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many attempts. Request a new code.");
            }
            throw new ApiException(HttpStatus.BAD_GATEWAY, "The SMS provider returned an error. Please try again later.");
        } catch (ResourceAccessException ex) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "The SMS provider could not be reached. Please try again later.");
        }
    }
}
