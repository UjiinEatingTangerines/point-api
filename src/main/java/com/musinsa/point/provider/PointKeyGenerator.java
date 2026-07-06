package com.musinsa.point.provider;

import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class PointKeyGenerator {

    public String generate() {
        return UUID.randomUUID().toString();
    }
}
