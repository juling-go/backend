package org.julinggo.julinggo.domain.user.entity;

import lombok.Getter;

@Getter
public enum ProviderType {
    KAKAO("kakao"), NAVER("naver"), GOOGLE("google");
    
    private final String provider;
    
    ProviderType(String provider) {
        this.provider = provider;
    }
    
    public static ProviderType from(String provider) {
        for (ProviderType p : ProviderType.values()) {
            if (p.provider.equalsIgnoreCase(provider)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Unknown Provider: " + provider);
    }
}
