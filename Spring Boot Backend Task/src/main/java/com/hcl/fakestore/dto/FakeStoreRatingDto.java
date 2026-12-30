package com.hcl.fakestore.dto;

public class FakeStoreRatingDto {

    private Double rate;
    private Integer count;

    public FakeStoreRatingDto() {
    }

    public FakeStoreRatingDto(Double rate, Integer count) {
        this.rate = rate;
        this.count = count;
    }

    public Double getRate() {
        return rate;
    }

    public void setRate(Double rate) {
        this.rate = rate;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}
