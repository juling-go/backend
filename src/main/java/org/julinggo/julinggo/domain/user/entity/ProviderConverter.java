package org.julinggo.julinggo.domain.user.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ProviderConverter implements AttributeConverter<ProviderType, String> {
    
    @Override
    public String convertToDatabaseColumn(ProviderType provider) {
        return provider.getProvider();
    }
    
    @Override
    public ProviderType convertToEntityAttribute(String provider) {
        return ProviderType.from(provider);
    }
}
