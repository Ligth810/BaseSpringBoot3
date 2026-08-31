package com.example.common.core.utils.bloomFilter;

public enum BloomFilterEnums {

    SYSTEM("systemBloomFilter", 50000L, 0.01),

    USER("userBloomFilter", 10000L, 0.01);

    private String key;
    private long expectedInsertions;
    private double falseProbability;

    BloomFilterEnums(String key, long expectedInsertions, double falseProbability) {
        this.key = key;
        this.expectedInsertions = expectedInsertions;
        this.falseProbability = falseProbability;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public long getExpectedInsertions() {
        return expectedInsertions;
    }

    public void setExpectedInsertions(long expectedInsertions) {
        this.expectedInsertions = expectedInsertions;
    }

    public double getFalseProbability() {
        return falseProbability;
    }

    public void setFalseProbability(double falseProbability) {
        this.falseProbability = falseProbability;
    }
}
