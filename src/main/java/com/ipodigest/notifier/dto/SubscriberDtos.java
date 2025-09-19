package com.ipodigest.notifier.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriberDto {
    private Long id;
    private String email;
    private boolean verified;
    private boolean unsubscribed;
    private String preferencesJson;
}


@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionRequestDto {
    private String email;
}


@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerificationRequestDto {
    private String token;
}


@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnsubscribeRequestDto {
    private String token;
}


@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreferenceUpdateDto {
    private String preferencesJson;
}