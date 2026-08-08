package com.yogesh.razorpay.merchant.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateWebhookConfigRequest(

    @NotBlank(message = "Target URL is required")
    @Size(max = 500)
    @Pattern(regexp = "^(https?://).+", message = "Target URL must be a valid URL starting with http:// or https://")
    String targetUrl,

    //comma separated list of event types, e.g. payment.captured,payment.failed
    //Null/empty value means all events will be sent to the webhook
    @Size(max = 1000)
    String eventTypes
){

}
